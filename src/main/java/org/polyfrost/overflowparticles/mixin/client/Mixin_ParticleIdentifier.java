package org.polyfrost.overflowparticles.mixin.client;

import net.minecraft.client.particle.Particle;
//? if >1.8.9 {
import net.minecraft.core.particles.ParticleType;
//?} else
//import net.minecraft.entity.particle.ParticleType;
import org.jspecify.annotations.Nullable;
import org.polyfrost.overflowparticles.client.config.ParticleConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.utils.ParticleIdentifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Particle.class)
public class Mixin_ParticleIdentifier implements ParticleIdentifier {
    @Unique
    private @Nullable ParticleConfig overflowparticles$config;
    @Unique
    private boolean overflowparticles$configResolved;
    @Unique
    private float overflowparticles$gameAlpha;
    @Unique
    private float overflowparticles$fadedAlpha = Float.NaN;

    //? if >1.8.9 {
    @Unique
    private @Nullable ParticleType<?> overflowparticles$id;

    @Override
    public @Nullable ParticleType<?> overflowparticles$getId() {
        return overflowparticles$id;
    }

    @Override
    public void overflowparticles$setId(ParticleType<?> id) {
        this.overflowparticles$id = id;
        this.overflowparticles$configResolved = false;
    }
    //?} else {
    /*@Unique private @Nullable ParticleType overflowparticles$id;

    @Override
    public @Nullable ParticleType overflowparticles$getId() {
        return overflowparticles$id;
    }

    @Override
    public void overflowparticles$setId(ParticleType id) {
        this.overflowparticles$id = id;
        this.overflowparticles$configResolved = false;
    }
    *///?}

    @Override
    public @Nullable ParticleConfig overflowparticles$getConfig() {
        if (!overflowparticles$configResolved) {
            overflowparticles$config = PerParticleConfigManager.getConfigByType(overflowparticles$id);
            overflowparticles$configResolved = overflowparticles$config != null || !PerParticleConfigManager.getConfigs().isEmpty();
        }
        return overflowparticles$config;
    }

    // shortcut: an alpha the game lowers step by step, like campfire smoke's, still fades again each tick,
    // restore it before the particle ticks if that is too fast
    @Override
    public float overflowparticles$fade(float alpha, float opacity) {
        if (alpha != overflowparticles$fadedAlpha) {
            overflowparticles$gameAlpha = alpha;
        }
        overflowparticles$fadedAlpha = overflowparticles$gameAlpha * opacity;
        return overflowparticles$fadedAlpha;
    }
}
