package org.polyfrost.overflowparticles.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//? if >1.8.9
import net.minecraft.client.particle.SingleQuadParticle;
//? if <1.21.10
//import net.minecraft.client.particle.Particle;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
//? if <1.21.10 {
/*import org.polyfrost.overflowparticles.client.ParticlePreview;
import org.polyfrost.overflowparticles.client.config.ParticleConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.utils.ParticleBlend;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if >1.8.9 && <1.21.10
//import org.spongepowered.asm.mixin.injection.ModifyVariable;

//? if >=1.21.10 {
@Mixin(SingleQuadParticle.class)
//?} elif >1.8.9 {
/*// Sodium draws particles in methods of its own mixin, which only mixins with a higher priority can target
@Mixin(value = SingleQuadParticle.class, priority = 1500)
*///?} else
//@Mixin(Particle.class)
public class Mixin_StaticParticleColor {
    // Full bright packed lightmap. shortcut: the light is still looked up when static color is on (the wrapper that
    // skipped it boxed every call); the option is off by default, so make the lookup skippable if it becomes common.
    @Unique
    private static final int STATIC_PARTICLE_COLOR = 15728880;

    @ModifyExpressionValue(
            //? if >=26.1 {
            method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            //?} elif >=1.21.10 {
            /*method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            *///?} elif >1.8.9 {
            /*method = {"renderRotatedQuad(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Quaternionf;FFFF)V", "sodium$emitVertices"},
            *///?} else {
            /*method = "render",
            *///?}
            at = @At(
                    value = "INVOKE",
                    //? if >=26.1 {
                    target = "Lnet/minecraft/client/particle/SingleQuadParticle;getLightCoords(F)I"
                    //?} elif >1.8.9 {
                    /*target = "Lnet/minecraft/client/particle/SingleQuadParticle;getLightColor(F)I"
                    *///?} else {
                    /*target = "Lnet/minecraft/client/particle/Particle;getLightLevel(F)I"
                    *///?}
            )
    )
    private int overflowparticles$staticParticleColor(int original) {
        //? if <1.21.10 {
        /*if (ParticlePreview.active) return STATIC_PARTICLE_COLOR;
        ParticleConfig config = PerParticleConfigManager.getConfig((Particle) (Object) this);
        if (config != null && config.getBlendMode() == ParticleBlend.INVERT) return STATIC_PARTICLE_COLOR;
        *///?}
        return OverflowParticlesConfig.getModEnabled() && OverflowParticlesConfig.isStaticParticleColor()
                ? STATIC_PARTICLE_COLOR
                : original;
    }

    //? if >1.8.9 && <1.21.10 {
    /*// Sodium 0.6
    @ModifyVariable(method = "sodium$writeVertex", at = @At("HEAD"), ordinal = 1, argsOnly = true, require = 0, remap = false)
    private int overflowparticles$sodiumLight(int light) {
        return overflowparticles$staticParticleColor(light);
    }
    *///?}
}
