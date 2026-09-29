package com.takoy3466.manaitamtk.network;

import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.core.interfaces.IMTKPacket;
import com.takoy3466.manaitamtk.event.MTKEventHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PacketKeyInput implements IMTKPacket {
    private final int key;
    private final int scanCode;
    private final int action;
    private final EquipmentSlot slot;

    public PacketKeyInput(int key, int scanCode, int action, EquipmentSlot slot) {
        this.key = key;
        this.scanCode = scanCode;
        this.action = action;
        this.slot = slot;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(key);
        buf.writeInt(scanCode);
        buf.writeInt(action);
        buf.writeEnum(slot);
    }

    public static PacketKeyInput decode(FriendlyByteBuf buf) {
        return new PacketKeyInput(buf.readInt(), buf.readInt(), buf.readInt(), buf.readEnum(EquipmentSlot.class));
    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer serverPlayer = ctx.get().getSender();

            if (serverPlayer == null) {
                return;
            }

            MTKEventHelper.attachmentExecute(serverPlayer.getItemBySlot(slot), MTKCapabilities.KILL_SWORD, cap -> cap.onKeyDown(serverPlayer.level(), serverPlayer, key, scanCode, action, slot));
        });
    }

    public int getKey() {
        return key;
    }

    public int getScanCode() {
        return scanCode;
    }

    public int getAction() {
        return action;
    }

    public EquipmentSlot getSlot() {
        return slot;
    }
}
