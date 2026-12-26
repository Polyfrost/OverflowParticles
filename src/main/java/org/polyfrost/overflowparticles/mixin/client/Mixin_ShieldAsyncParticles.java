package org.polyfrost.overflowparticles.mixin.client;

//? if >1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.Vec3;
import org.polyfrost.overflowparticles.client.ParticleShield;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

// particles that AsyncParticles draws on the GPU never reach the hook in Mixin_TrackRenderState
@Pseudo
//? if >=26.1 {
@Mixin(targets = "fun.qu_an.minecraft.asyncparticles.client.core.particle.gpu_acceleration.IParticleRenderer", remap = false)
//?} else
//@Mixin(targets = "fabric.fun.qu_an.minecraft.asyncparticles.client.core.particle.gpu_acceleration.IParticleRenderer", remap = false)
public interface Mixin_ShieldAsyncParticles {
    // not an API, so a release that changes it must not crash the game
    @ModifyReturnValue(method = "shouldRenderParticle", at = @At("RETURN"), require = 0)
    private static boolean overflowparticles$shield(boolean original, @Coerce Object particle, Vec3 camera) {
        return original && !ParticleShield.hides((Particle) particle, camera.x, camera.y, camera.z, 1.0F);
    }
}
//?}
