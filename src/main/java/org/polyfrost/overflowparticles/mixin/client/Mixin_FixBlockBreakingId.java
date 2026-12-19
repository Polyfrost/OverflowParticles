package org.polyfrost.overflowparticles.mixin.client;

//? if =1.8.9 {
/*import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.entity.particle.BlockParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.entity.particle.ParticleType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public class Mixin_FixBlockBreakingId {
    @Inject(
            method = "add(Lnet/minecraft/client/entity/particle/Particle;)V",
            at = @At("HEAD")
    )
    private void overflowparticles$checkDiggingEffects(Particle effect, CallbackInfo ci) {
        if (effect instanceof BlockParticle) {
            effect.overflowparticles$setId(ParticleType.BLOCK_CRACK);
        }
    }
}
*///?}
