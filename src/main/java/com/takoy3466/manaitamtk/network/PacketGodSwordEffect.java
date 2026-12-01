package com.takoy3466.manaitamtk.network;

import com.takoy3466.manaitamtk.core.interfaces.IMTKPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * サーバー → クライアント。ManaitaGodSwordの右クリック時に、時間停止の演出を始めます。
 */
public class PacketGodSwordEffect implements IMTKPacket {
    private final int durationTicks;

    public PacketGodSwordEffect(int durationTicks) {
        this.durationTicks = durationTicks;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(durationTicks);
    }

    public static PacketGodSwordEffect decode(FriendlyByteBuf buf) {
        return new PacketGodSwordEffect(buf.readVarInt());
    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.takoy3466.manaitamtk.client.MTKTimeStopEffect.start(durationTicks)));
        context.setPacketHandled(true);
    }
}
