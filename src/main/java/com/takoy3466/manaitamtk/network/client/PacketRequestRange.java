package com.takoy3466.manaitamtk.network.client;

import com.takoy3466.manaitamtk.init.MTKCapabilities;
import com.takoy3466.manaitamtk.capability.RangeBreakCapability;
import com.takoy3466.manaitamtk.capability.api.CapabilityUtil;
import com.takoy3466.manaitamtk.network.MTKNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PacketRequestRange {
    public PacketRequestRange() {
    }

    public static void encode(PacketRequestRange packet, FriendlyByteBuf buf) {
    }

    public static PacketRequestRange decode(FriendlyByteBuf buf) {
        return new PacketRequestRange();
    }

    public static void handle(PacketRequestRange packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();

            if (player == null) {
                return;
            }

            ItemStack stack = player.getMainHandItem();

            if (CapabilityUtil.isPresent(stack, MTKCapabilities.RANGE_BREAK)) {
                RangeBreakCapability capability = CapabilityUtil.get(stack, MTKCapabilities.RANGE_BREAK);
                MTKNetwork.sendToPlayer(player, new PacketSyncRange(capability.getData()));
            }

        });

        ctx.get().setPacketHandled(true);
    }
}