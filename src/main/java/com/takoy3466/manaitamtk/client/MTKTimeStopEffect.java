package com.takoy3466.manaitamtk.client;

import com.takoy3466.manaitamtk.ManaitaMTK;
import com.takoy3466.manaitamtk.authority.MTKAuthority;
import com.takoy3466.manaitamtk.mixin.client.GameRendererInvoker;
import com.takoy3466.manaitamtk.mixin.client.PostChainAccessor;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * ManaitaGodSwordの右クリック演出(時間停止)。
 * <pre>
 *  0.00s  白い閃光とともに、色が反転したドームが画面の中心から一気に広がる(視界がぐっと引き込まれる)
 *  0.55s  反転ドームが中心へ縮み、通り過ぎた後の世界は冷たい白黒で止まる
 *  0.95s  時間停止中。時計の音が響き、周囲のMobや飛び道具は動かない(サーバー側でも停止)
 *  0.90s  (サーバー)止まった世界に虹色の雷が落ちる。雷だけは色を保つ
 *  D-0.6s 色が中心から波のように戻り、時間が再び動き出す
 * </pre>
 * 画面効果は shaders/post/god_time_stop.json。雷は MTKBoltCompositor が白黒処理の後に重ねます。
 */
@Mod.EventBusSubscriber(modid = ManaitaMTK.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class MTKTimeStopEffect {
    public static final ResourceLocation SHADER = new ResourceLocation(ManaitaMTK.MOD_ID, "shaders/post/god_time_stop.json");
    public static final String BOLT_TARGET = "mtk_bolts";

    /** 反転ドームが縮み終わり、世界が止まるまで */
    public static final float STOP_AT = 0.95f;
    /** 色が戻り始めるのは終了のこの秒数前 */
    public static final float RESUME_BEFORE_END = 0.6f;
    /** 時間停止の対象範囲(サーバーの ManaitaGodSword.RADIUS と同じ) */
    private static final double FREEZE_RANGE = 50.0;

    private static long startMillis = -1L;
    private static float durationSeconds;
    /** 0:開始音前 1:収縮音前 2:時間停止中 3:再開音済み */
    private static int soundStage;
    private static int lastClock;

    private MTKTimeStopEffect() {
    }

    public static void start(int durationTicks) {
        Minecraft minecraft = Minecraft.getInstance();
        startMillis = Util.getMillis();
        durationSeconds = Math.max(STOP_AT + RESUME_BEFORE_END + 0.5f, durationTicks / 20f);
        soundStage = 0;
        lastClock = -1;
        if (!isShaderLoaded(minecraft)) {
            ((GameRendererInvoker) (Object) minecraft.gameRenderer).manaitamtk$invokeLoadEffect(SHADER);
        }
    }

    public static boolean isActive() {
        return startMillis >= 0L;
    }

    /** 演出開始からの経過秒数(演出中でなければ -1) */
    public static float elapsed() {
        return startMillis < 0L ? -1f : (Util.getMillis() - startMillis) / 1000f;
    }

    /** 世界が止まっている間か(反転ドームが縮み終わってから、色が戻り始めるまで) */
    public static boolean isTimeStopped() {
        float t = elapsed();
        return t >= STOP_AT && t < durationSeconds - RESUME_BEFORE_END;
    }

    /** クライアントでもこのエンティティの動きを止めるか(見た目のずれを防ぐ) */
    public static boolean shouldFreeze(Entity entity) {
        if (!isTimeStopped() || entity instanceof Player || entity instanceof LightningBolt) {
            return false;
        }
        if (MTKAuthority.isProtected(entity) || MTKAuthority.isCondemned(entity)) {
            return false;
        }
        Player player = Minecraft.getInstance().player;
        return player != null && entity.distanceToSqr(player) <= FREEZE_RANGE * FREEZE_RANGE;
    }

    static boolean isShaderLoaded(Minecraft minecraft) {
        PostChain chain = minecraft.gameRenderer.currentEffect();
        return chain != null && SHADER.toString().equals(chain.getName());
    }

    private static void stop() {
        startMillis = -1L;
        Minecraft minecraft = Minecraft.getInstance();
        if (isShaderLoaded(minecraft)) {
            minecraft.gameRenderer.shutdownEffect();
        }
    }

    // ---------------------------------------------------------------- 毎フレーム: シェーダーに経過時間を渡す

    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !isActive()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        float t = elapsed();
        if (t >= durationSeconds || minecraft.level == null) {
            stop();
            return;
        }
        if (!isShaderLoaded(minecraft)) {
            // 視点の切り替えなどで外された場合は付け直す
            ((GameRendererInvoker) (Object) minecraft.gameRenderer).manaitamtk$invokeLoadEffect(SHADER);
        }
        PostChain chain = minecraft.gameRenderer.currentEffect();
        if (chain == null) {
            return;
        }
        for (PostPass pass : ((PostChainAccessor) (Object) chain).manaitamtk$getPasses()) {
            pass.getEffect().safeGetUniform("Elapsed").set(t);
            pass.getEffect().safeGetUniform("Duration").set(durationSeconds);
        }
    }

    // ---------------------------------------------------------------- 毎tick: 効果音

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !isActive()) {
            return;
        }
        float t = elapsed();
        float resumeAt = durationSeconds - RESUME_BEFORE_END;

        if (soundStage == 0) {
            play(SoundEvents.TRIDENT_THUNDER, 0.55f, 0.7f);
            play(SoundEvents.BEACON_DEACTIVATE, 0.5f, 1.0f);
            soundStage = 1;
        }
        if (soundStage == 1 && t >= 0.55f) {
            play(SoundEvents.BEACON_POWER_SELECT, 0.5f, 1.0f);
            soundStage = 2;
        }
        // 時計の音: 止まっている間、0.5秒ごとに高低を交互に鳴らす
        if (soundStage == 2 && t >= STOP_AT && t < resumeAt) {
            int clock = (int) ((t - STOP_AT) / 0.5f);
            if (clock > lastClock) {
                play(SoundEvents.COMPARATOR_CLICK, clock % 2 == 0 ? 0.75f : 0.6f, 0.9f);
                lastClock = clock;
            }
        }
        if (soundStage == 2 && t >= resumeAt) {
            play(SoundEvents.BEACON_ACTIVATE, 1.5f, 0.8f);
            soundStage = 3;
        }
    }

    private static void play(SoundEvent sound, float pitch, float volume) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    // ---------------------------------------------------------------- 視野: 発動の瞬間にぐっと引き込む

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (!isActive()) {
            return;
        }
        float t = elapsed();
        if (t < 0.6f) {
            float pulse = Mth.sin((float) Math.PI * (t / 0.6f));
            event.setFOV(event.getFOV() * (1.0 - 0.14 * pulse));
        }
    }
}
