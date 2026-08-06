package dev.gotitim.clientcrasher.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.gotitim.clientcrasher.ClientCrasher;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.players.NameAndId;

import java.io.IOException;
import java.util.Collection;

import static dev.gotitim.clientcrasher.ClientCrasher.CRASH_BAN_PERMISSION;

public class CrashPardonCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("crashpardon")
                       .requires(PermissionPredicates.require(CRASH_BAN_PERMISSION, PermissionLevel.ADMINS))
                       .then(Commands.argument("players", GameProfileArgument.gameProfile())
                                     .suggests((_, builder) ->
                                             SharedSuggestionProvider.suggest(ClientCrasher.INSTANCE.crashBanList.getPlayerBanList(), builder))
                                     .executes(CrashPardonCommand::execute)
                       );

    }

    private static int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<NameAndId> players = GameProfileArgument.getGameProfiles(context, "players");
        int count = 0;
        for (NameAndId player : players) {
            if (ClientCrasher.INSTANCE.crashBanList.remove(player)) {
                count += 1;
                context.getSource()
                       .sendSuccess(() -> Component.literal("Un-crash-banned ").append(player.name()), true);
            } else {
                context.getSource().sendFailure(Component.literal("No crash-ban existed for ").append(player.name()));
            }
        }

        try {
            ClientCrasher.INSTANCE.crashBanList.save();
        } catch (IOException e) {
            context.getSource().sendFailure(Component.literal("There was a problem saving data."));
            ClientCrasher.LOGGER.severe("Could not save crash ban list!");
            e.printStackTrace();
        }

        return count;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(build());
    }
}