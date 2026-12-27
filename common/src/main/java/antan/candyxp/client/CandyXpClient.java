package antan.candyxp.client;

import antan.candyxp.network.CandyXpNetwork;
import dev.architectury.event.events.common.InteractionEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

public final class CandyXpClient {
    private static boolean initialized;

    private CandyXpClient() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        InteractionEvent.CLIENT_LEFT_CLICK_AIR.register(CandyXpClient::onLeftClickAir);
    }

    private static void onLeftClickAir(Player player, InteractionHand hand) {
        if (player.isSpectator()) {
            return;
        }
        if (player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()) {
            return;
        }
        if (CandyXpNetwork.isAvailableOnServer()) {
            CandyXpNetwork.sendPunchAir();
        }
    }
}
