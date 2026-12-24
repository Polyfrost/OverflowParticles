package org.polyfrost.overflowparticles

import net.fabricmc.api.ClientModInitializer
import org.polyfrost.overflowparticles.client.OverflowParticlesClient

class OverflowParticlesEntrypoint : ClientModInitializer {
    override fun onInitializeClient() {
        OverflowParticlesClient.initialize()
    }
}
