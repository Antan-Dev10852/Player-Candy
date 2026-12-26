package antan.candyxp.use;

import antan.candyxp.config.CandyEntry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public record ValidatedUse(ServerPlayer player, InteractionHand hand, ItemStack stack, CandyEntry entry) {
}
