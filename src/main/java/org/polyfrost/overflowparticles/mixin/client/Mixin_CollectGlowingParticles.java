package org.polyfrost.overflowparticles.mixin.client;

//? if >=1.21.10 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SingleQuadParticle;
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
//?} else
//import net.minecraft.client.renderer.state.QuadParticleRenderState;
import org.polyfrost.overflowparticles.client.config.ParticleConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.glow.ParticleGlow;
import org.spongepowered.asm.mixin.injection.At;
//?} else
//import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21.10 {
@Mixin(SingleQuadParticle.class)
//?} else
//@Mixin(Particle.class)
public class Mixin_CollectGlowingParticles {
    //? if >=1.21.10 {
    //? if >=26.1 {
    @WrapOperation(
            method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;add(Lnet/minecraft/client/particle/SingleQuadParticle$Layer;FFFFFFFFFFFFII)V")
    )
    //?} else {
    /*@WrapOperation(
            method = "extractRotatedQuad(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lorg/joml/Quaternionf;FFFF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/state/QuadParticleRenderState;add(Lnet/minecraft/client/particle/SingleQuadParticle$Layer;FFFFFFFFFFFFII)V")
    )
    *///?}
    private void overflowparticles$collectGlowingParticle(
            QuadParticleRenderState state,
            SingleQuadParticle.Layer layer,
            float x, float y, float z,
            float xRot, float yRot, float zRot, float wRot,
            float scale,
            float u0, float u1, float v0, float v1,
            int color, int lightCoords,
            Operation<Void> original
    ) {
        original.call(state, layer, x, y, z, xRot, yRot, zRot, wRot, scale, u0, u1, v0, v1, color, lightCoords);
        if (!ParticleGlow.isEnabled()) return;
        ParticleConfig config = PerParticleConfigManager.getConfig((Particle) (Object) this);
        if (config != null && config.getGlow()) {
            ParticleGlow.SOURCE.add(layer, x, y, z, xRot, yRot, zRot, wRot, scale, u0, u1, v0, v1, color, lightCoords);
            ParticleGlow.hasSource = true;
        }
    }
    //?}
}
