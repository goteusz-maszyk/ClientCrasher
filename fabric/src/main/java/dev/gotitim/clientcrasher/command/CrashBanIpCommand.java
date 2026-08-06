package dev.gotitim.clientcrasher.command;

import com.google.common.net.InetAddresses;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import dev.gotitim.clientcrasher.ClientCrasher;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;

import java.io.IOException;
import java.util.Optional;

import static dev.gotitim.clientcrasher.ClientCrasher.CRASH_BAN_PERMISSION;

public class CrashBanIpCommand {
    private static final SimpleCommandExceptionType ERROR_INVALID_IP = new SimpleCommandExceptionType(Component.translatable("commands.banip.invalid"));

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("crashbanip")
                       .requires(PermissionPredicates.require(CRASH_BAN_PERMISSION, PermissionLevel.ADMINS))
                       .then(Commands.argument("address", StringArgumentType.word()).executes(CrashBanIpCommand::execute));

    }

    private static int execute(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        String target = StringArgumentType.getString(context, "address");
        if (InetAddresses.isInetAddress(target)) {
            banIp(context, target, Optional.empty());
        } else {
            ServerPlayer player = context.getSource().getServer().getPlayerList().getPlayerByName(target);
            if (player != null) {
                banIp(context, player.getIpAddress(), Optional.of(player));
            } else {
                throw ERROR_INVALID_IP.create();
            }
        }

        try {
            ClientCrasher.INSTANCE.crashBanList.save();
        } catch (IOException e) {
            context.getSource().sendFailure(Component.literal("There was a problem saving data."));
            ClientCrasher.LOGGER.severe("Could not save crash ban list!");
            e.printStackTrace();
        }

        return 1;
    }

    private static void banIp(CommandContext<CommandSourceStack> context, String address, Optional<ServerPlayer> optionalPlayer) {
        ClientCrasher.INSTANCE.crashBanList.add(address);
        context.getSource().sendSuccess(() -> Component.literal("Banned IP: ").append(address), true);
        optionalPlayer.ifPresent(ClientCrasher::crashPlayer);
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> mainCommand = dispatcher.register(build());
        dispatcher.register(
                Commands.literal("alwayscraship")
                        .requires(PermissionPredicates.require(CRASH_BAN_PERMISSION, PermissionLevel.ADMINS))
                        .redirect(mainCommand)
        );
    }
}
