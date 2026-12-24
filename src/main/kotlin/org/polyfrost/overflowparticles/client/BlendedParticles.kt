package org.polyfrost.overflowparticles.client

//? if >=26.3 {
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.buffers.GpuBufferSlice
import com.mojang.renderpearl.api.commands.RenderPass
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import com.mojang.renderpearl.api.textures.FilterMode
import com.mojang.renderpearl.api.textures.GpuSampler
import com.mojang.renderpearl.api.textures.GpuTextureView
import net.minecraft.client.Minecraft
import net.minecraft.client.particle.SingleQuadParticle
//? if >=26.4
import net.minecraft.client.renderer.RenderPassLayouts
import net.minecraft.client.renderer.StagedVertexBuffer
import net.minecraft.client.renderer.feature.FeatureFrameContext
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.state.level.QuadParticleRenderState
import org.polyfrost.overflowparticles.client.utils.ParticleBlend
import java.util.Optional
import java.util.OptionalDouble

object BlendedParticles {
    private class Waiting(val mode: Int, val draw: StagedVertexBuffer.Draw, val texture: GpuTextureView, val sampler: GpuSampler)

    private val buffer by lazy { StagedVertexBuffer({ "OverflowParticles blended" }, RenderType.SMALL_BUFFER_SIZE) }
    private val waiting = LinkedHashMap<SingleQuadParticle.Layer, Waiting>()
    private var transforms: GpuBufferSlice? = null
    private var lightmap: GpuTextureView? = null

    @JvmStatic
    fun add(context: FeatureFrameContext, particles: QuadParticleRenderState, layer: SingleQuadParticle.Layer, mode: Int) {
        if (waiting.isEmpty()) {
            transforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy())
            lightmap = context.lightmap()
        }
        val entry = waiting.getOrPut(layer) {
            val texture = context.textureManager().getTexture(layer.textureAtlasLocation())
            val draw = buffer.appendDraw(DefaultVertexFormat.PARTICLE, PrimitiveTopology.QUADS)
            //? if >=26.4 {
            Waiting(mode, draw, texture.textureView(), texture.sampler())
            //?} else
            //Waiting(mode, draw, texture.textureView, texture.sampler)
        }
        particles.buildLayer(layer, buffer.getVertexBuilder(entry.draw))
    }

    @JvmStatic
    fun upload() {
        if (waiting.isNotEmpty()) buffer.upload()
    }

    @JvmStatic
    fun drawBehind(pass: RenderPass) = draw(pass, true)

    @JvmStatic
    fun drawInFront() {
        if (waiting.isEmpty()) return
        try {
            val target = Minecraft.getInstance().gameRenderer.mainRenderTarget()
            val color = target.colorTextureView ?: return
            val depth = target.depthTextureView ?: return
            //~ if <26.4 'RenderPassLayouts.COLOR_DEPTH, color' -> 'color'
            RenderSystem.getDevice().createCommandEncoder().createRenderPass({ "OverflowParticles blended" }, RenderPassLayouts.COLOR_DEPTH, color, Optional.empty(), depth, OptionalDouble.empty()).use {
                draw(it, false)
            }
        } finally {
            waiting.clear()
            buffer.endFrame()
        }
    }

    private fun draw(pass: RenderPass, behind: Boolean) {
        if (waiting.isEmpty()) return
        val transforms = transforms ?: return
        val lightmap = lightmap ?: return
        RenderSystem.bindDefaultUniforms(pass)
        pass.setUniform("DynamicTransforms", transforms)
        pass.setUniform("Sampler2", lightmap, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR))
        for (entry in waiting.values) {
            val info = buffer.getExecuteInfo(entry.draw) ?: continue
            val pipeline = ParticleBlend.waitingPipeline(entry.mode, behind)
            //? if >=26.4 {
            pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, pass.activeSubpass()))
            //?} else
            //pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline))
            pass.setVertexBuffer(0, info.vertexBuffer().slice())
            pass.setIndexBuffer(info.indexBuffer(), info.indexType())
            pass.setUniform("Sampler0", entry.texture, entry.sampler)
            pass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0)
        }
    }
}
//?}
