package org.polyfrost.overflowparticles.utils

import net.minecraft.client.particle.Particle
import net.minecraft.core.particles.ParticleType
import org.polyfrost.overflowparticles.client.config.ParticleConfig

/**
 * Injected into [Particle] by the class tweaker and implemented by `Mixin_ParticleIdentifier`.
 */
// mixin-implemented members need the overflowparticles$ prefix
@Suppress("FunctionName")
interface ParticleIdentifier {
    fun `overflowparticles$getId`(): ParticleType<*>? = throw UnsupportedOperationException("Implemented by Mixin_ParticleIdentifier")

    fun `overflowparticles$setId`(id: ParticleType<*>): Unit = throw UnsupportedOperationException("Implemented by Mixin_ParticleIdentifier")

    fun `overflowparticles$getConfig`(): ParticleConfig? = throw UnsupportedOperationException("Implemented by Mixin_ParticleIdentifier")

    /**
     * Returns the particle's [alpha] times [opacity]. When [alpha] is still the result of the last call, it starts from
     * the alpha the game had set before that, so that drawing more frames doesn't fade the particle faster.
     */
    fun `overflowparticles$fade`(alpha: Float, opacity: Float): Float = throw UnsupportedOperationException("Implemented by Mixin_ParticleIdentifier")
}
