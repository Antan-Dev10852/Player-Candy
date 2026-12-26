package antan.candyxp.command;

import antan.candyxp.config.CandyXpConfig;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class CandyXpCommands {
    private static boolean initialized;

    private CandyXpCommands() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) ->
                dispatcher.register(Commands.literal("candyxp")
                        .then(Commands.literal("reload")
                                .requires(source -> source.hasPermission(CandyXpConfig.get().general.reloadPermissionLevel))
                                .executes(context -> {
                                    if (CandyXpConfig.reload()) {
                                        context.getSource().sendSuccess(() -> Component.translatable("message.candyxp.reloaded"), true);
                                        return 1;
                                    }
                                    context.getSource().sendFailure(Component.translatable("message.candyxp.reload_failed"));
                                    return 0;
                                }))));
    }
}
