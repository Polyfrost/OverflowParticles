@file:OptIn(ExperimentalOneConfigUiApi::class)

package org.polyfrost.overflowparticles.client

//? if >1.8.9 {
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.mojang.serialization.JsonOps
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import org.polyfrost.overflowparticles.client.particles.ParticleRegistry
//?}
import net.minecraft.client.Minecraft
import net.minecraft.client.particle.Particle
import net.minecraft.core.particles.ParticleType
//? if >=1.21.11 {
import net.minecraft.client.Camera
import net.minecraft.client.particle.SingleQuadParticle
import net.minecraft.world.phys.Vec3
import org.joml.Matrix3x2f
import org.joml.Quaternionf
import org.joml.Vector3f
import org.polyfrost.overflowparticles.client.utils.invertTint
//?}
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.renderer.state.level.QuadParticleRenderState
//?} elif >1.8.9 {
/*import net.minecraft.client.gui.GuiGraphics as GuiGraphicsExtractor
*///?}
//? if 1.21.11
//import net.minecraft.client.renderer.state.QuadParticleRenderState
//? if >=26.4 {
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState
import kotlin.math.atan
//?} elif >1.8.9 {
/*import net.minecraft.client.gui.screens.inventory.InventoryScreen
*///?}
//? if >1.8.9 && <1.21.11 {
/*import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.Camera
import net.minecraft.world.phys.Vec3
import org.polyfrost.overflowparticles.mixin.client.Mixin_AccessParticleEngine
import java.util.ArrayDeque
*///?}
//? if 1.8.9 {
/*import net.minecraft.client.gui.GuiElement
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen
import net.minecraft.client.particle.ParticleEngine
import net.minecraft.client.render.Camera
import net.minecraft.client.render.platform.GlStateManager
*///?}
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.platform.ConfigPreview
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig
import org.polyfrost.overflowparticles.client.config.ParticleConfig
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager
import org.polyfrost.overflowparticles.client.particles.VanillaParticles
import org.polyfrost.overflowparticles.client.utils.ParticleBlend
import org.polyfrost.overflowparticles.client.utils.isMultiplied
import org.polyfrost.overflowparticles.mixin.client.Mixin_AccessParticleData
import kotlin.random.Random

object ParticlePreview : ConfigPreview {
    private const val TICK = 50_000_000L
    private const val RESTART_AFTER = 1_000_000_000L
    private const val NO_WORLD = "Join a world to preview"

    @JvmField
    var active = false

    private val gradient = GradientFade()
    private val particles = ArrayList<Particle>()
    private var shown: ParticleConfig? = null
    private var ticks = 0
    private var lastFrame = System.nanoTime()
    private var pending = 0L

    private val singles = setOf(
        VanillaParticles.EXPLOSION_LARGE.id,
        //? if >1.8.9 {
        VanillaParticles.EXPLOSION_NORMAL.id, VanillaParticles.SWEEP_ATTACK.id, VanillaParticles.VIBRATION.id,
        VanillaParticles.SHRIEK.id, VanillaParticles.SONIC_BOOM.id,
        //?}
        //? if >=1.21.5 {
        VanillaParticles.GUST.id, VanillaParticles.GUST_EMITTER_SMALL.id, VanillaParticles.GUST_EMITTER_LARGE.id,
        VanillaParticles.BLOCK_MARKER.id,
        //?}
        //? if 1.8.9
        //VanillaParticles.BARRIER.id,
    )

    private val underwater = setOf(
        VanillaParticles.WATER_BUBBLE.id, VanillaParticles.SUSPENDED.id,
        //? if >1.8.9
        VanillaParticles.BUBBLE_COLUMN_UP.id, VanillaParticles.CURRENT_DOWN.id,
    )

    fun show(config: ParticleConfig) {
        if (config === shown) return
        shown = config
        clear()
    }

    fun clear() {
        particles.clear()
        ticks = 0
        //? if 1.8.9
        //engine = null
    }

    @JvmStatic
    fun capture(particle: Particle): Boolean = active && particles.add(particle)

    private fun shown(): ParticleConfig = shown ?: PerParticleConfigManager.getConfigByType(VanillaParticles.CRITICAL).also { shown = it }

    private fun pixelsPerBlock(height: Int) = (height * 0.36f).toInt()

    private fun feet(height: Int) = height / 2f + 0.9f * pixelsPerBlock(height)

    private inline fun drawGradient(config: ParticleConfig, width: Int, column: (Int, Int) -> Unit) {
        val alpha = gradient.alpha(OverflowParticlesConfig.modEnabled && config.blendMode != ParticleBlend.NORMAL, System.nanoTime())
        if (alpha == 0) return
        for (x in 0 until width) column(x, alpha shl 24 or x * 255 / (width - 1).coerceAtLeast(1) * 0x010101)
    }

    private fun advance(config: ParticleConfig): Float {
        val now = System.nanoTime()
        val elapsed = now - lastFrame
        lastFrame = now
        if (elapsed > RESTART_AFTER) clear() else pending += elapsed
        while (pending >= TICK) {
            pending -= TICK
            emit(config)
            particles.toList().forEach { it.tick() }
            particles.removeAll { !isAlive(it, config) }
        }
        return pending / TICK.toFloat()
    }

    private fun isAlive(particle: Particle, config: ParticleConfig): Boolean {
        //? if >1.8.9 {
        if (particle.isAlive) return true
        val lifetime = particle.lifetime
        //?} else {
        /*if (!particle.removed) return true
        val lifetime = (particle as Mixin_AccessParticleData).lifetime
        *///?}
        return config.particleType in underwater && (particle as Mixin_AccessParticleData).age < lifetime
    }

    private fun emit(config: ParticleConfig) {
        if (OverflowParticlesConfig.modEnabled && !config.enabled) return
        val tick = ticks++
        val type = config.particleType
        //? if >1.8.9 {
        if (tick == 0) options = Minecraft.getInstance().player?.let { options(type, it.x.toInt() + 2, it.y.toInt() + 1, it.z.toInt()) }
        if (options == null) return
        if (type == VanillaParticles.TOTEM.id) {
            if (tick % 100 < 30) burst(config)
            return
        }
        //?}
        when (type) {
            VanillaParticles.CRITICAL.id, VanillaParticles.CRITICAL_MAGIC.id -> if (tick % 30 < 3) burst(config)
            in singles -> if (tick % 30 == 0) spawn(type, 0.0, 0.9, 0.6, if (type in explosions) 1.0 else 0.0, 0.0, 0.0)
            else -> if (tick % 2 == 0) single(type)
        }
    }

    private val explosions = setOf(VanillaParticles.EXPLOSION_NORMAL.id, VanillaParticles.EXPLOSION_LARGE.id)

    private fun random() = Random.nextDouble(-1.0, 1.0)

    private fun single(type: ParticleType<*>) {
        val x = random() * 0.3
        val y = Random.nextDouble(1.8)
        val z = random() * 0.3
        when (type) {
            VanillaParticles.PORTAL.id, VanillaParticles.ENCHANTMENT_RUNE.id,
            //? if >1.8.9
            VanillaParticles.NAUTILUS.id,
            -> spawn(type, x, y, z, random(), -Random.nextDouble(), random())
            VanillaParticles.NOTE.id -> spawn(type, x, y, z, Random.nextDouble(), 0.0, 0.0)
            //? if 1.8.9 {
            /*VanillaParticles.REDSTONE.id -> spawn(type, x, y, z, 0.0, 0.0, 0.0)
            VanillaParticles.MOB_POTION.id, VanillaParticles.BEACON_EFFECT.id -> spawn(type, x, y, z, 0.2, 0.9, 1.0)
            *///?}
            else -> spawn(type, x, y, z, random() * 0.02, random() * 0.02, random() * 0.02)
        }
    }

    private fun burst(config: ParticleConfig) {
        repeat(if (OverflowParticlesConfig.modEnabled) (16 * config.multiplier).toInt() else 16) {
            val x = random()
            val y = random()
            val z = random()
            if (x * x + y * y + z * z > 1) return@repeat
            isMultiplied = true
            spawn(config.particleType, x * 0.15, 0.9 + y * 0.45, z * 0.15, x, y + 0.2, z)
        }
    }

    //? if >1.8.9 {
    private var options: ParticleOptions? = null

    internal fun options(type: ParticleType<*>, targetX: Int, targetY: Int, targetZ: Int): ParticleOptions? {
        val json = JsonObject()
        json.addProperty("type", ParticleRegistry.location(type).toString())
        if (type == ParticleTypes.DUST) {
            json.add("color", JsonArray().apply { add(1f); add(0f); add(0f) })
        } else {
            json.addProperty("color", 0xFF33EBFF.toInt())
        }
        json.addProperty("scale", 1f)
        json.addProperty("power", 1f)
        json.addProperty("roll", 0f)
        json.addProperty("radius", 0.5f)
        json.addProperty("delay", 0)
        json.addProperty("block_state", if (type == ParticleTypes.BLOCK_MARKER) "minecraft:barrier" else "minecraft:stone")
        json.addProperty("item", "minecraft:apple")
        json.addProperty("arrival_in_ticks", 20)
        json.add("destination", JsonObject().apply {
            addProperty("type", "minecraft:block")
            add("pos", JsonArray().apply { add(targetX); add(targetY); add(targetZ) })
        })
        return ParticleTypes.CODEC.parse(JsonOps.INSTANCE, json).result().orElse(null)
    }

    private fun spawn(type: ParticleType<*>, x: Double, y: Double, z: Double, vx: Double, vy: Double, vz: Double) {
        val player = Minecraft.getInstance().player ?: return
        val options = options ?: return
        Minecraft.getInstance().level?.addParticle(
            options,
            true,
            //? if >=1.21.4
            true,
            player.x + x, player.y + y, player.z + z, vx, vy, vz
        )
    }

    override fun render(ctx: GuiGraphicsExtractor, width: Int, height: Int, mouseX: Int, mouseY: Int, tickDelta: Float) {
        val config = shown()
        drawGradient(config, width) { x, color -> ctx.fill(x, 0, x + 1, height, color) }
        val minecraft = Minecraft.getInstance()
        if (minecraft.player == null) {
            //~ if <26.1 'centeredText' -> 'drawCenteredString'
            ctx.centeredText(minecraft.font, NO_WORLD, width / 2, height / 2 - 4, -1)
            return
        }
        active = true
        try {
            val partial = advance(config)
            //? if >=1.21.11 {
            val quads = collect(partial)
            for (quad in quads) if (quad.z < 0) draw(ctx, quad, width, height)
            drawPlayer(ctx, width, height, mouseX, mouseY)
            for (quad in quads) if (quad.z >= 0) draw(ctx, quad, width, height)
            //?} else {
            /*ctx.flush()
            drawPlayer(ctx, width, height, mouseX, mouseY)
            drawParticles(partial, width, height)
            *///?}
        } finally {
            active = false
        }
        //~ if <26.1 'centeredText' -> 'drawCenteredString'
        ctx.centeredText(minecraft.font, config.name, width / 2, height - 12, -1)
    }

    private fun drawPlayer(graphics: GuiGraphicsExtractor, width: Int, height: Int, mouseX: Int, mouseY: Int) {
        val player = Minecraft.getInstance().player ?: return
        val scale = pixelsPerBlock(height)
        //? if >=26.4 {
        val turn = atan((width / 2f - mouseX) / 40f) * 20f
        val tilt = atan((mouseY - height / 2f) / 40f) * 20f
        val state = Minecraft.getInstance().entityRenderDispatcher.getRenderer(player).createRenderState(player, 1f)
        state.shadowPieces.clear()
        state.outlineColor = 0
        if (state is LivingEntityRenderState) {
            state.bodyRot = 180f + turn
            state.yRot = turn
            state.xRot = tilt
            state.boundingBoxWidth /= state.scale
            state.boundingBoxHeight /= state.scale
            state.scale = 1f
        }
        val camera = Quaternionf().rotateX(Math.toRadians(-tilt.toDouble()).toFloat())
        val rotation = Quaternionf().rotateZ(Math.PI.toFloat()).mul(camera)
        graphics.entity(state, scale.toFloat(), Vector3f(0f, state.boundingBoxHeight / 2, 0f), rotation, camera, 0, 0, width, height)
        //?} elif >=26.1 {
        /*InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, 0, 0, width, height, scale, 0f, mouseX.toFloat(), mouseY.toFloat(), player)
        *///?} else
        //InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, 0, 0, width, height, scale, 0f, mouseX.toFloat(), mouseY.toFloat(), player)
    }
    //?}

    //? if >1.8.9 {
    private class PreviewCamera : Camera() {
        fun moveTo(x: Double, y: Double, z: Double) {
            setPosition(Vec3(x, y, z))
            setRotation(180f, 0f)
        }
    }

    private val previewCamera by lazy { PreviewCamera() }
    //?}

    //? if >=1.21.11 {
    internal class Quad(
        val layer: SingleQuadParticle.Layer, val mode: Int, val x: Float, val y: Float, val z: Float, val right: Vector3f, val up: Vector3f,
        val u0: Float, val u1: Float, val v0: Float, val v1: Float, val color: Int
    ) {
        fun placement(originX: Float, originY: Float, scale: Float) = Matrix3x2f(
            2 * right.x * scale, -2 * right.y * scale, -2 * up.x * scale, 2 * up.y * scale,
            originX + (x - right.x + up.x) * scale, originY - (y - right.y + up.y) * scale
        )
    }

    internal class Collector : QuadParticleRenderState() {
        val quads = ArrayList<Quad>()
        var config: ParticleConfig? = null

        override fun add(
            layer: SingleQuadParticle.Layer, x: Float, y: Float, z: Float, xRot: Float, yRot: Float, zRot: Float, wRot: Float,
            scale: Float, u0: Float, u1: Float, v0: Float, v1: Float, color: Int, light: Int
        ) {
            val rotation = Quaternionf(xRot, yRot, zRot, wRot)
            val right = rotation.transform(Vector3f(scale, 0f, 0f))
            val up = rotation.transform(Vector3f(0f, scale, 0f))
            val config = config
            val tint = if (config?.blendMode == ParticleBlend.INVERT) color and (0xFF shl 24) or invertTint(config) else color
            quads += Quad(layer, config?.blendMode ?: ParticleBlend.NORMAL, x, y, z, right, up, u0, u1, v0, v1, tint)
        }
    }

    private fun collect(partial: Float): List<Quad> {
        val player = Minecraft.getInstance().player ?: return emptyList()
        previewCamera.moveTo(player.x, player.y, player.z)
        val collector = Collector()
        for (particle in particles) {
            if (particle !is SingleQuadParticle) continue
            collector.config = PerParticleConfigManager.getConfig(particle)
            particle.extract(collector, previewCamera, partial)
        }
        return collector.quads
    }

    private const val TEXTURE_STEPS = 65536

    private fun draw(graphics: GuiGraphicsExtractor, quad: Quad, width: Int, height: Int) {
        val pose = graphics.pose()
        pose.pushMatrix()
        pose.mul(quad.placement(width / 2f, feet(height), pixelsPerBlock(height).toFloat()))
        graphics.blit(
            ParticleBlend.guiPipeline(quad.mode), quad.layer.textureAtlasLocation(), 0, 0, quad.u0 * TEXTURE_STEPS, quad.v0 * TEXTURE_STEPS, 1, 1,
            ((quad.u1 - quad.u0) * TEXTURE_STEPS).toInt(), ((quad.v1 - quad.v0) * TEXTURE_STEPS).toInt(), TEXTURE_STEPS, TEXTURE_STEPS, quad.color
        )
        pose.popMatrix()
    }
    //?} elif >1.8.9 {
    /*private fun drawParticles(partial: Float, width: Int, height: Int) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player ?: return
        previewCamera.moveTo(player.x, player.y, player.z)
        val engineParticles = (minecraft.particleEngine as Mixin_AccessParticleEngine).`overflowparticles$getParticles`()
        val world = engineParticles.toList()
        val scale = pixelsPerBlock(height).toFloat()
        val view = RenderSystem.getModelViewStack()
        view.pushMatrix()
        view.translate(width / 2f, feet(height), 50f)
        view.scale(scale, -scale, scale)
        RenderSystem.applyModelViewMatrix()
        RenderSystem.disableCull()
        engineParticles.clear()
        try {
            for (particle in particles) engineParticles.getOrPut(particle.renderType) { ArrayDeque() }.add(particle)
            minecraft.particleEngine.render(minecraft.gameRenderer.lightTexture(), previewCamera, partial)
        } finally {
            engineParticles.clear()
            engineParticles.putAll(world)
            RenderSystem.enableCull()
            view.popMatrix()
            RenderSystem.applyModelViewMatrix()
        }
    }
    *///?} else {
    /*private var engine: ParticleEngine? = null

    private fun spawn(type: ParticleType<*>, x: Double, y: Double, z: Double, vx: Double, vy: Double, vz: Double) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player ?: return
        minecraft.world.addParticle(type, true, player.x + x, player.y + y, player.z + z, vx, vy, vz, 1)
    }

    override fun render(width: Int, height: Int, mouseX: Int, mouseY: Int, tickDelta: Float) {
        val config = shown()
        drawGradient(config, width) { x, color -> GuiElement.fill(x, 0, x + 1, height, color) }
        GlStateManager.color4f(1f, 1f, 1f, 1f)
        val player = Minecraft.getInstance().player
        if (player == null) {
            drawText(NO_WORLD, width, height / 2 - 4)
            return
        }
        active = true
        try {
            val partial = advance(config)
            GlStateManager.enableDepthTest()
            SurvivalInventoryScreen.renderEntity(width / 2, feet(height).toInt(), pixelsPerBlock(height), width / 2f - mouseX, height / 2f - mouseY, player)
            drawParticles(partial, width, height)
        } finally {
            active = false
        }
        drawText(config.name, width, height - 12)
    }

    private fun drawText(text: String, width: Int, y: Int) {
        val font = Minecraft.getInstance().textRenderer
        font.drawWithShadow(text, (width - font.getWidth(text)) / 2f, y.toFloat(), -1)
    }

    private fun drawParticles(partial: Float, width: Int, height: Int) {
        val minecraft = Minecraft.getInstance()
        val player = minecraft.player
        val engine = engine ?: ParticleEngine(null, minecraft.textureManager).also { engine = it }
        engine.setWorld(minecraft.world)
        active = false
        particles.forEach(engine::add)
        active = true

        val scale = pixelsPerBlock(height).toFloat()
        val yaw = player.yaw
        val pitch = player.pitch
        GlStateManager.pushMatrix()
        GlStateManager.translatef(width / 2f, feet(height), 50f)
        GlStateManager.scalef(scale, -scale, scale)
        GlStateManager.disableCull()
        try {
            player.yaw = 180f
            player.pitch = 0f
            Camera.setup(player, false)
            engine.render(player, partial)
            engine.renderLit(player, partial)
        } finally {
            player.yaw = yaw
            player.pitch = pitch
            GlStateManager.disableLighting()
            GlStateManager.enableCull()
            GlStateManager.popMatrix()
            GlStateManager.color4f(1f, 1f, 1f, 1f)
        }
    }
    *///?}
}
