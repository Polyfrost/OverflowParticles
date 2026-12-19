package org.polyfrost.overflowparticles.mixin.client;

//? if >1.8.9
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
//? if >1.8.9
import net.minecraft.world.phys.Vec3;
import org.polyfrost.overflowparticles.client.OverflowParticlesClient;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.polyfrost.overflowparticles.client.config.ParticleConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.particles.VanillaParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if >=1.21.10 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.particle.SingleQuadParticle;
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
//?} else
//import net.minecraft.client.renderer.state.QuadParticleRenderState;
//?} else {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//? if >1.8.9 {
import com.mojang.blaze3d.vertex.VertexConsumer;
//?} else {
/^import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
^///?}
import net.minecraft.client.particle.ParticleEngine;
*///?}

//? if >=1.21.10 {
@Mixin(SingleQuadParticle.class)
//?} else {
/*@Mixin(ParticleEngine.class)
*///?}
public class Mixin_TrackRenderState {
    //? if >=1.21.10 {
    @WrapMethod(method = "extract")
    private void overflowparticles$inline$updateRenderingEntityState(QuadParticleRenderState state, Camera camera, float partialTick, Operation<Void> original) {
        Particle instance = (Particle) (Object) this;
        Vec3 cam = camera.position();
        if (overflowparticles$insideShield(instance, cam.x, cam.y, cam.z, partialTick)) {
            return;
        }
        ParticleConfig config = PerParticleConfigManager.getConfig(instance);
        if (config != null && !config.getEnabled() && !config.getParticleType().equals(VanillaParticles.BLOCKS.getId())) {
            return;
        }
        original.call(state, camera, partialTick);
    }
    //?} elif >1.8.9 {
    /*@WrapOperation(
            method = "render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/Particle;render(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/Camera;F)V"
            )
    )
    private void overflowparticles$updateRenderingEntityState(
            Particle instance,
            VertexConsumer vertexConsumer,
            Camera camera,
            float tickDelta,
            Operation<Void> original
    ) {
        OverflowParticlesClient.setRenderingEntity(instance);
        Vec3 cam = camera.getPosition();
        if (overflowparticles$insideShield(instance, cam.x, cam.y, cam.z, tickDelta)) {
            return;
        }
        ParticleConfig config = PerParticleConfigManager.getConfig(instance);
        if (config != null && !config.getEnabled() && !config.getParticleType().equals(VanillaParticles.BLOCKS.getId())) {
            return;
        }

        if (config == null || config.getParticleType().equals(VanillaParticles.BLOCKS.getId())) {
            original.call(instance, vertexConsumer, camera, tickDelta);
            return;
        }

        OverflowParticlesClient.setRendering(true);
        OverflowParticlesClient.setRenderingEntity(instance);
        original.call(instance, vertexConsumer, camera, tickDelta);
        OverflowParticlesClient.setRendering(false);
    }
    *///?} else {
    /*@WrapWithCondition(
            method = {"render(Lnet/minecraft/world/entity/Entity;F)V", "renderLit(Lnet/minecraft/world/entity/Entity;F)V"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/particle/Particle;render(Lcom/mojang/blaze3d/vertex/BufferBuilder;Lnet/minecraft/world/entity/Entity;FFFFFF)V"
            )
    )
    private boolean overflowparticles$updateRenderingEntityState(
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
        OverflowParticlesClient.setRendering(false);
        double camX = overflowparticles$lerp(tickDelta, camera.xo, camera.x);
        double camY = overflowparticles$lerp(tickDelta, camera.yo, camera.y) + camera.getEyeHeight();
        double camZ = overflowparticles$lerp(tickDelta, camera.zo, camera.z);
        if (overflowparticles$insideShield(instance, camX, camY, camZ, tickDelta)) {
            return false;
        }
        ParticleConfig config = PerParticleConfigManager.getConfig(instance);
        if (config == null || config.getParticleType() == VanillaParticles.BLOCKS.getId()) {
            return true;
        }
        if (!config.getEnabled()) {
            return false;
        }
        // Mixin_ApplyCustomParticleColors recolors this particle's vertices while this is set.
        if (config.getCustomColor() && config.getParticleType() != VanillaParticles.FOOTSTEP.getId()) {
            OverflowParticlesClient.setRenderingEntity(instance);
            OverflowParticlesClient.setRendering(true);
        }
        return true;
    }

    @Inject(method = {"render(Lnet/minecraft/world/entity/Entity;F)V", "renderLit(Lnet/minecraft/world/entity/Entity;F)V"}, at = @At("RETURN"))
    private void overflowparticles$stopRendering(CallbackInfo ci) {
        OverflowParticlesClient.setRendering(false);
    }
    *///?}

    @Unique
    private static boolean overflowparticles$insideShield(Particle instance, double camX, double camY, double camZ, float partialTick) {
        if (!OverflowParticlesConfig.getModEnabled() || !OverflowParticlesConfig.getParticleShield()) {
            return false;
        }

        double dx = overflowparticles$lerp(partialTick, instance.xo, instance.x) - camX;
        double dy = overflowparticles$lerp(partialTick, instance.yo, instance.y) - camY;
        double dz = overflowparticles$lerp(partialTick, instance.zo, instance.z) - camZ;
        double size = OverflowParticlesConfig.getShieldSize();
        return dx * dx + dy * dy + dz * dz < size * size;
    }

    @Unique
    private static double overflowparticles$lerp(float delta, double start, double end) {
        return start + (end - start) * delta;
    }
}
