package antan.candyxp.config;

import antan.candyxp.CandyXp;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.architectury.platform.Platform;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class CandyXpConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String FILE_NAME = CandyXp.MOD_ID + ".json";
    private static volatile CandyXpConfig instance = new CandyXpConfig();

    public General general = new General();
    public SelfUse selfUse = new SelfUse();
    public OtherUse otherUse = new OtherUse();
    public Limits limits = new Limits();
    public Multipliers multipliers = new Multipliers();
    public Effects effects = new Effects();
    public Messages messages = new Messages();
    public Map<String, CandyEntry> candies = defaultCandies();

    public static final class General {
        public boolean enabled = true;
        public boolean debugLogging = false;
        public boolean consumeCandyInCreative = false;
        public boolean allowSpectators = false;
        public int reloadPermissionLevel = 2;
    }

    public static final class SelfUse {
        public boolean enabled = true;
        public boolean requireSneaking = true;
        public HandMode hands = HandMode.BOTH;
        public boolean swingArm = true;
    }

    public static final class OtherUse {
        public boolean enabled = true;
        public boolean requireSneaking = false;
        public HandMode hands = HandMode.BOTH;
        public boolean swingArm = true;
    }

    public static final class Limits {
        public int cooldownTicks = 0;
        public int maxPlayerLevel = 0;
        public int requiredPermissionLevel = 0;
    }

    public static final class Multipliers {
        public double global = 1.0;
        public double self = 1.0;
        public double other = 1.0;
    }

    public static final class Effects {
        public boolean playSound = true;
        public String soundId = "cobblemon:item.medicine.candy.use";
        public double soundVolume = 1.0;
        public double soundPitch = 1.0;
        public boolean spawnParticles = true;
        public String particleId = "minecraft:happy_villager";
        public int particleCount = 12;
        public double particleSpread = 0.5;
    }

    public static final class Messages {
        public boolean actionBar = true;
        public boolean chat = false;
        public boolean notifyReceiver = true;
        public boolean notifyGiver = true;
    }

    public static CandyXpConfig get() {
        return instance;
    }

    public CandyEntry candy(ResourceLocation id) {
        return candies.get(id.toString());
    }

    public static synchronized boolean load() {
        return load(true);
    }

    public static synchronized boolean reload() {
        return load(false);
    }

    private static boolean load(boolean fallbackToDefaults) {
        Path path = Platform.getConfigFolder().resolve(FILE_NAME);
        CandyXpConfig loaded = null;
        boolean writeBack = true;
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                loaded = GSON.fromJson(reader, CandyXpConfig.class);
            } catch (IOException | JsonParseException exception) {
                CandyXp.LOGGER.error("Failed to read {}", path, exception);
                if (!fallbackToDefaults) {
                    return false;
                }
                writeBack = false;
            }
        }
        if (loaded == null) {
            loaded = new CandyXpConfig();
        }
        loaded.validate();
        instance = loaded;
        if (writeBack) {
            save(path);
        }
        return true;
    }

    private static void save(Path path) {
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(instance, writer);
            }
        } catch (IOException exception) {
            CandyXp.LOGGER.error("Failed to write {}", path, exception);
        }
    }

    private void validate() {
        if (general == null) general = new General();
        if (selfUse == null) selfUse = new SelfUse();
        if (otherUse == null) otherUse = new OtherUse();
        if (limits == null) limits = new Limits();
        if (multipliers == null) multipliers = new Multipliers();
        if (effects == null) effects = new Effects();
        if (messages == null) messages = new Messages();

        if (selfUse.hands == null) selfUse.hands = HandMode.BOTH;
        if (otherUse.hands == null) otherUse.hands = HandMode.BOTH;

        general.reloadPermissionLevel = clamp(general.reloadPermissionLevel, 0, 4);
        limits.cooldownTicks = clamp(limits.cooldownTicks, 0, 72000);
        limits.maxPlayerLevel = clamp(limits.maxPlayerLevel, 0, 100000);
        limits.requiredPermissionLevel = clamp(limits.requiredPermissionLevel, 0, 4);

        multipliers.global = clamp(multipliers.global, 0.0, 1000.0);
        multipliers.self = clamp(multipliers.self, 0.0, 1000.0);
        multipliers.other = clamp(multipliers.other, 0.0, 1000.0);

        effects.soundId = validId(effects.soundId, "cobblemon:item.medicine.candy.use");
        effects.particleId = validId(effects.particleId, "minecraft:happy_villager");
        effects.soundVolume = clamp(effects.soundVolume, 0.0, 10.0);
        effects.soundPitch = clamp(effects.soundPitch, 0.1, 2.0);
        effects.particleCount = clamp(effects.particleCount, 0, 200);
        effects.particleSpread = clamp(effects.particleSpread, 0.0, 5.0);

        Map<String, CandyEntry> cleaned = new LinkedHashMap<>();
        if (candies != null) {
            for (Map.Entry<String, CandyEntry> entry : candies.entrySet()) {
                ResourceLocation id = entry.getKey() == null ? null : ResourceLocation.tryParse(entry.getKey().trim().toLowerCase(Locale.ROOT));
                if (id == null) {
                    CandyXp.LOGGER.warn("Ignoring invalid candy id '{}'", entry.getKey());
                    continue;
                }
                CandyEntry value = entry.getValue() == null ? new CandyEntry() : entry.getValue();
                value.validate();
                cleaned.put(id.toString(), value);
            }
        }
        candies = cleaned.isEmpty() ? defaultCandies() : cleaned;
    }

    private static Map<String, CandyEntry> defaultCandies() {
        Map<String, CandyEntry> map = new LinkedHashMap<>();
        map.put("cobblemon:exp_candy_xs", new CandyEntry(XpMode.POINTS, 10));
        map.put("cobblemon:exp_candy_s", new CandyEntry(XpMode.POINTS, 40));
        map.put("cobblemon:exp_candy_m", new CandyEntry(XpMode.POINTS, 120));
        map.put("cobblemon:exp_candy_l", new CandyEntry(XpMode.POINTS, 400));
        map.put("cobblemon:exp_candy_xl", new CandyEntry(XpMode.POINTS, 1200));
        map.put("cobblemon:rare_candy", new CandyEntry(XpMode.LEVELS, 1));
        return map;
    }

    private static String validId(String value, String fallback) {
        if (value == null) {
            return fallback;
        }
        ResourceLocation id = ResourceLocation.tryParse(value.trim().toLowerCase(Locale.ROOT));
        return id == null ? fallback : id.toString();
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        if (Double.isNaN(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }
}
