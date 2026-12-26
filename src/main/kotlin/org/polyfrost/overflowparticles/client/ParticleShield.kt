package org.polyfrost.overflowparticles.client

import net.minecraft.client.particle.Particle
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig

object ParticleShield {
    @JvmStatic
    fun hides(particle: Particle, camX: Double, camY: Double, camZ: Double, partialTick: Float): Boolean {
        if (ParticlePreview.active || !OverflowParticlesConfig.modEnabled || !OverflowParticlesConfig.particleShield) {
            return false
        }

        val dx = lerp(partialTick, particle.xo, particle.x) - camX
        val dy = lerp(partialTick, particle.yo, particle.y) - camY
        val dz = lerp(partialTick, particle.zo, particle.z) - camZ
        val size = OverflowParticlesConfig.shieldSize.toDouble()
        return dx * dx + dy * dy + dz * dz < size * size
    }

    @JvmStatic
    fun lerp(delta: Float, start: Double, end: Double): Double = start + (end - start) * delta
}
