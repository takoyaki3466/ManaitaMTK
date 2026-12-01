package com.takoy3466.manaitamtk.authority;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.takoy3466.manaitamtk.ManaitaMTK;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collection;
import java.util.UUID;

/**
 * 管理者(OP権限2以上)向けの緊急コマンドです。
 * <pre>
 * /manaitamtk protection suspend &lt;対象&gt;   MTK装備の不死を一時停止(装備したままでも倒せるようになる)
 * /manaitamtk protection resume  &lt;対象&gt;   一時停止を解除
 * /manaitamtk condemned count               即死台帳の記録数
 * /manaitamtk condemned pardon &lt;UUID&gt;       台帳から1件消す(その個体が再び出現できる)
 * /manaitamtk condemned clear               台帳を全消去
 * </pre>
 */
@Mod.EventBusSubscriber(modid = ManaitaMTK.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MTKCommands {
    private MTKCommands() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(ManaitaMTK.MOD_ID)
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("protection")
                        .then(Commands.literal("suspend")
                                .then(Commands.argument("targets", EntityArgument.entities())
                                        .executes(ctx -> setSuspended(ctx, true))))
                        .then(Commands.literal("resume")
                                .then(Commands.argument("targets", EntityArgument.entities())
                                        .executes(ctx -> setSuspended(ctx, false)))))
                .then(Commands.literal("condemned")
                        .then(Commands.literal("count").executes(MTKCommands::count))
                        .then(Commands.literal("clear").executes(MTKCommands::clear))
                        .then(Commands.literal("pardon")
                                .then(Commands.argument("uuid", UuidArgument.uuid())
                                        .executes(MTKCommands::pardon)))));
    }

    private static int setSuspended(CommandContext<CommandSourceStack> ctx, boolean suspended) throws CommandSyntaxException {
        Collection<? extends Entity> targets = EntityArgument.getEntities(ctx, "targets");
        for (Entity entity : targets) {
            MTKAuthority.setFlag(entity, IMTKEntity.FLAG_SUSPENDED, suspended);
        }
        int size = targets.size();
        ctx.getSource().sendSuccess(() -> Component.literal("[ManaitaMTK] " + size + " 体の不死を" + (suspended ? "一時停止しました" : "再開しました")), true);
        return size;
    }

    private static int count(CommandContext<CommandSourceStack> ctx) {
        MTKCondemnedRegistry registry = MTKCondemnedRegistry.get(ctx.getSource().getServer());
        int size = registry == null ? 0 : registry.size();
        ctx.getSource().sendSuccess(() -> Component.literal("[ManaitaMTK] 即死台帳: " + size + " / " + MTKCondemnedRegistry.MAX_ENTRIES + " 件"), false);
        return size;
    }

    private static int clear(CommandContext<CommandSourceStack> ctx) {
        MTKCondemnedRegistry registry = MTKCondemnedRegistry.get(ctx.getSource().getServer());
        int size = registry == null ? 0 : registry.clear();
        ctx.getSource().sendSuccess(() -> Component.literal("[ManaitaMTK] 即死台帳を " + size + " 件消去しました"), true);
        return size;
    }

    private static int pardon(CommandContext<CommandSourceStack> ctx) {
        UUID uuid = UuidArgument.getUuid(ctx, "uuid");
        MTKCondemnedRegistry registry = MTKCondemnedRegistry.get(ctx.getSource().getServer());
        boolean removed = registry != null && registry.remove(uuid);
        ctx.getSource().sendSuccess(() -> Component.literal("[ManaitaMTK] " + uuid + (removed ? " を台帳から消しました" : " は台帳にありません")), true);
        return removed ? 1 : 0;
    }
}
