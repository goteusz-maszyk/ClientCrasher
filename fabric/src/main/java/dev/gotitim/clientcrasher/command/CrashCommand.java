package dev.gotitim.clientcrasher.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.gotitim.clientcrasher.ClientCrasher;
import net.fabricmc.fabric.api.permission.v1.PermissionNode;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.Collection;

public class CrashCommand {
    public static final PermissionNode<Boolean> CRASH_PERMISSION = PermissionNode.of("clientcrasher", "crash");

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("crash")
                       .requires(PermissionPredicates.require(CRASH_PERMISSION, PermissionLevel.ADMINS))
                       .then(Commands.argument("players", EntityArgument.players()).executes(CrashCommand::execute));
    }

    private static int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "players");
        for (ServerPlayer player : players) {
            ClientCrasher.crashPlayer(player);
            context.getSource().sendSuccess(
                    () -> Component.literal("Crashed player ").append(player.getName()),
                    true
            );
        }
        return players.size();
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(build());
    }
}
