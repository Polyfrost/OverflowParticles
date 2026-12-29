package org.polyfrost.overflowparticles.mixin.client;

//? if >=1.21.10 {
import net.minecraft.client.particle.SingleQuadParticle;
import org.polyfrost.overflowparticles.client.ParticleFade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SingleQuadParticle.class)
public abstract class Mixin_ParticleFading {
    // Polydium turns off its fast particle extraction if it doesn't recognize this name
    @Inject(method = "extract", at = @At("HEAD"))
    private void overflowparticles$overflowparticle$fade(CallbackInfo ci) {
        ParticleFade.apply((SingleQuadParticle) (Object) this);
    }
}
//?} elif =1.8.9 {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.world.entity.Entity;
import org.polyfrost.overflowparticles.client.ParticleFade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ParticleEngine.class)
public abstract class Mixin_ParticleFading {
    @WrapWithCondition(
            method = {"render(Lnet/minecraft/world/entity/Entity;F)V", "renderLit(Lnet/minecraft/world/entity/Entity;F)V"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/Particle;render(Lcom/mojang/blaze3d/vertex/BufferBuilder;Lnet/minecraft/world/entity/Entity;FFFFFF)V"
            )
    )
    private boolean overflowparticles$fade(
            Particle instance,
            BufferBuilder bufferBuilder,
            Entity camera,
            float tickDelta,
            float dx,
            float dy,
            float dz,
            float forwards,
            float sideways
    ) {
        ParticleFade.apply(instance);
        return true;
    }
}
*///?}
