package antan.candyxp.use;

import antan.candyxp.config.CandyXpConfig;
import dev.architectury.event.events.common.PlayerEvent;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CandyCooldowns {
    private static final Map<UUID, Long> LAST_USE = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_HANDLED = new ConcurrentHashMap<>();
    private static boolean initialized;

    private CandyCooldowns() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        PlayerEvent.PLAYER_QUIT.register(player -> {
            LAST_USE.remove(player.getUUID());
            LAST_HANDLED.remove(player.getUUID());
        });
    }

    public static boolean wasJustHandled(ServerPlayer player) {
        Long last = LAST_HANDLED.get(player.getUUID());
        if (last == null) {
            return false;
        }
        long elapsed = player.level().getGameTime() - last;
        return elapsed >= 0 && elapsed < 2;
    }

    public static void markHandled(ServerPlayer player) {
        LAST_HANDLED.put(player.getUUID(), player.level().getGameTime());
    }

    public static boolean isReady(ServerPlayer player) {
        int cooldown = CandyXpConfig.get().limits.cooldownTicks;
        if (cooldown <= 0) {
            return true;
        }
        Long last = LAST_USE.get(player.getUUID());
        if (last == null) {
            return true;
        }
        return player.level().getGameTime() - last >= cooldown;
    }

    public static void markUsed(ServerPlayer player) {
        if (CandyXpConfig.get().limits.cooldownTicks > 0) {
            LAST_USE.put(player.getUUID(), player.level().getGameTime());
        }
    }
}
