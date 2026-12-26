package antan.candyxp.use;

import antan.candyxp.config.CandyXpConfig;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public final class CandyEffects {
    private CandyEffects() {
    }

    public static void play(ServerPlayer receiver) {
        CandyXpConfig.Effects effects = CandyXpConfig.get().effects;
        ServerLevel level = receiver.serverLevel();
        if (effects.playSound) {
            ResourceLocation id = ResourceLocation.tryParse(effects.soundId);
            SoundEvent sound = id == null ? null : BuiltInRegistries.SOUND_EVENT.get(id);
            if (sound != null) {
                level.playSound(null, receiver.getX(), receiver.getY(), receiver.getZ(), sound, SoundSource.PLAYERS, (float) effects.soundVolume, (float) effects.soundPitch);
            }
        }
        if (effects.spawnParticles && effects.particleCount > 0) {
            ResourceLocation id = ResourceLocation.tryParse(effects.particleId);
            ParticleType<?> type = id == null ? null : BuiltInRegistries.PARTICLE_TYPE.get(id);
            if (type instanceof ParticleOptions options) {
                double spread = effects.particleSpread;
                level.sendParticles(options, receiver.getX(), receiver.getY() + receiver.getBbHeight() * 0.5, receiver.getZ(), effects.particleCount, spread, spread, spread, 0.0);
            }
        }
    }
}
