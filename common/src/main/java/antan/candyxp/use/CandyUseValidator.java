package antan.candyxp.use;

import antan.candyxp.CandyXp;
import antan.candyxp.config.CandyEntry;
import antan.candyxp.config.CandyXpConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public final class CandyUseValidator {
    private CandyUseValidator() {
    }

    public static ValidatedUse validateSelf(ServerPlayer player) {
        CandyXpConfig config = CandyXpConfig.get();
        if (!config.general.enabled || !config.selfUse.enabled) {
            return reject(player, "self", "use disabled");
        }
        if (player.isSpectator() && !config.general.allowSpectators) {
            return reject(player, "self", "spectator");
        }
        if (config.selfUse.requireSneaking && !player.isShiftKeyDown()) {
            return reject(player, "self", "not sneaking");
        }
        if (!hasPermission(player, config)) {
            return reject(player, "self", "missing permission");
        }
        if (!CandyCooldowns.isReady(player)) {
            return reject(player, "self", "cooldown");
        }
        if (isAtMaxLevel(player, config)) {
            return reject(player, "self", "max level reached");
        }
        for (InteractionHand hand : InteractionHand.values()) {
            if (!config.selfUse.hands.allows(hand)) {
                continue;
            }
            ValidatedUse use = candyIn(player, hand, config);
            if (use != null) {
                return use;
            }
        }
        return reject(player, "self", "no usable candy in allowed hands");
    }

    public static ValidatedUse validateOther(ServerPlayer giver, ServerPlayer target, InteractionHand hand) {
        CandyXpConfig config = CandyXpConfig.get();
        if (!config.general.enabled || !config.otherUse.enabled) {
            return reject(giver, "other", "use disabled");
        }
        if ((giver.isSpectator() || target.isSpectator()) && !config.general.allowSpectators) {
            return reject(giver, "other", "spectator");
        }
        if (config.otherUse.requireSneaking && !giver.isShiftKeyDown()) {
            return reject(giver, "other", "not sneaking");
        }
        if (!config.otherUse.hands.allows(hand)) {
            return reject(giver, "other", "hand not allowed");
        }
        if (!hasPermission(giver, config)) {
            return reject(giver, "other", "missing permission");
        }
        if (!CandyCooldowns.isReady(giver)) {
            return reject(giver, "other", "cooldown");
        }
        if (isAtMaxLevel(target, config)) {
            return reject(giver, "other", "target at max level");
        }
        ValidatedUse use = candyIn(giver, hand, config);
        return use != null ? use : reject(giver, "other", "no usable candy in hand");
    }

    public static boolean hasPermission(ServerPlayer player, CandyXpConfig config) {
        int level = config.limits.requiredPermissionLevel;
        return level <= 0 || player.hasPermissions(level);
    }

    public static boolean isAtMaxLevel(ServerPlayer player, CandyXpConfig config) {
        int max = config.limits.maxPlayerLevel;
        return max > 0 && player.experienceLevel >= max;
    }

    public static ValidatedUse candyIn(ServerPlayer player, InteractionHand hand, CandyXpConfig config) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty()) {
            return null;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        CandyEntry entry = config.candy(id);
        if (entry == null || !entry.enabled || stack.getCount() < entry.consume) {
            return null;
        }
        return new ValidatedUse(player, hand, stack, entry);
    }

    private static ValidatedUse reject(ServerPlayer player, String kind, String reason) {
        if (CandyXpConfig.get().general.debugLogging) {
            CandyXp.LOGGER.info("Rejected {} use for {}: {}", kind, player.getGameProfile().getName(), reason);
        }
        return null;
    }
}
