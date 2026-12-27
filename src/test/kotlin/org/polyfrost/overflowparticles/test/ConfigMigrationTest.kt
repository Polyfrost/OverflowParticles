package org.polyfrost.overflowparticles.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.polyfrost.gradle.test.TestBootstrap
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig
import org.polyfrost.overflowparticles.client.particles.VanillaParticles

class ConfigMigrationTest {

    private fun migrate(version: Int, dropdown: Int) {
        OverflowParticlesConfig.configVersion = version
        OverflowParticlesConfig.checkInvulnerable = true
        OverflowParticlesConfig.invulnerabilityCheck = dropdown
        OverflowParticlesConfig.migrate()
    }

    @Test
    fun oldSwitchBecomesOnlyRealDamage() {
        migrate(version = 2, dropdown = OverflowParticlesConfig.INVULNERABILITY_OFF)
        assertEquals(OverflowParticlesConfig.INVULNERABILITY_DAMAGED, OverflowParticlesConfig.invulnerabilityCheck)
        assertFalse(OverflowParticlesConfig.checkInvulnerable)
    }

    @Test
    fun choiceMadeAfterTheSwitchWasReplacedSurvives() {
        migrate(version = 3, dropdown = OverflowParticlesConfig.INVULNERABILITY_DAMAGEABLE)
        assertEquals(OverflowParticlesConfig.INVULNERABILITY_DAMAGEABLE, OverflowParticlesConfig.invulnerabilityCheck)
        assertFalse(OverflowParticlesConfig.checkInvulnerable)
    }

    companion object {
        @BeforeAll
        @JvmStatic
        fun loadConfig() {
            TestBootstrap.run()
            VanillaParticles.preload()
            OverflowParticlesConfig.preload()
        }
    }
}
