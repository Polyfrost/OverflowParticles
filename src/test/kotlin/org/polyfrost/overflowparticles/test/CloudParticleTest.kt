package org.polyfrost.overflowparticles.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.polyfrost.gradle.test.TestBootstrap
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager
import org.polyfrost.overflowparticles.client.particles.VanillaParticles

class CloudParticleTest {

    @Test
    fun cloudHasItsOwnSettings() {
        PerParticleConfigManager.fillConfigs()
        assertEquals("Cloud", PerParticleConfigManager.getConfigByType(VanillaParticles.CLOUD).name)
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
