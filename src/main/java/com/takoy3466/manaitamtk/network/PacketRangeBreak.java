package com.takoy3466.manaitamtk.network;

import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.capability.RangeBreakCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityUtil;
import com.takoy3466.manaitamtk.core.interfaces.IMTKPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PacketRangeBreak implements IMTKPacket {
    private final int range;
    private final EquipmentSlot slot;

    public PacketRangeBreak(int range, EquipmentSlot slot) {
       this.range = range;
       this.slot = slot;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(range);
        buf.writeEnum(slot);
    }

    public static PacketRangeBreak decode(FriendlyByteBuf buf) {
        return new PacketRangeBreak(buf.readInt(), buf.readEnum(EquipmentSlot.class));
    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer serverPlayer = ctx.get().getSender();
            if (serverPlayer == null) {
                return;
            }

            ItemStack stack = serverPlayer.getItemBySlot(slot);
            if (CapabilityUtil.isPresent(stack, MTKCapabilities.RANGE_BREAK)) {
                RangeBreakCapability capability = CapabilityUtil.get(stack, MTKCapabilities.RANGE_BREAK);
                capability.setData(range);
            }

        });
        ctx.get().setPacketHandled(true);
    }

    public int getRange() {
        return range;
    }

    public EquipmentSlot getSlot() {
        return slot;
    }
}
