package antan.candyxp.network;

import antan.candyxp.use.CandyUseHandler;
import dev.architectury.networking.NetworkManager;
import net.minecraft.server.level.ServerPlayer;

public final class CandyXpNetwork {
    private static boolean initialized;

    private CandyXpNetwork() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        NetworkManager.registerReceiver(
                NetworkManager.Side.C2S,
                PunchAirPayload.TYPE,
                PunchAirPayload.CODEC,
                (payload, context) -> context.queue(() -> {
                    if (context.getPlayer() instanceof ServerPlayer player) {
                        CandyUseHandler.handleSelfUse(player);
                    }
                })
        );
    }

    public static boolean isAvailableOnServer() {
        return NetworkManager.canServerReceive(PunchAirPayload.TYPE.id());
    }

    public static void sendPunchAir() {
        NetworkManager.sendToServer(PunchAirPayload.INSTANCE);
    }
}
