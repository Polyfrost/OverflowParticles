package org.polyfrost.overflowparticles.mixin.client;

//? if >=26.1 {
//? if >=26.2 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.feature.QuadParticleFeatureRenderer;
//?} else
//import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.SingleQuadParticle;
//? if >=26.3 {
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import org.polyfrost.overflowparticles.client.BlendedParticles;
//?}
import org.polyfrost.overflowparticles.client.utils.ParticleBlend;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//~ if <26.2 'QuadParticleFeatureRenderer' -> 'SingleQuadParticle.Layer'
@Mixin(QuadParticleFeatureRenderer.class)
public class Mixin_BlendedParticleOrder {
    //? if >=26.2 {
    @WrapOperation(
            method = "prepareGroup",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/SingleQuadParticle$Layer;translucent()Z")
    )
    //?}
    //? if >=26.3 {
    private boolean overflowparticles$drawBlendsLast(
            SingleQuadParticle.Layer layer, Operation<Boolean> original, @Local(argsOnly = true) FeatureFrameContext context,
            @Local QuadParticleFeatureRenderer.Submit submit
    ) {
        Integer mode = ParticleBlend.mode(layer);
        if (mode == null) return original.call(layer);
        if (!Minecraft.getInstance().gameRenderer.useImprovedTransparency()) return true;
        if (!submit.translucent()) BlendedParticles.add(context, submit.particles(), layer, mode);
        return !submit.translucent();
    }
    //?} elif >=26.2 {
    /*private boolean overflowparticles$drawBlendsLast(SingleQuadParticle.Layer layer, Operation<Boolean> original) {
        boolean fabulous = Minecraft.getInstance().levelRenderer.particlesTarget() != null;
        return ParticleBlend.mode(layer) == null || fabulous ? original.call(layer) : true;
    }
    *///?} else {
    /*@ModifyReturnValue(method = "translucent", at = @At("RETURN"))
    private boolean overflowparticles$drawBlendsLast(boolean original) {
        return original || ParticleBlend.mode((SingleQuadParticle.Layer) (Object) this) != null
                && Minecraft.getInstance().levelRenderer.getParticlesTarget() == null;
    }
    *///?}
}
//?}
