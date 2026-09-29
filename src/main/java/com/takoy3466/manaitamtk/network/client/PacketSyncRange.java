package com.takoy3466.manaitamtk.network.client;

import com.takoy3466.manaitamtk.screen.MTKSwitcherScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PacketSyncRange {
    private final int range;

    public PacketSyncRange(int range) {
        this.range = range;
    }

    public static void encode(PacketSyncRange packet, FriendlyByteBuf buf) {
        buf.writeInt(packet.range);
    }

    public static PacketSyncRange decode(FriendlyByteBuf buf) {
        return new PacketSyncRange(buf.readInt());
    }

    public int getRange() {
        return range;
    }

    public static void handle(PacketSyncRange packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Minecraft minecraft = Minecraft.getInstance();

            if (minecraft.screen instanceof MTKSwitcherScreen screen) {
                screen.setPreviousMode(packet.getRange());
            }
        });

        ctx.get().setPacketHandled(true);
    }
}