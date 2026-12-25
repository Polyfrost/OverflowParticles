package org.polyfrost.overflowparticles.api

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.overflowparticles.client.event.AttackEntityEvent

/**
 * Lets other mods trigger OverflowParticles' hit particles.
 */
public object OverflowParticlesApi {

    /**
     * Reports an attack by [player] on [target] that the game itself doesn't know about, so that OverflowParticles can
     * add the critical and sharpness particles from the user's settings. With "Hit Particles On" set to anything but
     * "Every Hit", they only show up once the target has taken damage.
     *
     * Call this when your mod shows a hit without calling `Player.attack`, for example for a click the game ignores
     * because of its miss cooldown. Don't call it for real attacks: OverflowParticles sees those itself, and the
     * particles would show up twice.
     *
     * Call it on the client thread, with entities from the client's level. It posts an [AttackEntityEvent].
     */
    @JvmStatic
    public fun postAttack(player: Player, target: Entity) {
        EventManager.INSTANCE.post(AttackEntityEvent(player, target))
    }
}
