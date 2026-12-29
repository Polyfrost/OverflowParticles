package org.polyfrost.overflowparticles.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.polyfrost.gradle.test.TestBootstrap
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager
import org.polyfrost.overflowparticles.client.particles.ParticleInfo
import org.polyfrost.overflowparticles.client.particles.VanillaParticles

class CloudParticleTest {

    @Test
    fun cloudHasItsOwnSettings() {
        PerParticleConfigManager.fillConfigs()
        assertEquals("Cloud", PerParticleConfigManager.getConfigByType(VanillaParticles.CLOUD).name)
    }

    @Test
    fun footstepHasNoSettings() {
        PerParticleConfigManager.fillConfigs()
        val footstep = VanillaParticles::class.java.getField("FOOTSTEP").get(null) as ParticleInfo
        assertNull(PerParticleConfigManager.getConfigByType(footstep.id))
    }

    companion object {
        @BeforeAll
        @JvmStatic
        fun bootstrap() {
            TestBootstrap.run()
            VanillaParticles.preload()
        }
    }
}
