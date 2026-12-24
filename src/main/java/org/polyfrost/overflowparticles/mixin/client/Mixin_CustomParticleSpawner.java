package org.polyfrost.overflowparticles.mixin.client;

//? if >1.8.9 {
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
//?} else {
/*import net.minecraft.entity.particle.ParticleType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
*///?}
import net.minecraft.world.level.Level;
import org.polyfrost.overflowparticles.client.config.ParticleConfig;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.utils.ParticleSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >1.8.9 {
@Mixin(value = ClientLevel.class, priority = 999)
public class Mixin_CustomParticleSpawner {
    @Inject(
            //? if >=1.21.4 {
            method = "addParticle(Lnet/minecraft/core/particles/ParticleOptions;ZZDDDDDD)V",
            //?} else {
            /*method = "addParticle(Lnet/minecraft/core/particles/ParticleOptions;ZDDDDDD)V",
            *///?}
            at = @At("HEAD"),
            cancellable = true
    )
    private void overflowparticles$useCustomSpawner(
            ParticleOptions options,
            boolean ignoreRange,
            //? if >=1.21.4 {
            boolean alwaysShow,
            //?}
            double x,
            double y,
            double z,
            double xOffset,
            double yOffset,
            double zOffset,
            CallbackInfo ci
    ) {
        if (overflowparticles$replaceSpawn(options, ignoreRange, x, y, z, xOffset, yOffset, zOffset)) {
            ci.cancel();
        }
    }

    @Inject(method = "addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V", at = @At("HEAD"), cancellable = true)
    private void overflowparticles$useCustomSpawnerNoRange(
            ParticleOptions options,
            double x,
            double y,
            double z,
            double xOffset,
            double yOffset,
            double zOffset,
            CallbackInfo ci
    ) {
        if (overflowparticles$replaceSpawn(options, false, x, y, z, xOffset, yOffset, zOffset)) {
            ci.cancel();
        }
    }

    // true when the particle is hidden or spawned through ParticleSpawner instead of vanilla
    @Unique
    private boolean overflowparticles$replaceSpawn(
            ParticleOptions options,
            boolean ignoreRange,
            double x,
            double y,
            double z,
            double xOffset,
            double yOffset,
            double zOffset
    ) {
        if (ParticleSpawner.isMultiplied()) {
            ParticleSpawner.setMultiplied(false);
            return false;
        }

        ParticleType<?> type = options.getType();
        ParticleConfig config = PerParticleConfigManager.getConfigByType(type);
        if (!OverflowParticlesConfig.getModEnabled() || config == null) {
            return false;
        }

        if (!config.getEnabled()) {
            return true;
        }

        if (config.getMultiplier() == 1) {
            return false;
        }

        ParticleSpawner.spawn(options, config, (Level) (Object) this, ignoreRange, x, y, z, xOffset, yOffset, zOffset);
        return true;
    }
}
//?} else {
/*@Mixin(value = Level.class, priority = 999)
public class Mixin_CustomParticleSpawner {
    @Shadow @Final public boolean isClient;

    @Inject(method = "addParticle(IZDDDDDD[I)V", at = @At("HEAD"), cancellable = true)
    private void overflowparticles$useCustomSpawner(
            int particleId,
            boolean ignoreRange,
            double x,
            double y,
            double z,
            double xOffset,
            double yOffset,
            double zOffset,
            int[] parameters,
            CallbackInfo ci
    ) {
        if (overflowparticles$replaceSpawn(particleId, ignoreRange, x, y, z, xOffset, yOffset, zOffset, parameters)) {
            ci.cancel();
        }
    }

    // true when the particle is hidden or spawned through ParticleSpawner instead of vanilla
    @Unique
    private boolean overflowparticles$replaceSpawn(
            int particleId,
            boolean ignoreRange,
            double x,
            double y,
            double z,
            double xOffset,
            double yOffset,
            double zOffset,
            int[] parameters
    ) {
        if (!this.isClient) {
            return false;
        }

        if (ParticleSpawner.isMultiplied()) {
            ParticleSpawner.setMultiplied(false);
            return false;
        }

        ParticleType type = ParticleType.byId(particleId);
        ParticleConfig config = PerParticleConfigManager.getConfigByType(type);
        if (!OverflowParticlesConfig.getModEnabled() || config == null) {
            return false;
        }

        if (!config.getEnabled()) {
            return true;
        }

        if (config.getMultiplier() == 1) {
            return false;
        }

        ParticleSpawner.spawn(type, config, (Level) (Object) this, ignoreRange, x, y, z, xOffset, yOffset, zOffset, parameters);
        return true;
    }
}
*///?}
