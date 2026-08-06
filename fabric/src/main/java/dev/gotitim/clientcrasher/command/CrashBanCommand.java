package dev.gotitim.clientcrasher.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.LiteralCommandNode;
import dev.gotitim.clientcrasher.ClientCrasher;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.players.NameAndId;

import java.io.IOException;
import java.util.Collection;

import static dev.gotitim.clientcrasher.ClientCrasher.CRASH_BAN_PERMISSION;
import static dev.gotitim.clientcrasher.ClientCrasher.crashPlayer;

public class CrashBanCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("crashban")
                       .requires(PermissionPredicates.require(CRASH_BAN_PERMISSION, PermissionLevel.ADMINS))
                       .then(Commands.argument("players", GameProfileArgument.gameProfile()).executes(CrashBanCommand::execute));

    }

    private static int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<NameAndId> players = GameProfileArgument.getGameProfiles(context, "players");
        int count = 0;
        for (NameAndId player : players) {
            count += ClientCrasher.INSTANCE.crashBanList.add(player) ? 1 : 0;
            context.getSource().sendSuccess(() -> Component.literal("Crash-banned ").append(player.name()), true);
            ServerPlayer online = context.getSource().getServer().getPlayerList().getPlayer(player.id());
            if (online != null) {
                crashPlayer(online);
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
        LiteralCommandNode<CommandSourceStack> mainCommand = dispatcher.register(build());
        dispatcher.register(
                Commands.literal("alwayscrash")
                        .requires(PermissionPredicates.require(CRASH_BAN_PERMISSION, PermissionLevel.ADMINS))
                        .redirect(mainCommand)
        );
    }
}
