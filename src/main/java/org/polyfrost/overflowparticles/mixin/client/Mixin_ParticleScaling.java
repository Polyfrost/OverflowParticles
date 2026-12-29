package org.polyfrost.overflowparticles.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.particle.Particle;
//? if >1.8.9
import net.minecraft.client.particle.SingleQuadParticle;
import org.polyfrost.overflowparticles.client.config.ParticleConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >1.8.9 && <1.21.10 {
/*import org.joml.Vector3f;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}

//? if >=1.21.10 {
@Mixin(value = SingleQuadParticle.class)
//?} elif >1.8.9 {
/*// Sodium draws particles in methods of its own mixin, which only mixins with a higher priority can target
@Mixin(value = SingleQuadParticle.class, priority = 1500)
*///?} else
//@Mixin(value = Particle.class)
public class Mixin_ParticleScaling {
    // Wraps the call site instead of injecting into getQuadSize so subclass overrides
    // (e.g. CritParticle) are scaled too
    @ModifyExpressionValue(
            //? if >=26.1 {
            method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            //?} else if >=1.21.10 {
            /*method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            *///?} elif >1.8.9 {
            /*method = "renderRotatedQuad(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Quaternionf;FFFF)V",
            *///?} else {
            /*method = "render",
            *///?}
            //? if >1.8.9 {
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/SingleQuadParticle;getQuadSize(F)F")
            //?} else
            //at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/Particle;size:F")
    )
    private float overflowparticles$overrideScale(float original) {
        ParticleConfig config = PerParticleConfigManager.getConfig((Particle) (Object) this);
        if (config == null) {
            return original;
        }

        return original * config.getSize();
    }

    //? if >1.8.9 && <1.21.10 {
    /*// Sodium 0.8 multiplies the size into these two vectors, and sets them again for every particle
    @ModifyVariable(method = "sodium$emitVertices", at = @At("HEAD"), ordinal = 0, argsOnly = true, require = 0, remap = false)
    private Vector3f overflowparticles$sodiumLeft(Vector3f left) {
        return left.mul(overflowparticles$overrideScale(1f));
    }

    @ModifyVariable(method = "sodium$emitVertices", at = @At("HEAD"), ordinal = 1, argsOnly = true, require = 0, remap = false)
    private Vector3f overflowparticles$sodiumUp(Vector3f up) {
        return up.mul(overflowparticles$overrideScale(1f));
    }

    // Sodium 0.6
    @ModifyVariable(method = "sodium$writeVertex", at = @At("HEAD"), ordinal = 5, argsOnly = true, require = 0, remap = false)
    private float overflowparticles$sodiumSize(float size) {
        return overflowparticles$overrideScale(size);
    }
    *///?}
}
