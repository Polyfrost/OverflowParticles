package org.polyfrost.overflowparticles.client

import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager
//? if >=1.21.10 {
import net.minecraft.client.particle.SingleQuadParticle
//?} else
//import net.minecraft.client.particle.Particle

object ParticleFade {
    @JvmStatic
    //? if >=1.21.10 {
    fun apply(particle: SingleQuadParticle) {
    //?} else
    //fun apply(particle: Particle) {
        val config = PerParticleConfigManager.getConfig(particle) ?: return
        if (config.isFireworkTriggered) return

        val blocks = PerParticleConfigManager.blockSetting
        val enabled = if (config.isBlocks) blocks.fade else config.fade
        if (!enabled) return

        var fadeStart = if (config.isBlocks) blocks.fadeStart else config.fadeStart
        if (fadeStart !in 0f..1f) fadeStart = 0f

        val lifetime = particle.lifetime
        val age = particle.age
        if (lifetime <= 0 || age < 0) return

        val progress = age.toFloat() / lifetime
        if (progress <= fadeStart) return

        val opacity = 1f - ((progress - fadeStart) / (1f - fadeStart).coerceAtLeast(1e-6f)).coerceIn(0f, 1f)
        val alpha = particle.`overflowparticles$fade`(particle.alpha, opacity)
        if (alpha >= 0f) particle.alpha = alpha
    }
}
