package dev.gotitim.clientcrasher.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import dev.gotitim.clientcrasher.ClientCrasher;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionLevel;

import java.io.IOException;

import static dev.gotitim.clientcrasher.ClientCrasher.CRASH_BAN_PERMISSION;

public class CrashPardonIpCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("crashpardonip")
                       .requires(PermissionPredicates.require(CRASH_BAN_PERMISSION, PermissionLevel.ADMINS))
                       .then(Commands.argument("address", StringArgumentType.word())
                                     .suggests((_, p) ->
                                             SharedSuggestionProvider.suggest(ClientCrasher.INSTANCE.crashBanList.getIpBanList(), p))
                                     .executes(CrashPardonIpCommand::execute));

    }

    private static int execute(CommandContext<CommandSourceStack> context) {
        String address = StringArgumentType.getString(context, "address");
        if (ClientCrasher.INSTANCE.crashBanList.remove(address)) {
            context.getSource().sendSuccess(() -> Component.literal("Un-crash-banned IP: ").append(address), true);

            try {
                ClientCrasher.INSTANCE.crashBanList.save();
            } catch (IOException e) {
                context.getSource().sendFailure(Component.literal("There was a problem saving data."));
                ClientCrasher.LOGGER.severe("Could not save crash ban list!");
                e.printStackTrace();
            }
            return 1;
        }
        context.getSource().sendFailure(Component.literal("This IP is not banned"));
        return 0;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(build());
    }
}
