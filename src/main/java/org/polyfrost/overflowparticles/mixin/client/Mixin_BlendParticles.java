package org.polyfrost.overflowparticles.mixin.client;

//? if >=1.21.11 {
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.particle.QuadParticleGroup;
import net.minecraft.client.particle.SingleQuadParticle;
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
//?} else
//import net.minecraft.client.renderer.state.QuadParticleRenderState;
import org.jspecify.annotations.Nullable;
import org.polyfrost.overflowparticles.client.BlendingRenderState;
import org.polyfrost.overflowparticles.client.config.ParticleConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.utils.ParticleBlend;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(QuadParticleGroup.class)
public class Mixin_BlendParticles {
    @Unique
    private @Nullable BlendingRenderState overflowparticles$blending;

    @ModifyArg(
            method = "extractRenderState",
            //? if >=26.1 {
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/SingleQuadParticle;extract(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lnet/minecraft/client/Camera;F)V")
            //?} else {
            /*at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/SingleQuadParticle;extract(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lnet/minecraft/client/Camera;F)V")
            *///?}
    )
    private QuadParticleRenderState overflowparticles$blend(QuadParticleRenderState state, @Local SingleQuadParticle particle) {
        ParticleConfig config = PerParticleConfigManager.getConfig(particle);
        if (config == null || config.getBlendMode() == ParticleBlend.NORMAL) return state;
        if (this.overflowparticles$blending == null) this.overflowparticles$blending = new BlendingRenderState(state, config);
        this.overflowparticles$blending.setConfig(config);
        return this.overflowparticles$blending;
    }
}
//?}
