package org.polyfrost.overflowparticles.client.utils

//? if >=26.4 {
import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexFormat
import com.mojang.renderpearl.api.pipeline.BlendFactor as SrcFactor
import com.mojang.renderpearl.api.pipeline.BlendFactor as DstFactor
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.BlendOp
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.CompareOp
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.resources.Identifier
//?} elif >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.BlendFactor as SrcFactor
import com.mojang.renderpearl.api.pipeline.BlendFactor as DstFactor
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.BlendOp
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.CompareOp
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import net.minecraft.client.renderer.BindGroupLayouts
*///?} elif >=26.2 {
/*import com.mojang.blaze3d.platform.BlendFactor as SrcFactor
import com.mojang.blaze3d.platform.BlendFactor as DstFactor
import com.mojang.blaze3d.platform.BlendOp
import com.mojang.blaze3d.pipeline.BlendFunction
import com.mojang.blaze3d.pipeline.ColorTargetState
import com.mojang.blaze3d.pipeline.RenderPipeline
*///?} elif >=26.1 {
/*import com.mojang.blaze3d.platform.SourceFactor as SrcFactor
import com.mojang.blaze3d.platform.DestFactor as DstFactor
import com.mojang.blaze3d.pipeline.BlendFunction
import com.mojang.blaze3d.pipeline.ColorTargetState
import com.mojang.blaze3d.pipeline.RenderPipeline
*///?} elif >=1.21.11 {
/*import com.mojang.blaze3d.platform.SourceFactor as SrcFactor
import com.mojang.blaze3d.platform.DestFactor as DstFactor
import com.mojang.blaze3d.pipeline.BlendFunction
import com.mojang.blaze3d.pipeline.RenderPipeline
*///?} elif >1.8.9 {
/*import com.mojang.blaze3d.systems.RenderSystem
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.ShaderInstance
import org.lwjgl.opengl.GL
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL14
import org.lwjgl.opengl.GL20
import org.lwjgl.opengl.GL41
*///?} else {
/*import com.mojang.blaze3d.platform.GlStateManager
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiElement
import org.lwjgl.BufferUtils
import org.lwjgl.opengl.GL11
import org.lwjgl.opengl.GL13
import org.lwjgl.opengl.GL14
import org.lwjgl.opengl.GL20
*///?}
//? if >=1.21.11 && <26.4 {
/*import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.resources.Identifier
*///?}
//? if >=1.21.11 {
import net.minecraft.client.particle.SingleQuadParticle
import java.util.concurrent.ConcurrentHashMap
//?}

object ParticleBlend {
    const val NORMAL = 0
    const val ADDITIVE = 1
    const val MULTIPLY = 2
    const val SCREEN = 3
    const val INVERT = 4
    const val SUBTRACT = 5
    const val DARKEN = 6
    const val LIGHTEN = 7

    private val NAMES = arrayOf("normal", "additive", "multiply", "screen", "invert", "subtract", "darken", "lighten")

    private const val NO_NEUTRAL = -1

    // the color that leaves the background unchanged: 0 for black, 1 for white
    private fun neutral(mode: Int): Int = when (mode) {
        MULTIPLY, DARKEN -> 1
        SCREEN, INVERT, LIGHTEN -> 0
        else -> NO_NEUTRAL
    }

    //? if >=1.21.11 {
    private fun RenderPipeline.Builder.fadeByOpacity(mode: Int) = apply {
        val neutral = neutral(mode)
        if (neutral != NO_NEUTRAL) withShaderDefine(BlendShader.NEUTRAL, neutral.toFloat())
    }

    private fun function(mode: Int): BlendFunction = when (mode) {
        ADDITIVE -> BlendFunction(SrcFactor.SRC_ALPHA, DstFactor.ONE, SrcFactor.ONE, DstFactor.ONE_MINUS_SRC_ALPHA)

        MULTIPLY -> BlendFunction(SrcFactor.ZERO, DstFactor.SRC_COLOR, SrcFactor.ZERO, DstFactor.ONE)

        SCREEN -> BlendFunction(SrcFactor.ONE, DstFactor.ONE_MINUS_SRC_COLOR, SrcFactor.ONE, DstFactor.ONE_MINUS_SRC_ALPHA)

        INVERT -> BlendFunction(SrcFactor.ONE_MINUS_DST_COLOR, DstFactor.ONE_MINUS_SRC_COLOR, SrcFactor.ZERO, DstFactor.ONE)

        //? if >=26.2 {
        SUBTRACT -> BlendFunction(SrcFactor.SRC_ALPHA, DstFactor.ONE, BlendOp.REVERSE_SUBTRACT, SrcFactor.ZERO, DstFactor.ONE, BlendOp.ADD)

        DARKEN -> BlendFunction(SrcFactor.ONE, DstFactor.ONE, BlendOp.MIN, SrcFactor.ZERO, DstFactor.ONE, BlendOp.ADD)

        LIGHTEN -> BlendFunction(SrcFactor.ONE, DstFactor.ONE, BlendOp.MAX, SrcFactor.ZERO, DstFactor.ONE, BlendOp.ADD)

        //?} else {
        /*SUBTRACT -> BlendFunction(SrcFactor.SRC_ALPHA, DstFactor.ONE, SrcFactor.ZERO, DstFactor.ONE)
        DARKEN, LIGHTEN -> BlendFunction(SrcFactor.ONE, DstFactor.ONE, SrcFactor.ZERO, DstFactor.ONE)
        *///?}
        else -> BlendFunction.TRANSLUCENT
    }

    //? if >=26.4 {
    private fun builder(name: String, shader: String, format: VertexFormat, mode: Int) =
        RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader(shader)
            .withFragmentShader(shader)
            .withVertexBinding(0, format)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(ColorTargetState(function(mode)))
            .withLocation(Identifier.fromNamespaceAndPath("overflowparticles", "pipeline/${name}_${NAMES[mode]}"))
            .fadeByOpacity(mode)

    private fun particleBuilder(name: String, mode: Int) =
        builder(name, "core/particle", DefaultVertexFormat.PARTICLE, mode)
            .withBindGroupLayout(BindGroupLayouts.FOG)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER2)

    private val worldPipelines by lazy {
        Array(NAMES.size) { particleBuilder("particle", it).withDepthStencilState(DepthStencilState.DEFAULT).build() }
    }

    private val guiPipelines by lazy {
        Array(NAMES.size) { mode ->
            val pipeline = builder("gui_textured", "core/position_tex_color", DefaultVertexFormat.POSITION_TEX_COLOR, mode)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .build()
            GuiPipeline.of { pipeline }
        }
    }

    private fun blendedLayer(base: SingleQuadParticle.Layer, mode: Int): SingleQuadParticle.Layer {
        val pipeline = worldPipelines[mode]
        return SingleQuadParticle.Layer(false, base.textureAtlasLocation()) { pipeline }
    }
    //?} else {
    /*private fun opSuffix(mode: Int): String = when (mode) {
        SUBTRACT -> "_op_reverse_subtract"
        DARKEN -> "_op_min"
        LIGHTEN -> "_op_max"
        else -> ""
    }

    private fun builder(snippet: RenderPipeline.Snippet, name: String, mode: Int) =
        RenderPipeline.builder(snippet)
            .withLocation(Identifier.fromNamespaceAndPath("overflowparticles", "pipeline/${name}_${NAMES[mode]}${opSuffix(mode)}"))
            //? if >=26.1 {
            .withColorTargetState(ColorTargetState(function(mode)))
            //?} else
            //.withBlend(function(mode))
            .fadeByOpacity(mode)

    private fun particleBuilder(name: String, mode: Int) = builder(RenderPipelines.PARTICLE_SNIPPET, name, mode)

    private val worldPipelines by lazy {
        Array(NAMES.size) { particleBuilder("particle", it).build() }
    }

    private val guiPipelines by lazy {
        Array(NAMES.size) { builder(RenderPipelines.GUI_TEXTURED_SNIPPET, "gui_textured", it).build() }
    }

    private fun blendedLayer(base: SingleQuadParticle.Layer, mode: Int) =
        SingleQuadParticle.Layer(false, base.textureAtlasLocation(), worldPipelines[mode])
    *///?}

    //? if >=26.3 {
    private val noDepthWrite = DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false)

    private val inFrontPipelines by lazy {
        Array(NAMES.size) { particleBuilder("particle_in_front", it).withDepthStencilState(noDepthWrite).build() }
    }

    private val behindPipelines by lazy {
        Array(NAMES.size) { mode ->
            particleBuilder("particle_behind", mode)
                .withFragmentShader(Identifier.fromNamespaceAndPath("overflowparticles", "core/particle_behind"))
                .withBindGroupLayout(BindGroupLayouts.DEPTH_BOUNDS_SAMPLER)
                //? if >=26.4
                .withShaderDefine("DEPTH_BOUNDS_ATTACHMENT")
                .withDepthStencilState(noDepthWrite)
                .build()
        }
    }

    fun waitingPipeline(mode: Int, behind: Boolean): RenderPipeline = (if (behind) behindPipelines else inFrontPipelines)[mode]
    //?}

    private val modes = ConcurrentHashMap<SingleQuadParticle.Layer, Int>()

    @JvmStatic
    fun mode(layer: SingleQuadParticle.Layer): Int? = modes[layer]

    private val layers = ConcurrentHashMap<SingleQuadParticle.Layer, Array<SingleQuadParticle.Layer>>()

    @JvmStatic
    fun layer(base: SingleQuadParticle.Layer, mode: Int): SingleQuadParticle.Layer {
        if (mode <= NORMAL || mode >= NAMES.size) return base
        // runs per particle per frame, and the lambda is a new object on every call
        val blended = layers[base] ?: layers.computeIfAbsent(base) { Array(NAMES.size) { m -> if (m == NORMAL) base else blendedLayer(base, m).also { modes[it] = m } } }
        return blended[mode]
    }

    fun guiPipeline(mode: Int) = guiPipelines[mode.coerceIn(NORMAL, LIGHTEN)]
    //?} else {
    /*private var active = NORMAL
    private var blendWasOn = false

    @JvmStatic
    fun isActive(mode: Int) = mode == active

    //? if >1.8.9 {
    // VulkanMod has no OpenGL context, so a raw GL call crashes
    internal val vulkan = FabricLoader.getInstance().isModLoaded("vulkanmod")

    private class Fade(val shader: ShaderInstance) {
        val uniform = GL20.glGetUniformLocation(shader.id, BlendShader.NEUTRAL)
    }

    private var world: Fade? = null
    private var gui: Fade? = null

    private fun fade(neutral: Int) {
        if (vulkan || GL.getCapabilities().glProgramUniform1i == 0L) return
        val value = neutral + 1
        world = fade(world, GameRenderer.getParticleShader(), value)
        gui = fade(gui, GameRenderer.getPositionTexShader(), value)
    }

    private fun fade(known: Fade?, shader: ShaderInstance?, value: Int): Fade? {
        if (shader == null) return null
        val fade = if (known?.shader === shader) known else Fade(shader)
        GL41.glProgramUniform1i(shader.id, fade.uniform, value)
        return fade
    }
    //?} else {
    /^private val black = BufferUtils.createFloatBuffer(4)
    private val white = BufferUtils.createFloatBuffer(4).apply { for (i in 0 until 4) put(i, 1f) }
    private var fogged = false

    private fun fog(neutral: Int) {
        if (fogged) GL11.glPopAttrib()
        fogged = neutral != NO_NEUTRAL
        if (!fogged) return
        GL11.glPushAttrib(GL11.GL_FOG_BIT)
        GL11.glFog(GL11.GL_FOG_COLOR, if (neutral == 1) white else black)
    }

    private fun fade(neutral: Int) {
        fog(neutral)
        GlStateManager.activeTexture(GL13.GL_TEXTURE2)
        if (neutral == NO_NEUTRAL) {
            GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE)
            GlStateManager.disableTexture()
        } else {
            GlStateManager.enableTexture()
            Minecraft.getInstance().textureManager.bind(GuiElement.ICONS_LOCATION)
            GL11.glTexEnv(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_COLOR, black)
            combine(GL11.GL_TEXTURE_ENV_MODE, GL13.GL_COMBINE)
            combine(GL13.GL_COMBINE_RGB, GL13.GL_INTERPOLATE)
            combine(GL13.GL_SOURCE0_RGB, GL13.GL_PREVIOUS)
            combine(GL13.GL_OPERAND0_RGB, GL11.GL_SRC_COLOR)
            combine(GL13.GL_SOURCE1_RGB, GL13.GL_CONSTANT)
            combine(GL13.GL_OPERAND1_RGB, if (neutral == 1) GL11.GL_ONE_MINUS_SRC_COLOR else GL11.GL_SRC_COLOR)
            combine(GL13.GL_SOURCE2_RGB, GL13.GL_PREVIOUS)
            combine(GL13.GL_OPERAND2_RGB, GL11.GL_SRC_ALPHA)
            combine(GL13.GL_COMBINE_ALPHA, GL11.GL_REPLACE)
            combine(GL13.GL_SOURCE0_ALPHA, GL13.GL_PREVIOUS)
            combine(GL13.GL_OPERAND0_ALPHA, GL11.GL_SRC_ALPHA)
        }
        GlStateManager.activeTexture(GL13.GL_TEXTURE0)
    }

    private fun combine(name: Int, value: Int) = GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, name, value)
    ^///?}

    @JvmStatic
    fun switchTo(mode: Int) {
        if (mode == active) return
        if (active == NORMAL) blendWasOn = GL11.glIsEnabled(GL11.GL_BLEND)
        active = mode
        fade(neutral(mode))
        val equation = when (mode) {
            SUBTRACT -> GL14.GL_FUNC_REVERSE_SUBTRACT
            DARKEN -> GL14.GL_MIN
            LIGHTEN -> GL14.GL_MAX
            else -> GL14.GL_FUNC_ADD
        }
        //? if >1.8.9
        if (vulkan) RenderSystem.blendEquation(equation) else
        GL20.glBlendEquationSeparate(equation, GL14.GL_FUNC_ADD)
        if (mode == NORMAL) {
            //? if >1.8.9 {
            RenderSystem.defaultBlendFunc()
            if (!blendWasOn) RenderSystem.disableBlend()
            //?} else {
            /^GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA)
            if (!blendWasOn) GlStateManager.disableBlend()
            ^///?}
            return
        }
        when (mode) {
            ADDITIVE -> blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA)
            MULTIPLY -> blendFunc(GL11.GL_ZERO, GL11.GL_SRC_COLOR, GL11.GL_ZERO, GL11.GL_ONE)
            SCREEN -> blendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_COLOR, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA)
            INVERT -> blendFunc(GL11.GL_ONE_MINUS_DST_COLOR, GL11.GL_ONE_MINUS_SRC_COLOR, GL11.GL_ZERO, GL11.GL_ONE)
            SUBTRACT -> blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE)
            else -> blendFunc(GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE)
        }
    }

    private fun blendFunc(src: Int, dst: Int, srcAlpha: Int, dstAlpha: Int) {
        //? if >1.8.9 {
        RenderSystem.enableBlend()
        RenderSystem.blendFuncSeparate(src, dst, srcAlpha, dstAlpha)
        //?} else {
        /^GlStateManager.enableBlend()
        GlStateManager.blendFuncSeparate(src, dst, srcAlpha, dstAlpha)
        ^///?}
    }

    @JvmStatic
    fun reset() = switchTo(NORMAL)
    *///?}
}
