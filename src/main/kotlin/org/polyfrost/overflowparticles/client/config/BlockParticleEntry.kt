package org.polyfrost.overflowparticles.client.config

import org.polyfrost.oneconfig.api.config.v1.annotations.Button
import org.polyfrost.oneconfig.api.config.v1.annotations.RadioButton
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.overflowparticles.client.ParticlePreview
import org.polyfrost.overflowparticles.client.particles.VanillaParticles

class BlockParticleEntry {
    @Switch(title = "overflowparticles.config.block-particle.hide-digging")
    var hideDigging = false

    @Switch(title = "overflowparticles.config.block-particle.hide-running")
    var hideRunning = false

    @RadioButton(
        title = "overflowparticles.config.block-particle.hide-mode",
        options = ["overflowparticles.config.block-particle.hide-mode.option.visible-entities-only", "overflowparticles.config.block-particle.hide-mode.option.all"]
    )
    var hideMode = 1

    @Switch(title = "overflowparticles.config.block-particle.fade", description = "overflowparticles.config.block-particle.fade.description")
    var fade = false

    @Slider(title = "overflowparticles.config.block-particle.fade-start", description = "overflowparticles.config.block-particle.fade-start.description", max = 1F, min = 0F, step = 0.01f)
    var fadeStart = 0.5f

    @Button(title = "overflowparticles.config.block-particle.preview", description = "overflowparticles.config.block-particle.preview.description", text = "overflowparticles.config.block-particle.preview.text")
    fun preview() = ParticlePreview.show(PerParticleConfigManager.getConfigByType(VanillaParticles.BLOCKS))
}
