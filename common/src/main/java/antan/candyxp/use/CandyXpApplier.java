package antan.candyxp.use;

import antan.candyxp.config.CandyXpConfig;
import net.minecraft.server.level.ServerPlayer;

public final class CandyXpApplier {
    private CandyXpApplier() {
    }

    public static boolean apply(ValidatedUse use, ServerPlayer receiver, boolean self) {
        CandyXpConfig config = CandyXpConfig.get();
        ServerPlayer user = use.player();
        double multiplier = config.multipliers.global * (self ? config.multipliers.self : config.multipliers.other);
        int amount = (int) Math.min(1_000_000_000L, Math.round(use.entry().amount * multiplier));
        if (amount <= 0) {
            return false;
        }
        switch (use.entry().mode) {
            case POINTS -> receiver.giveExperiencePoints(amount);
            case LEVELS -> receiver.giveExperienceLevels(amount);
        }
        enforceMaxLevel(receiver, config);
        consume(use, config);
        CandyCooldowns.markUsed(user);
        boolean swing = self ? config.selfUse.swingArm : config.otherUse.swingArm;
        if (swing) {
            user.swing(use.hand(), !self);
        }
        CandyEffects.play(receiver);
        CandyMessages.send(user, receiver, use.entry().mode, amount, self);
        return true;
    }

    private static void enforceMaxLevel(ServerPlayer receiver, CandyXpConfig config) {
        int max = config.limits.maxPlayerLevel;
        if (max > 0 && receiver.experienceLevel > max) {
            receiver.setExperienceLevels(max);
            receiver.experienceProgress = 0.0F;
        }
    }

    private static void consume(ValidatedUse use, CandyXpConfig config) {
        boolean creative = use.player().getAbilities().instabuild;
        if (creative && !config.general.consumeCandyInCreative) {
            return;
        }
        use.stack().shrink(use.entry().consume);
    }
}
