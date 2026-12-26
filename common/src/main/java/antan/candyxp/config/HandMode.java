package antan.candyxp.config;

import net.minecraft.world.InteractionHand;

public enum HandMode {
    MAIN_HAND,
    OFF_HAND,
    BOTH;

    public boolean allows(InteractionHand hand) {
        return switch (this) {
            case MAIN_HAND -> hand == InteractionHand.MAIN_HAND;
            case OFF_HAND -> hand == InteractionHand.OFF_HAND;
            case BOTH -> true;
        };
    }
}
