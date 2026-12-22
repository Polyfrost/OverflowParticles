package org.polyfrost.overflowparticles.mixin.client;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.Particle;
//? if >1.8.9 {
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
//?} else {
/*import net.minecraft.client.entity.particle.FireworksParticles;
import net.minecraft.entity.particle.ParticleType;
*///?}
import org.jspecify.annotations.Nullable;
import org.polyfrost.overflowparticles.client.ParticlePreview;
import org.polyfrost.overflowparticles.client.config.ParticleConfig;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.particles.VanillaParticles;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if >1.8.9 {
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//?}
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ParticleEngine.class)
public class Mixin_SetParticleIds {
    //? if >1.8.9 {
    @Unique
    private @Nullable ParticleType<?> overflowparticles$currentType;

    @Inject(
            method = "createParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD")
    )
    private void overflowparticles$captureTypeA(ParticleOptions options, double d, double e, double f, double g, double h, double i, CallbackInfoReturnable<Particle> cir) {
        overflowparticles$currentType = options.getType();
    }

    @ModifyArg(
            method = "createParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/ParticleEngine;add(Lnet/minecraft/client/particle/Particle;)V"
            )
    )
    private Particle overflowparticles$setType(Particle effect) {
        if (overflowparticles$currentType != null) {
            effect.overflowparticles$setId(overflowparticles$currentType);
        }
        return effect;
    }

    @WrapMethod(method = "add(Lnet/minecraft/client/particle/Particle;)V")
    private void overflowparticles$inline$handleRawParticle(Particle effect, Operation<Void> original) {
        if (effect instanceof BreakingItemParticle) {
            effect.overflowparticles$setId(VanillaParticles.ITEM_EAT_BREAK.getId());
        }

        if (!ParticlePreview.capture(effect) && overflowparticles$shouldSpawn(effect.overflowparticles$getId())) {
            original.call(effect);
        }
    }
    //?} else {
    /*@Unique private @Nullable ParticleType overflowparticles$currentType;

    @WrapMethod(method = "addParticle(IDDDDDD[I)Lnet/minecraft/client/particle/Particle;")
    private @Nullable Particle overflowparticles$inline$captureTypeA(int type, double d, double e, double f, double g, double h, double i, int[] parameters, Operation<Particle> original) {
        overflowparticles$currentType = ParticleType.byId(type);
        return overflowparticles$shouldSpawn(overflowparticles$currentType) ? original.call(type, d, e, f, g, h, i, parameters) : null;
    }

    @ModifyArg(
            method = "addParticle(IDDDDDD[I)Lnet/minecraft/client/particle/Particle;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/ParticleEngine;add(Lnet/minecraft/client/particle/Particle;)V"
            )
    )
    private Particle overflowparticles$setType(Particle effect) {
        if (overflowparticles$currentType != null) {
            effect.overflowparticles$setId(overflowparticles$currentType);
        }
        return effect;
    }

    @WrapMethod(method = "add(Lnet/minecraft/client/particle/Particle;)V")
    private void overflowparticles$inline$handleRawParticle(Particle effect, Operation<Void> original) {
        if (effect instanceof FireworksParticles.Spark || effect instanceof FireworksParticles.Overlay) {
            effect.overflowparticles$setId(VanillaParticles.FIREWORK_SPARK.getId());
        }

        if (!ParticlePreview.capture(effect) && overflowparticles$shouldSpawn(effect.overflowparticles$getId())) {
            original.call(effect);
        }
    }
    *///?}

    @Unique
    //? if >1.8.9 {
    private boolean overflowparticles$shouldSpawn(@Nullable ParticleType<?> type) {
    //?} else
    //private boolean overflowparticles$shouldSpawn(@Nullable ParticleType type) {
        if (!OverflowParticlesConfig.getModEnabled() || type == null) {
            return true;
        }

        ParticleConfig config = PerParticleConfigManager.getConfigByType(type);
        return config == null || config.getEnabled();
    }
}
