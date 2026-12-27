package org.polyfrost.overflowparticles.test

//? if >1.8.9 {
import net.minecraft.client.particle.CampfireSmokeParticle
import net.minecraft.client.particle.Particle
import net.minecraft.util.RandomSource
import net.minecraft.world.phys.AABB
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.polyfrost.gradle.test.TestBootstrap
import sun.misc.Unsafe

class ParticleFadeTest {

    // the constructor needs a level
    private fun smoke(): CampfireSmokeParticle {
        val unsafe = Unsafe::class.java.getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null) as Unsafe
        val particle = unsafe.allocateInstance(CampfireSmokeParticle::class.java) as CampfireSmokeParticle
        Particle::class.java.getDeclaredField("random").apply { isAccessible = true }.set(particle, RandomSource.create(0))
        particle.boundingBox = AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)
        particle.setLifetime(10)
        particle.alpha = 0.9f
        return particle
    }

    @Test
    fun drawingAgainDoesNotFadeFurther() {
        TestBootstrap.run()
        val particle = smoke()
        repeat(3) { particle.alpha = particle.`overflowparticles$fade`(particle.alpha, 0.5f) }
        assertEquals(0.45f, particle.alpha, 1e-6f)
    }

    @Test
    fun tickingContinuesFromTheAlphaTheGameSet() {
        TestBootstrap.run()
        val particle = smoke()
        particle.alpha = particle.`overflowparticles$fade`(particle.alpha, 0.5f)
        particle.tick()
        assertEquals(0.885f, particle.alpha, 1e-6f)
    }
}
//?}
