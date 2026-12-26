package antan.candyxp.use;

import antan.candyxp.config.CandyXpConfig;
import antan.candyxp.config.XpMode;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class CandyMessages {
    private CandyMessages() {
    }

    public static void send(ServerPlayer user, ServerPlayer receiver, XpMode mode, int amount, boolean self) {
        CandyXpConfig.Messages config = CandyXpConfig.get().messages;
        if (!config.actionBar && !config.chat) {
            return;
        }
        String unit = mode == XpMode.LEVELS ? "levels" : "points";
        if (self) {
            if (config.notifyReceiver) {
                deliver(receiver, Component.translatable("message.candyxp.self." + unit, amount), config);
            }
            return;
        }
        if (config.notifyGiver) {
            deliver(user, Component.translatable("message.candyxp.gave." + unit, amount, receiver.getDisplayName()), config);
        }
        if (config.notifyReceiver) {
            deliver(receiver, Component.translatable("message.candyxp.received." + unit, amount, user.getDisplayName()), config);
        }
    }

    private static void deliver(ServerPlayer player, Component text, CandyXpConfig.Messages config) {
        if (config.actionBar) {
            player.displayClientMessage(text, true);
        }
        if (config.chat) {
            player.displayClientMessage(text, false);
        }
    }
}
