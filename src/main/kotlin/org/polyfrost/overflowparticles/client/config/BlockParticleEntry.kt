package org.polyfrost.overflowparticles.client.config

import org.polyfrost.oneconfig.api.config.v1.annotations.RadioButton
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch

class BlockParticleEntry {
    @Switch(title = "Hide Block Digging Particles")
    var hideDigging = false

    @Switch(title = "Hide Entity Running / Falling Particles")
    var hideRunning = false

    @RadioButton(
        title = "Mode",
        options = ["Visible entities only", "ALL"]
    )
    var hideMode = 1

    @Switch(title = "Fade", description = "Make particles fade rather than just disappearing.")
    var fade = false

    @Slider(title = "Fade Start", description = "When particles start to fade. 0 is right away, 0.5 is halfway, 1 is at the end.", max = 1F, min = 0F, step = 0.01f)
    var fadeStart = 0.5f
}
