package antan.candyxp.fabric;

import antan.candyxp.CandyXp;
import net.fabricmc.api.ModInitializer;

public final class CandyXpFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CandyXp.init();
    }
}
