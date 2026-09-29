package com.takoy3466.manaitamtk.network;

import com.takoy3466.manaitamtk.ManaitaMTK;
import com.takoy3466.manaitamtk.core.interfaces.IMTKPacket;
import com.takoy3466.manaitamtk.network.client.PacketRequestRange;
import com.takoy3466.manaitamtk.network.client.PacketSyncRange;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Function;

public class MTKNetwork {
    private static int ID = 0;
    private static final String PROTOCOL_VERSION = "1.0";
    public static SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder.named(new ResourceLocation(ManaitaMTK.MOD_ID, "network")).networkProtocolVersion(() -> PROTOCOL_VERSION).clientAcceptedVersions(s -> true).serverAcceptedVersions(s -> true).simpleChannel();

    private static <T extends IMTKPacket> void registerMessage(Class<T> tClass, Function<FriendlyByteBuf, T> decode) {
        CHANNEL.registerMessage(ID++, tClass, IMTKPacket::encode, decode, IMTKPacket::handle);
    }

    public static void register() {



        registerMessage(PacketScreenOpen.class, PacketScreenOpen::decode);
        registerMessage(PacketOverlay.class, PacketOverlay::decode);
        registerMessage(PacketRightClickStack.class, PacketRightClickStack::decode);
        registerMessage(PacketMTKTrigger.class, PacketMTKTrigger::decode);

        registerMessage(PacketKeyInput.class, PacketKeyInput::decode);
        registerMessage(PacketRangeBreak.class, PacketRangeBreak::decode);



        CHANNEL.registerMessage(ID++, PacketRequestRange.class, PacketRequestRange::encode, PacketRequestRange::decode, PacketRequestRange::handle);
        CHANNEL.registerMessage(ID++, PacketSyncRange.class, PacketSyncRange::encode, PacketSyncRange::decode, PacketSyncRange::handle);
    }

    public static <MSG> void sendToServer(MSG msg) {
        CHANNEL.sendToServer(msg);
    }

    public static <MSG> void sendToPlayer(ServerPlayer player, MSG packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }
}
