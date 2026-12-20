package org.polyfrost.overflowparticles.mixin.client;

//? if >=1.21.11 && <26.4 {
/*//? if >=26.3 {
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
//?} else
//import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderPipelines.class)
public interface Mixin_RenderPipelinesAccessor {
    @Accessor("PARTICLE_SNIPPET")
    static RenderPipeline.Snippet overflowparticles$particleSnippet() {
        throw new AssertionError();
    }

    @Accessor("GUI_TEXTURED_SNIPPET")
    static RenderPipeline.Snippet overflowparticles$guiTexturedSnippet() {
        throw new AssertionError();
    }
}
*///?}
