package com.takoy3466.manaitamtk.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.takoy3466.manaitamtk.ManaitaMTK;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * 時間停止の演出中、虹色の雷を「白黒処理の外」で描くための仕組み。
 * <ol>
 *     <li>雷のレンダラーは通常の画面に描かず、ここに行列と種(seed)を預ける</li>
 *     <li>レベル描画の最後に、演出用の描画先(mtk_bolts)へ地形の奥行きを写してから雷を描く(壁の裏は隠れる)</li>
 *     <li>白黒シェーダーが最後にその描画先を加算合成するので、雷だけは色を保つ</li>
 * </ol>
 */
@Mod.EventBusSubscriber(modid = ManaitaMTK.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class MTKBoltCompositor {
    private static final List<Matrix4f> MATRICES = new ArrayList<>();
    private static final List<Long> SEEDS = new ArrayList<>();

    private MTKBoltCompositor() {
    }

    /** 雷の色を流すための時間(秒) */
    public static float colorTime() {
        return (Util.getMillis() % 600_000L) / 1000f;
    }

    /**
     * 演出中なら雷を預かる。
     * @return 預かった(=通常の画面には描かない)場合 true
     */
    public static boolean queue(Matrix4f matrix, long seed) {
        if (!MTKTimeStopEffect.isActive() || boltTarget() == null) {
            return false;
        }
        MATRICES.add(new Matrix4f(matrix));
        SEEDS.add(seed);
        return true;
    }

    private static RenderTarget boltTarget() {
        Minecraft minecraft = Minecraft.getInstance();
        if (!MTKTimeStopEffect.isShaderLoaded(minecraft)) {
            return null;
        }
        PostChain chain = minecraft.gameRenderer.currentEffect();
        return chain == null ? null : chain.getTempTarget(MTKTimeStopEffect.BOLT_TARGET);
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) {
            return;
        }
        RenderTarget bolts = MTKTimeStopEffect.isActive() ? boltTarget() : null;
        if (bolts == null) {
            MATRICES.clear();
            SEEDS.clear();
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget main = minecraft.getMainRenderTarget();

        // 毎フレーム消してから、地形の奥行きだけを写す
        bolts.setClearColor(0f, 0f, 0f, 0f);
        bolts.clear(Minecraft.ON_OSX);
        bolts.copyDepthFrom(main);
        bolts.bindWrite(true);

        if (!MATRICES.isEmpty()) {
            RenderSystem.backupProjectionMatrix();
            RenderSystem.setProjectionMatrix(event.getProjectionMatrix(), VertexSorting.DISTANCE_TO_ORIGIN);
            PoseStack modelView = RenderSystem.getModelViewStack();
            modelView.pushPose();
            modelView.setIdentity();
            RenderSystem.applyModelViewMatrix();

            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();

            BufferBuilder builder = Tesselator.getInstance().getBuilder();
            builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            float time = colorTime();
            for (int i = 0; i < MATRICES.size(); i++) {
                MTKBoltGeometry.draw(builder, MATRICES.get(i), SEEDS.get(i), time);
            }
            BufferUploader.drawWithShader(builder.end());

            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
            modelView.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
        }

        main.bindWrite(true);
        MATRICES.clear();
        SEEDS.clear();
    }
}
