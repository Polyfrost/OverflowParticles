package org.polyfrost.overflowparticles.mixin.client;

//? if >1.8.9
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
//? if >1.8.9
import net.minecraft.world.phys.Vec3;
import org.polyfrost.overflowparticles.client.OverflowParticlesClient;
import org.polyfrost.overflowparticles.client.ParticlePreview;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.polyfrost.overflowparticles.client.config.ParticleConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.particles.VanillaParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//? if >=1.21.10 {
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.particle.QuadParticleGroup;
import net.minecraft.client.particle.SingleQuadParticle;
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
//?} else
//import net.minecraft.client.renderer.state.QuadParticleRenderState;
//?} else {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.polyfrost.overflowparticles.client.utils.ParticleBlend;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.jspecify.annotations.Nullable;
//?} else {
/^import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.world.entity.Entity;
^///?}
import net.minecraft.client.particle.ParticleEngine;
*///?}

//? if >=1.21.10 {
@Mixin(QuadParticleGroup.class)
//?} else {
/*@Mixin(ParticleEngine.class)
*///?}
public class Mixin_TrackRenderState {
    //? if >=1.21.10 {
    @WrapWithCondition(
            method = "extractRenderState",
            //? if >=26.1 {
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/SingleQuadParticle;extract(Lnet/minecraft/client/renderer/state/level/QuadParticleRenderState;Lnet/minecraft/client/Camera;F)V")
            //?} else {
            /*at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/SingleQuadParticle;extract(Lnet/minecraft/client/renderer/state/QuadParticleRenderState;Lnet/minecraft/client/Camera;F)V")
            *///?}
    )
    private boolean overflowparticles$shouldRender(SingleQuadParticle instance, QuadParticleRenderState state, Camera camera, float partialTick) {
        Vec3 cam = camera.position();
        if (overflowparticles$insideShield(instance, cam.x, cam.y, cam.z, partialTick)) {
            return false;
        }
        ParticleConfig config = PerParticleConfigManager.getConfig(instance);
        return config == null || config.getEnabled() || config.getParticleType().equals(VanillaParticles.BLOCKS.getId());
    }
    //?} elif >1.8.9 {
    /*@Unique
    private static @Nullable BufferBuilder overflowparticles$builder;

    @WrapOperation(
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
            original.call(instance, overflowparticles$blend(vertexConsumer, ParticleBlend.NORMAL), camera, tickDelta);
            return;
        }

        OverflowParticlesClient.setRendering(true);
        OverflowParticlesClient.setRenderingEntity(instance);
        original.call(instance, overflowparticles$blend(vertexConsumer, config.getBlendMode()), camera, tickDelta);
        OverflowParticlesClient.setRendering(false);
    }

    @Unique
    private static VertexConsumer overflowparticles$blend(VertexConsumer consumer, int mode) {
        VertexConsumer current = overflowparticles$builder != null ? overflowparticles$builder : consumer;
        if (ParticleBlend.isActive(mode) || !(current instanceof BufferBuilder builder)) {
            return current;
        }
        MeshData mesh = builder.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
        ParticleBlend.switchTo(mode);
        overflowparticles$builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        return overflowparticles$builder;
    }

    @ModifyReceiver(
            method = "render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;F)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;build()Lcom/mojang/blaze3d/vertex/MeshData;")
    )
    private BufferBuilder overflowparticles$buildCurrent(BufferBuilder builder) {
        BufferBuilder current = overflowparticles$builder != null ? overflowparticles$builder : builder;
        overflowparticles$builder = null;
        return current;
    }

    @Inject(
            method = "render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;F)V",
            at = {
                    @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleRenderType;begin(Lcom/mojang/blaze3d/vertex/Tesselator;Lnet/minecraft/client/renderer/texture/TextureManager;)Lcom/mojang/blaze3d/vertex/BufferBuilder;"),
                    @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;depthMask(Z)V")
            }
    )
    private void overflowparticles$resetBlend(CallbackInfo ci) {
        ParticleBlend.reset();
    }
    *///?} else {
    /*@WrapWithCondition(
            method = {"render(Lnet/minecraft/world/entity/Entity;F)V", "renderLit(Lnet/minecraft/world/entity/Entity;F)V"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/particle/Particle;render(Lcom/mojang/blaze3d/vertex/BufferBuilder;Lnet/minecraft/world/entity/Entity;FFFFFF)V"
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
            overflowparticles$blend(bufferBuilder, ParticleBlend.NORMAL);
            return true;
        }
        if (!config.getEnabled()) {
            return false;
        }
        // Mixin_ApplyCustomParticleColors recolors this particle's vertices while this is set.
        if ((config.getCustomColor() || config.getBlendMode() == ParticleBlend.INVERT) && config.getParticleType() != VanillaParticles.FOOTSTEP.getId()) {
            OverflowParticlesClient.setRenderingEntity(instance);
            OverflowParticlesClient.setRendering(true);
        }
        overflowparticles$blend(bufferBuilder, config.getBlendMode());
        return true;
    }

    @Unique
    private static boolean overflowparticles$lit;

    @Unique
    private static void overflowparticles$blend(BufferBuilder buffer, int mode) {
        if (ParticleBlend.isActive(mode)) {
            return;
        }
        if (!overflowparticles$lit) {
            Tesselator.getInstance().end();
            buffer.begin(7, DefaultVertexFormat.PARTICLE);
        }
        ParticleBlend.switchTo(mode);
    }

    @Inject(method = "renderLit(Lnet/minecraft/world/entity/Entity;F)V", at = @At("HEAD"))
    private void overflowparticles$startLit(CallbackInfo ci) {
        overflowparticles$lit = true;
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/Entity;F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/Tesselator;end()V", shift = At.Shift.AFTER))
    private void overflowparticles$resetBlend(CallbackInfo ci) {
        ParticleBlend.reset();
    }

    @Inject(method = {"render(Lnet/minecraft/world/entity/Entity;F)V", "renderLit(Lnet/minecraft/world/entity/Entity;F)V"}, at = @At("RETURN"))
    private void overflowparticles$stopRendering(CallbackInfo ci) {
        OverflowParticlesClient.setRendering(false);
        overflowparticles$lit = false;
        ParticleBlend.reset();
    }
    *///?}

    @Unique
    private static boolean overflowparticles$insideShield(Particle instance, double camX, double camY, double camZ, float partialTick) {
        if (ParticlePreview.active || !OverflowParticlesConfig.getModEnabled() || !OverflowParticlesConfig.getParticleShield()) {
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
