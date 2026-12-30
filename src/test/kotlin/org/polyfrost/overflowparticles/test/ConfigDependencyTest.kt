package org.polyfrost.overflowparticles.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.polyfrost.gradle.test.TestBootstrap
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager
import org.polyfrost.overflowparticles.client.particles.VanillaParticles

class ConfigDependencyTest {

    private fun assertGrayedOutWithout(tree: Tree, option: String, toggle: String) {
        val switch = tree.getProp(toggle)
        val before = switch.getAs<Boolean>()
        try {
            switch.setAs(false)
            assertEquals(Property.Display.DISABLED, tree.getProp(option).display)
            switch.setAs(true)
            assertEquals(Property.Display.SHOWN, tree.getProp(option).display)
        } finally {
            switch.setAs(before)
        }
    }

    private fun particle(id: String) = OverflowParticlesConfig.tree!!.get(id) as Tree

    @Test
    fun shieldSizeNeedsParticleShield() = assertGrayedOutWithout(OverflowParticlesConfig.tree!!, "shieldSize", "particleShield")

    @Test
    fun blockOptionsNeedTheirSwitches() {
        val blocks = PerParticleConfigManager.configs.entries.first { it.value.isBlocks }.key.toString()
        assertGrayedOutWithout(particle(blocks), "hideMode", "hideRunning")
        assertGrayedOutWithout(particle(blocks), "fadeStart", "fade")
    }

    @Test
    fun fadeStartNeedsFadeOnEveryParticleThatFades() {
        for ((id, config) in PerParticleConfigManager.configs) {
            if (!config.isFireworkTriggered) assertGrayedOutWithout(particle(id.toString()), "fadeStart", "fade")
        }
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
