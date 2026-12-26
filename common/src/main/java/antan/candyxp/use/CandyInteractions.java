package antan.candyxp.use;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.InteractionEvent;
import net.minecraft.server.level.ServerPlayer;

public final class CandyInteractions {
    private static boolean initialized;

    private CandyInteractions() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        InteractionEvent.INTERACT_ENTITY.register((player, entity, hand) -> {
            if (player.level().isClientSide()) {
                return EventResult.pass();
            }
            if (player instanceof ServerPlayer giver && entity instanceof ServerPlayer target && giver != target) {
                return CandyUseHandler.handleOtherUse(giver, target, hand) ? EventResult.interruptTrue() : EventResult.pass();
            }
            return EventResult.pass();
        });
    }
}
