package com.takoy3466.manaitamtk.network;

import com.takoy3466.manaitamtk.core.MTKKeyAction;
import com.takoy3466.manaitamtk.core.interfaces.IMTKPacket;
import com.takoy3466.manaitamtk.event.MTKEventHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * クライアント → サーバー。キー操作を送り、プレイヤーの全装備スロットのアイテムに onKeyDown を配ります。
 */
public class PacketKeyInput implements IMTKPacket {
    private final MTKKeyAction action;

    public PacketKeyInput(MTKKeyAction action) {
        this.action = action;
    }

    @Override
    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(action);
    }

    public static PacketKeyInput decode(FriendlyByteBuf buf) {
        return new PacketKeyInput(buf.readEnum(MTKKeyAction.class));
    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();

        context.enqueueWork(() -> {
            ServerPlayer serverPlayer = context.getSender();
            if (serverPlayer == null || !action.shouldSendToServer()) {
                return;
            }

            for (EquipmentSlot slot : EquipmentSlot.values()) {
                MTKEventHelper.attachmentExecute(serverPlayer.getItemBySlot(slot),
                        cap -> cap.onKeyDown(serverPlayer.level(), serverPlayer, action, slot));
            }
        });

        context.setPacketHandled(true);
    }

    public MTKKeyAction getAction() {
        return action;
    }
}
