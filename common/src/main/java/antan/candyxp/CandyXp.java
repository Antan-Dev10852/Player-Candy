package antan.candyxp;

import antan.candyxp.client.CandyXpClient;
import antan.candyxp.command.CandyXpCommands;
import antan.candyxp.config.CandyXpConfig;
import antan.candyxp.network.CandyXpNetwork;
import antan.candyxp.use.CandyCooldowns;
import antan.candyxp.use.CandyInteractions;
import com.mojang.logging.LogUtils;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public final class CandyXp {
    public static final String MOD_ID = "candyxp";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static boolean initialized;

    private CandyXp() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        CandyXpConfig.load();
        CandyCooldowns.init();
        CandyXpNetwork.init();
        CandyInteractions.init();
        CandyXpCommands.init();
        EnvExecutor.runInEnv(Env.CLIENT, () -> CandyXpClient::init);
        LOGGER.info("Initializing {} with {} configured candies", MOD_ID, CandyXpConfig.get().candies.size());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
