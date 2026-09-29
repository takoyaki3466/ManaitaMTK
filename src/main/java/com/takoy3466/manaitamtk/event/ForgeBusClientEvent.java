package com.takoy3466.manaitamtk.event;

import com.takoy3466.manaitamtk.KeyMapping.MTKKeyMappings;
import com.takoy3466.manaitamtk.KeyMapping.MTKKeys;
import com.takoy3466.manaitamtk.ManaitaMTK;
import com.takoy3466.manaitamtk.core.MTKScreenId;
import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.capability.MTKSwordCapability;
import com.takoy3466.manaitamtk.capability.MultipleCapability;
import com.takoy3466.manaitamtk.capability.RangeBreakCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityUtil;
import com.takoy3466.manaitamtk.init.ItemsInit;
import com.takoy3466.manaitamtk.network.PacketKeyInput;
import com.takoy3466.manaitamtk.screen.MTKSwitcherScreen;
import com.takoy3466.manaitamtk.network.MTKNetwork;
import com.takoy3466.manaitamtk.network.PacketScreenOpen;
import com.takoy3466.manaitamtk.screen.MTKBackPackScreen;
import com.takoy3466.manaitamtk.screen.MTKChestScreen;
import com.takoy3466.manaitamtk.screen.MTKFurnaceScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.awt.*;

@Mod.EventBusSubscriber(modid = "manaitamtk", bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ForgeBusClientEvent {
    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) return;
        Item item = minecraft.player.getMainHandItem().getItem();

        boolean hasItem = item == ItemsInit.MANAITA_PICKAXE.get() || item == ItemsInit.MANAITA_PAXEL.get();
        if (!hasItem) return;
        if (MTKKeyMappings.MTKSwitcherOpenKey.matches(event.getKey(), event.getScanCode())) {
            if (event.getAction() == GLFW.GLFW_PRESS) {
                minecraft.setScreen(new MTKSwitcherScreen());
            } else if (event.getAction() == GLFW.GLFW_RELEASE) {
                if (minecraft.screen instanceof MTKSwitcherScreen) {
                    minecraft.setScreen(null);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onKeyInputEvent(InputEvent.Key event) {
        if (MTKKeys.MAPPINGS.stream().anyMatch(keyMapping -> keyMapping.matches(event.getKey(), event.getScanCode()))) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                MTKNetwork.sendToServer(new PacketKeyInput(event.getKey(), event.getScanCode(), event.getAction(), slot));
            }
        }
    }

    @SubscribeEvent
    public static void openScreen(ScreenEvent.Opening event) {
        Screen screen = event.getScreen();
        String screenId = MTKScreenId.getScreenId(screen);
        if (screenId == null || screenId.isEmpty()) {
            return;
        }

        MTKNetwork.sendToServer(new PacketScreenOpen(screenId));
    }

    @SubscribeEvent
    public static void onRenderGuiOverlayEvent(RenderGuiOverlayEvent event) {
        ResourceLocation FLAME_TEXTURE = new ResourceLocation(ManaitaMTK.MOD_ID, "textures/gui/switch_flame.png");
        Component SWORD_TEXT_ENEMY = Component.translatable("gui.overlay.sword.enemy_die");
        Component SWORD_TEXT_ALL = Component.translatable("gui.overlay.sword.all_die");
        /*
        ITEM_X = 14;
        ITEM_Y = 14;
        FLAME_LOCATION_X = 0;
        FLAME_LOCATION_Y = 0;
        FLAME_SIZE_X = 24;
        FLAME_SIZE_Y = 24;
        OVERALL_X = 24;
        OVERALL_Y = 24;
        */
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        GuiGraphics graphics = event.getGuiGraphics();

        int FLAME_X = 10;
        int FLAME_Y = minecraft.getWindow().getGuiScaledHeight() - 10 - 24;

        if (player == null || minecraft.options.renderDebug) return;
        ItemStack stack = player.getMainHandItem();

        if (stack.isEmpty()) {
            return;
        }

        if (CapabilityUtil.isPresent(stack, MTKCapabilities.RANGE_BREAK)) {
            RangeBreakCapability capability = CapabilityUtil.get(stack, MTKCapabilities.RANGE_BREAK);
            MTKSwitcherScreen.MTKIcon mtkIcon = MTKSwitcherScreen.MTKIcon.getFromRange(capability.getData());
            graphics.blit(FLAME_TEXTURE , FLAME_X, FLAME_Y , 0, 0 , 24, 24 , 24, 24);
            graphics.renderItem(mtkIcon.getRenderStack(), FLAME_X + 4, FLAME_Y + 4);
        }

        if (CapabilityUtil.isPresent(stack, MTKCapabilities.MULTIPLE)) {
            graphics.blit(FLAME_TEXTURE , FLAME_X, FLAME_Y , 0, 0 , 24, 24 , 24, 24);
            ItemStack renderStack;
            MultipleCapability capability = CapabilityUtil.get(stack, MTKCapabilities.MULTIPLE);

            switch (capability.getData()) {
                case 4 -> renderStack = Items.STONE.getDefaultInstance();
                case 8 -> renderStack = Items.IRON_INGOT.getDefaultInstance();
                case 16 -> renderStack = Items.GOLD_INGOT.getDefaultInstance();
                case 64 -> renderStack = ItemsInit.CRUSHED_MTK.get().getDefaultInstance();

                default -> renderStack = Items.CRAFTING_TABLE.getDefaultInstance();
            }

            graphics.renderItem(renderStack, FLAME_X + 4, FLAME_Y + 4);
        }

        if (CapabilityUtil.isPresent(stack, MTKCapabilities.KILL_SWORD)) {
            MTKSwordCapability capability = CapabilityUtil.get(stack, MTKCapabilities.KILL_SWORD);
            boolean isKillAll = capability.getData();
            int xSword = minecraft.getWindow().getGuiScaledWidth() / 2 - minecraft.font.width(isKillAll? SWORD_TEXT_ALL.getString() : SWORD_TEXT_ENEMY.getString()) / 2;
            int ySword = minecraft.getWindow().getGuiScaledHeight() - 49 - minecraft.font.lineHeight;
            graphics.drawString(minecraft.font, isKillAll? SWORD_TEXT_ALL : SWORD_TEXT_ENEMY, xSword, ySword, isKillAll? Color.RED.getRGB() : Color.GRAY.getRGB());
        }
    }

    private static final Component component = Component.translatable("tooltip.amount");

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen instanceof MTKChestScreen || screen instanceof MTKBackPackScreen || screen instanceof MTKFurnaceScreen) {
            int count = event.getItemStack().getCount();
            if (count > 1) {
                event.getToolTip().add(Component.literal(component.getString() + count));
            }
        }
    }
}
