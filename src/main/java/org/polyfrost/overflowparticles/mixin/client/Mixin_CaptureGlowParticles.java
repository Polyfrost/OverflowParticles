package org.polyfrost.overflowparticles.mixin.client;

//? if >=26.2 {
//? if >=26.3 {
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
//?} else
//import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.QuadParticleFeatureRenderer;
import org.polyfrost.overflowparticles.client.glow.ParticleGlow;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} else
//import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;

//? if >=26.2 {
@Mixin(QuadParticleFeatureRenderer.class)
//?} else
//@Mixin(Particle.class)
public class Mixin_CaptureGlowParticles {
    //? if >=26.2 {
    @Shadow private GpuBufferSlice dynamicTransforms;

    @Inject(method = "finishPrepare", at = @At("TAIL"))
    private void overflowparticles$prepareGlowSource(FeatureFrameContext context, CallbackInfo ci) {
        ParticleGlow.prepare(context, dynamicTransforms);
    }

    @Inject(method = "finishExecute", at = @At("HEAD"))
    private void overflowparticles$releaseGlowSource(FeatureFrameContext context, CallbackInfo ci) {
        ParticleGlow.release();
    }
    //?}
}
