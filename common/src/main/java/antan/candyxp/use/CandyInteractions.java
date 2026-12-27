package antan.candyxp.use;

import antan.candyxp.config.CandyEntry;
import antan.candyxp.config.CandyXpConfig;
import antan.candyxp.network.CandyXpNetwork;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.InteractionEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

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
                return predictsUse(player, entity, hand) ? EventResult.interruptTrue() : EventResult.pass();
            }
            if (player instanceof ServerPlayer giver && entity instanceof ServerPlayer target && giver != target) {
                if (CandyCooldowns.wasJustHandled(giver)) {
                    return EventResult.interruptTrue();
                }
                if (CandyUseHandler.handleOtherUse(giver, target, hand)) {
                    CandyCooldowns.markHandled(giver);
                    return EventResult.interruptTrue();
                }
            }
            return EventResult.pass();
        });
    }

    private static boolean predictsUse(Player player, Entity entity, InteractionHand hand) {
        CandyXpConfig config = CandyXpConfig.get();
        if (!(entity instanceof Player) || entity == player || player.isSpectator()) {
            return false;
        }
        if (!config.general.enabled || !config.otherUse.enabled || !config.otherUse.hands.allows(hand)) {
            return false;
        }
        if (config.otherUse.requireSneaking && !player.isShiftKeyDown()) {
            return false;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            return false;
        }
        CandyEntry entry = config.candy(BuiltInRegistries.ITEM.getKey(stack.getItem()));
        return entry != null && entry.enabled && stack.getCount() >= entry.consume && CandyXpNetwork.isAvailableOnServer();
    }
}
