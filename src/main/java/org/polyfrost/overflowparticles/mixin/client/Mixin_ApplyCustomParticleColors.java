package org.polyfrost.overflowparticles.mixin.client;

//? if >1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.particle.SingleQuadParticle;
//? if >=1.21.10 {
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Shadow;
//?} else {
/*import net.minecraft.util.FastColor;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}
//?} else {
/*import com.mojang.blaze3d.vertex.BufferBuilder;
import org.polyfrost.overflowparticles.client.OverflowParticlesClient;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///?}
import net.minecraft.client.particle.Particle;
import org.polyfrost.overflowparticles.client.config.ParticleConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.particles.VanillaParticles;
//? if <1.21.10 {
/*import org.jspecify.annotations.Nullable;
import org.polyfrost.overflowparticles.client.utils.ParticleBlend;
*///?}
import org.polyfrost.overflowparticles.client.utils.ParticleSpawner;
import org.polyfrost.compose.render.PolyColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.ToIntFunction;

//? if >=1.21.10 {
@Mixin(SingleQuadParticle.class)
//?} elif >1.8.9 {
/*// Sodium draws particles in methods of its own mixin, which only mixins with a higher priority can target
@Mixin(value = SingleQuadParticle.class, priority = 1500)
*///?} else {
/*@Mixin(BufferBuilder.class)
*///?}
public abstract class Mixin_ApplyCustomParticleColors {
    //? if =1.8.9 {
    /*@ModifyVariable(method = "color(FFFF)Lcom/mojang/blaze3d/vertex/BufferBuilder;", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private float overflowparticles$red(float value) {
        return OverflowParticlesClient.isRendering() ? overflowparticles$tint(OverflowParticlesClient.getRenderingEntity(), value, PolyColor::getRed) : value;
    }

    @ModifyVariable(method = "color(FFFF)Lcom/mojang/blaze3d/vertex/BufferBuilder;", at = @At("HEAD"), ordinal = 1, argsOnly = true)
    private float overflowparticles$green(float value) {
        return OverflowParticlesClient.isRendering() ? overflowparticles$tint(OverflowParticlesClient.getRenderingEntity(), value, PolyColor::getGreen) : value;
    }

    @ModifyVariable(method = "color(FFFF)Lcom/mojang/blaze3d/vertex/BufferBuilder;", at = @At("HEAD"), ordinal = 2, argsOnly = true)
    private float overflowparticles$blue(float value) {
        return OverflowParticlesClient.isRendering() ? overflowparticles$tint(OverflowParticlesClient.getRenderingEntity(), value, PolyColor::getBlue) : value;
    }

    @ModifyVariable(method = "color(FFFF)Lcom/mojang/blaze3d/vertex/BufferBuilder;", at = @At("HEAD"), ordinal = 3, argsOnly = true)
    private float overflowparticles$alpha(float value) {
        return OverflowParticlesClient.isRendering() ? overflowparticles$adjust(OverflowParticlesClient.getRenderingEntity(), value, PolyColor::getAlpha) : value;
    }
    *///?} elif >=1.21.10 {
    @Shadow
    protected float rCol;
    @Shadow
    protected float gCol;
    @Shadow
    protected float bCol;
    @Shadow
    protected float alpha;

    @ModifyExpressionValue(
            //? if >=26.1 {
            method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            //?} else {
            /*method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            *///?}
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;colorFromFloat(FFFF)I")
    )
    private int overflowparticles$customColor(int original) {
        ParticleConfig config = PerParticleConfigManager.getConfig((Particle) (Object) this);
        if (config == null || !config.getCustomColor() || config.getParticleType().equals(VanillaParticles.FOOTSTEP.getId())) {
            return original;
        }
        PolyColor color = config.getColor();
        return ARGB.colorFromFloat(
                ParticleSpawner.color(color.getAlpha(), this.alpha, config),
                ParticleSpawner.color(color.getRed(), this.rCol, config),
                ParticleSpawner.color(color.getGreen(), this.gCol, config),
                ParticleSpawner.color(color.getBlue(), this.bCol, config)
        );
    }
    //?} else {
    /*@ModifyExpressionValue(method = {"renderVertex", "sodium$emitVertices"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/SingleQuadParticle;rCol:F"))
    private float overflowparticles$redirectRCol(float original) {
        return overflowparticles$tint((Particle) (Object) this, original, PolyColor::getRed);
    }

    @ModifyExpressionValue(method = {"renderVertex", "sodium$emitVertices"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/SingleQuadParticle;gCol:F"))
    private float overflowparticles$redirectGCol(float original) {
        return overflowparticles$tint((Particle) (Object) this, original, PolyColor::getGreen);
    }

    @ModifyExpressionValue(method = {"renderVertex", "sodium$emitVertices"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/SingleQuadParticle;bCol:F"))
    private float overflowparticles$redirectBCol(float original) {
        return overflowparticles$tint((Particle) (Object) this, original, PolyColor::getBlue);
    }

    @ModifyExpressionValue(method = {"renderVertex", "sodium$emitVertices"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/SingleQuadParticle;alpha:F"))
    private float overflowparticles$redirectAlpha(float original) {
        return overflowparticles$adjust((Particle) (Object) this, original, PolyColor::getAlpha);
    }

    // Sodium 0.6 packs the color before this
    @ModifyVariable(method = "sodium$writeVertex", at = @At("HEAD"), ordinal = 0, argsOnly = true, require = 0, remap = false)
    private int overflowparticles$sodiumColor(int color) {
        ParticleConfig config = PerParticleConfigManager.getConfig((Particle) (Object) this);
        if (config == null || (!config.getCustomColor() && config.getBlendMode() != ParticleBlend.INVERT)) {
            return color;
        }
        return FastColor.ABGR32.color(
                Math.round(overflowparticles$redirectAlpha(FastColor.ABGR32.alpha(color) / 255f) * 255f),
                Math.round(overflowparticles$redirectBCol(FastColor.ABGR32.blue(color) / 255f) * 255f),
                Math.round(overflowparticles$redirectGCol(FastColor.ABGR32.green(color) / 255f) * 255f),
                Math.round(overflowparticles$redirectRCol(FastColor.ABGR32.red(color) / 255f) * 255f)
        );
    }
    *///?}

    //? if <1.21.10 {
    /*@Unique
    private static float overflowparticles$tint(@Nullable Particle particle, float original, ToIntFunction<PolyColor> pick) {
        ParticleConfig config = PerParticleConfigManager.getConfig(particle);
        boolean invert = config != null && config.getBlendMode() == ParticleBlend.INVERT;
        return overflowparticles$adjust(particle, invert ? 1f : original, pick);
    }

    @Unique
    private static float overflowparticles$adjust(@Nullable Particle particle, float original, ToIntFunction<PolyColor> pick) {
        ParticleConfig config = PerParticleConfigManager.getConfig(particle);
        if (config == null || !config.getCustomColor() || config.getParticleType().equals(VanillaParticles.FOOTSTEP.getId())) {
            return original;
        }

        PolyColor color = config.getColor();
        int newColor = pick.applyAsInt(color);
        // System.out.println(ParticleRegistry.location(config.getParticleType()) + " | Original: " + original + ", New: " + newColor);
        return ParticleSpawner.color(newColor, original, config);
    }
    *///?}
}
