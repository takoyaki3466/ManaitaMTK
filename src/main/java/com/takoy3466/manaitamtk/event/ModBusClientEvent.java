package com.takoy3466.manaitamtk.event;

import com.takoy3466.manaitamtk.KeyMapping.MTKKeyMappings;
import com.takoy3466.manaitamtk.core.keyMapping.KeyMappingRegister;
import com.takoy3466.manaitamtk.screen.MultiFurnaceScreen;
import com.takoy3466.manaitamtk.util.tooptip.ClientMTKBackPackTooltip;
import com.takoy3466.manaitamtk.util.tooptip.MTKBackPackTooltip;
import com.takoy3466.manaitamtk.init.EntitiesInit;
import com.takoy3466.manaitamtk.init.ItemsInit;
import com.takoy3466.manaitamtk.init.MenusInit;
import com.takoy3466.manaitamtk.renderer.MTKArrowRenderer;
import com.takoy3466.manaitamtk.renderer.MTKRainbowLightningRenderer;
import com.takoy3466.manaitamtk.client.MTKSingularityVisual;
import com.takoy3466.manaitamtk.ManaitaMTK;
import com.takoy3466.manaitamtk.screen.MTKBackPackScreen;
import com.takoy3466.manaitamtk.screen.MTKChestScreen;
import com.takoy3466.manaitamtk.screen.MTKFurnaceScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = "manaitamtk", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModBusClientEvent {

    @SubscribeEvent
    public static void ClientSetup(FMLClientSetupEvent event) {

        arrowMoving();
        menuRegister();

        // ManaitaGodSword: 数秒ごとに振動し、一瞬だけ色が反転する見た目
        event.enqueueWork(() -> ItemProperties.register(ItemsInit.MANAITA_GOD_SWORD.get(),
                new ResourceLocation(ManaitaMTK.MOD_ID, "singularity"),
                (stack, level, entity, seed) -> MTKSingularityVisual.phase(seed)));

    }

    //矢のレンダー
    @SuppressWarnings("unchecked")
    @SubscribeEvent
    public static void onRegisterEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {

        event.registerEntityRenderer((EntityType) EntitiesInit.MTK_ARROW.get(), MTKArrowRenderer::new);
        event.registerEntityRenderer(EntitiesInit.RAINBOW_LIGHTNING.get(), MTKRainbowLightningRenderer::new);
    }

    //キーの登録
    @SubscribeEvent
    public static void keyRegister(RegisterKeyMappingsEvent event) {
        // KeyMappingRegister で登録したキーをまとめて登録する(個別に書き足す必要はない)
        for (KeyMappingRegister.Entry entry : MTKKeyMappings.KEY.getEntries()) {
            event.register(entry.keyMapping());
        }
    }

    //弓の動き方
    private static void arrowMoving(){
        ItemProperties.register(ItemsInit.MANAITA_BOW.get(), new ResourceLocation("pull"), (itemstack, clientLevel, livingEntity, i) -> {
            if (livingEntity == null) {
                return 0.0F;
            } else {
                return livingEntity.getUseItem() != itemstack ? 0.0F : (float) (itemstack.getUseDuration() - livingEntity.getUseItemRemainingTicks()) / 20.0F;
            }
        });
        ItemProperties.register(ItemsInit.MANAITA_BOW.get(), new ResourceLocation("pulling"), (itemstack, clientLevel, livingEntity, i)
                -> livingEntity != null && livingEntity.isUsingItem() && livingEntity.getUseItem() == itemstack ? 1.0F : 0.0F);
    }

    private static void menuRegister() {
        MenuScreens.register(MenusInit.MTK_CHEST.get(), MTKChestScreen::new);

        MenuScreens.register(MenusInit.MTK_FURNACE_WOOD.get(), MTKFurnaceScreen::new);
        MenuScreens.register(MenusInit.MTK_FURNACE_STONE.get(), MTKFurnaceScreen::new);
        MenuScreens.register(MenusInit.MTK_FURNACE_IRON.get(), MTKFurnaceScreen::new);
        MenuScreens.register(MenusInit.MTK_FURNACE_GOLD.get(), MTKFurnaceScreen::new);
        MenuScreens.register(MenusInit.MTK_FURNACE_DIAMOND.get(), MTKFurnaceScreen::new);
        MenuScreens.register(MenusInit.MTK_FURNACE_MTK.get(), MTKFurnaceScreen::new);
        MenuScreens.register(MenusInit.MTK_FURNACE_GODMTK.get(), MTKFurnaceScreen::new);
        MenuScreens.register(MenusInit.MTK_FURNACE_BREAK.get(), MTKFurnaceScreen::new);

        MenuScreens.register(MenusInit.MTK_BACKPACK.get(), MTKBackPackScreen::new);

        MenuScreens.register(MenusInit.WOOD_MULTI_FURNACE.get(), MultiFurnaceScreen::new);
        MenuScreens.register(MenusInit.STONE_MULTI_FURNACE.get(), MultiFurnaceScreen::new);
        MenuScreens.register(MenusInit.IRON_MULTI_FURNACE.get(), MultiFurnaceScreen::new);
        MenuScreens.register(MenusInit.GOLD_MULTI_FURNACE.get(), MultiFurnaceScreen::new);
        MenuScreens.register(MenusInit.DIAMOND_MULTI_FURNACE.get(), MultiFurnaceScreen::new);
        MenuScreens.register(MenusInit.MTK_MULTI_FURNACE.get(), MultiFurnaceScreen::new);
        MenuScreens.register(MenusInit.GODMTK_MULTI_FURNACE.get(), MultiFurnaceScreen::new);
        MenuScreens.register(MenusInit.BREAK_MULTI_FURNACE.get(), MultiFurnaceScreen::new);

    }

    @SubscribeEvent
    public static void onRegisterClientTooltipComponentFactories(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(MTKBackPackTooltip.class, ClientMTKBackPackTooltip::new);
    }
}