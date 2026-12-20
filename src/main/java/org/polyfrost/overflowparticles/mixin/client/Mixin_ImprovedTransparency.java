package org.polyfrost.overflowparticles.mixin.client;

//? if >=26.3 {
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.renderer.LevelRenderer;
import org.polyfrost.overflowparticles.client.BlendedParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if =26.3 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.LevelTargetBundle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
*///?}

@Mixin(LevelRenderer.class)
public class Mixin_ImprovedTransparency {
    @Inject(method = "executeOit", at = @At("HEAD"))
    private void overflowparticles$upload(CallbackInfo ci) {
        BlendedParticles.upload();
    }

    //? if >=26.4 {
    @Inject(
            method = "executeOit",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/pipeline/RenderPipelines;OIT_COMPOSITE:Lcom/mojang/blaze3d/pipeline/RenderPipeline;")
    )
    private void overflowparticles$drawBehind(CallbackInfo ci, @Local RenderPass pass) {
        BlendedParticles.drawBehind(pass);
    }
    //?} else {
    /*@Shadow @Final private LevelTargetBundle targets;

    @Inject(
            method = "executeOit",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;bindDefaultUniforms(Lcom/mojang/renderpearl/api/commands/RenderPass;)V", shift = At.Shift.AFTER)
    )
    private void overflowparticles$drawBehind(CallbackInfo ci, @Local RenderPass pass) {
        pass.setUniform("DepthBoundsSampler", this.targets.depthBounds.get().getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
        BlendedParticles.drawBehind(pass);
    }
    *///?}

    @Inject(method = "executeOutline", at = @At("HEAD"))
    private void overflowparticles$drawInFront(CallbackInfo ci) {
        BlendedParticles.drawInFront();
    }
}
//?}
