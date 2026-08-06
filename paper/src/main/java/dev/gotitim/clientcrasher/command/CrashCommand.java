package dev.gotitim.clientcrasher.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.gotitim.clientcrasher.ClientCrasher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;

public class CrashCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("crash")
                       .requires(sender -> sender.getSender().hasPermission("clientcrasher.crash"))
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
