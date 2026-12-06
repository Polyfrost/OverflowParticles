package org.polyfrost.overflowparticles.mixin.client;

//? if >1.8.9 {
//? if >=1.21.4 {
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import net.minecraft.client.renderer.LevelTargetBundle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
//?}
import net.minecraft.client.renderer.LevelRenderer;
import org.polyfrost.overflowparticles.client.glow.ParticleGlow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.3 {
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
//?} elif >=1.21.8 {
/*import com.mojang.blaze3d.buffers.GpuBufferSlice;
*///?} elif >=1.21.4 {
/*import net.minecraft.client.renderer.FogParameters;
*///?}
//? if >=1.21.4 && <1.21.10 {
/*import net.minecraft.client.Camera;
*///?}
//? if >=1.21.4 && <26.3 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.PostChain;
*///?}
//? if =1.21.5 {
/*import com.mojang.blaze3d.systems.RenderPass;
import java.util.function.Consumer;
*///?}
//? if >=26.1
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
//? if >=26.2 {
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
//?}
//? if >=26.1 && <=26.2 {
/*import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.util.profiling.ProfilerFiller;
*///?}
//? if =26.1 {
/*import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.culling.Frustum;
import org.joml.Matrix4fc;
*///?}
//?} else {
/*import net.minecraft.client.render.GameRenderer;
import org.polyfrost.overflowparticles.client.glow.ParticleGlow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}
import org.spongepowered.asm.mixin.Mixin;

//? if >1.8.9 {
@Mixin(LevelRenderer.class)
//?} else
//@Mixin(GameRenderer.class)
public class Mixin_AddParticleGlowPass {
    //? if >1.8.9 {
    //? if >=1.21.4
    @Shadow @Final private LevelTargetBundle targets;

    //? if >=26.1 {
    @Inject(method = "addMainPass", at = @At("TAIL"))
    private void overflowparticles$addGlowPass(
            FrameGraphBuilder frame,
            //? if >=26.3 {
            FeatureRenderDispatcher.PreparedFrame featureFrame,
            GpuBufferSlice terrainFog,
            ChunkSectionsToRender chunkSectionsToRender,
            boolean consistentDepthRequired,
            //?} elif =26.2 {
            /*FeatureRenderDispatcher.PreparedFrame featureFrame,
            GpuBufferSlice terrainFog,
            LevelRenderState levelRenderState,
            ProfilerFiller profiler,
            ChunkSectionsToRender chunkSectionsToRender,
            *///?} else {
            /*Frustum frustum,
            Matrix4fc modelViewMatrix,
            GpuBufferSlice terrainFog,
            boolean renderOutline,
            LevelRenderState levelRenderState,
            DeltaTracker deltaTracker,
            ProfilerFiller profiler,
            ChunkSectionsToRender chunkSectionsToRender,
            *///?}
            CallbackInfo ci
    ) {
        ParticleGlow.addToFrame(frame, targets, false);
    }
    //?} elif >=1.21.10 {
    /*@Inject(method = "addParticlesPass", at = @At("TAIL"))
    private void overflowparticles$addGlowPass(FrameGraphBuilder frame, GpuBufferSlice fog, CallbackInfo ci) {
        ParticleGlow.addToFrame(frame, targets, false);
    }
    *///?} elif >=1.21.8 {
    /*@Inject(method = "addParticlesPass", at = @At("TAIL"))
    private void overflowparticles$addGlowPass(FrameGraphBuilder frame, Camera camera, float partialTick, GpuBufferSlice fog, CallbackInfo ci) {
        ParticleGlow.addToFrame(frame, targets, false);
    }
    *///?} elif >=1.21.4 {
    /*@Inject(method = "addParticlesPass", at = @At("TAIL"))
    private void overflowparticles$addGlowPass(FrameGraphBuilder frame, Camera camera, float partialTick, FogParameters fog, CallbackInfo ci) {
        ParticleGlow.addToFrame(frame, targets, false);
    }
    *///?} else {
    /*@Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleEngine;render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;F)V", shift = At.Shift.AFTER))
    private void overflowparticles$renderGlow(CallbackInfo ci) {
        ParticleGlow.render(false);
    }

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/PostChain;process(F)V", ordinal = 1, shift = At.Shift.AFTER))
    private void overflowparticles$renderGlowAfterTransparency(CallbackInfo ci) {
        ParticleGlow.render(true);
    }
    *///?}

    //? if >=1.21.4 && <26.3 {
    /*@WrapOperation(
            //? if >=26.2 {
            /^method = "render",
            ^///?} else
            method = "renderLevel",
            //? if =1.21.5 {
            /^at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/PostChain;addToFrame(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;IILnet/minecraft/client/renderer/PostChain$TargetBundle;Ljava/util/function/Consumer;)V", ordinal = 1)
            ^///?} else
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/PostChain;addToFrame(Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;IILnet/minecraft/client/renderer/PostChain$TargetBundle;)V", ordinal = 1)
    )
    //? if =1.21.5 {
    /^private void overflowparticles$addGlowPassAfterTransparency(PostChain chain, FrameGraphBuilder frame, int width, int height, PostChain.TargetBundle bundle, Consumer<RenderPass> setup, Operation<Void> original) {
        original.call(chain, frame, width, height, bundle, setup);
    ^///?} else {
    private void overflowparticles$addGlowPassAfterTransparency(PostChain chain, FrameGraphBuilder frame, int width, int height, PostChain.TargetBundle bundle, Operation<Void> original) {
        original.call(chain, frame, width, height, bundle);
    //?}
        ParticleGlow.addToFrame(frame, targets, true);
    }
    *///?}
    //?} else {
    /*@Inject(method = "render(IFJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/ParticleManager;render(Lnet/minecraft/entity/Entity;F)V", shift = At.Shift.AFTER))
    private void overflowparticles$renderGlow(CallbackInfo ci) {
        ParticleGlow.render();
    }
    *///?}
}
