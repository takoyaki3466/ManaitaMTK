package com.takoy3466.manaitamtk.network;

import com.takoy3466.manaitamtk.core.interfaces.IMTKPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * サーバー → クライアント。エンティティの即死宣告・不死停止の状態を送ります。
 * (不死そのものはクライアントでも装備から計算するので送らない)
 */
public class PacketEntityMTKState implements IMTKPacket {
    private final int entityId;
    private final int flags;

    public PacketEntityMTKState(int entityId, int flags) {
        this.entityId = entityId;
        this.flags = flags;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(entityId);
        buf.writeVarInt(flags);
    }

    public static PacketEntityMTKState decode(FriendlyByteBuf buf) {
        return new PacketEntityMTKState(buf.readVarInt(), buf.readVarInt());
    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.takoy3466.manaitamtk.client.MTKClientPacketHandler.handleEntityState(entityId, flags)));
        context.setPacketHandled(true);
    }
}
