package org.polyfrost.overflowparticles.api

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import org.polyfrost.oneconfig.api.event.v1.EventManager
import org.polyfrost.overflowparticles.client.event.AttackEntityEvent
import java.util.function.BooleanSupplier

/**
 * Lets other mods trigger OverflowParticles' hit particles.
 */
public object OverflowParticlesApi {

    // the default only applies until our entrypoint has run, and there is no world to attack in before that
    internal var ignorePostedAttacks: BooleanSupplier = BooleanSupplier { false }

    /**
     * Reports an attack by [player] on [target] that the game itself doesn't know about, so that OverflowParticles can
     * add the critical and sharpness particles from the user's settings. With "Hit Particles On" set to anything but
     * "Every Hit", they only show up once the target has taken damage.
     *
     * Call this when your mod shows a hit without calling `Player.attack`, for example for a click the game ignores
     * because of its miss cooldown. Don't call it for real attacks: OverflowParticles sees those itself, and the
     * particles would show up twice.
     *
     * Call it on the client thread, with entities from the client's level. It posts an [AttackEntityEvent]. It does
     * nothing if the user's config still has `checkInvulnerable` turned on, a setting from older versions that is no
     * longer in the menu.
     */
    @JvmStatic
    public fun postAttack(player: Player, target: Entity) {
        if (ignorePostedAttacks.asBoolean) return
        EventManager.INSTANCE.post(AttackEntityEvent(player, target))
    }
}
