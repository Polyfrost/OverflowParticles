package org.polyfrost.overflowparticles.client

//? if >=1.21.11 {
import net.minecraft.client.particle.SingleQuadParticle
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.QuadParticleRenderState
//?} else
//import net.minecraft.client.renderer.state.QuadParticleRenderState
import org.polyfrost.overflowparticles.client.config.ParticleConfig
import org.polyfrost.overflowparticles.client.utils.FULL_BRIGHT
import org.polyfrost.overflowparticles.client.utils.ParticleBlend
import org.polyfrost.overflowparticles.client.utils.invertTint

class BlendingRenderState(private val target: QuadParticleRenderState) : QuadParticleRenderState() {
    lateinit var config: ParticleConfig

    override fun add(
        layer: SingleQuadParticle.Layer, x: Float, y: Float, z: Float, xRot: Float, yRot: Float, zRot: Float, wRot: Float,
        scale: Float, u0: Float, u1: Float, v0: Float, v1: Float, color: Int, light: Int
    ) {
        val mode = config.blendMode
        val invert = mode == ParticleBlend.INVERT
        target.add(
            ParticleBlend.layer(layer, mode), x, y, z, xRot, yRot, zRot, wRot, scale, u0, u1, v0, v1,
            if (invert) color and (0xFF shl 24) or invertTint(config) else color, if (invert) FULL_BRIGHT else light
        )
    }
}
//?}
