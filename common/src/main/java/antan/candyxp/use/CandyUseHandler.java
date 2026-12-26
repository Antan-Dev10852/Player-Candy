package antan.candyxp.use;

import antan.candyxp.CandyXp;
import antan.candyxp.config.CandyXpConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;

public final class CandyUseHandler {
    private CandyUseHandler() {
    }

    public static boolean handleSelfUse(ServerPlayer player) {
        ValidatedUse use = CandyUseValidator.validateSelf(player);
        if (use == null) {
            return false;
        }
        boolean applied = CandyXpApplier.apply(use, player, true);
        log(player, player, use, applied);
        return applied;
    }

    public static boolean handleOtherUse(ServerPlayer giver, ServerPlayer target, InteractionHand hand) {
        ValidatedUse use = CandyUseValidator.validateOther(giver, target, hand);
        if (use == null) {
            return false;
        }
        boolean applied = CandyXpApplier.apply(use, target, false);
        log(giver, target, use, applied);
        return applied;
    }

    private static void log(ServerPlayer user, ServerPlayer receiver, ValidatedUse use, boolean applied) {
        if (CandyXpConfig.get().general.debugLogging) {
            CandyXp.LOGGER.info("Candy {} used by {} on {} applied={}", use.stack().getItem(), user.getGameProfile().getName(), receiver.getGameProfile().getName(), applied);
        }
    }
}
