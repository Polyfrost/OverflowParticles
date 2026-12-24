package org.polyfrost.overflowparticles.client.event

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import org.polyfrost.oneconfig.api.event.v1.events.Event

/**
 * Posted to OneConfig's `EventManager` when a player attacks an entity, before the game handles the attack, and when a
 * mod reports an attack of its own with `OverflowParticlesApi.postAttack`.
 *
 * In singleplayer, the integrated server also posts it for the attacks it handles, on the server thread and with the
 * server's own entities. Check the side of the target's level before you touch anything on the client.
 */
public data class AttackEntityEvent(
    /**
     * The attacking player.
     */
    public val player: Player,

    /**
     * The attacked entity, which may be one that can't take damage.
     */
    public val target: Entity
) : Event
