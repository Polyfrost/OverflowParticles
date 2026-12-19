package org.polyfrost.overflowparticles.client

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
//? if >1.8.9 {
import net.minecraft.world.effect.MobEffects
//?} else {
/*import net.minecraft.entity.living.effect.StatusEffect
*///?}
import net.minecraft.world.entity.player.Player
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket
//? if >1.8.9
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket
import net.minecraft.core.particles.ParticleTypes
import org.polyfrost.oneconfig.api.event.v1.eventHandler
import org.polyfrost.oneconfig.api.event.v1.events.PacketEvent
import org.polyfrost.oneconfig.api.event.v1.events.WorldEvent
import org.polyfrost.oneconfig.utils.v1.dsl.mc
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig
import org.polyfrost.overflowparticles.client.event.AttackEntityEvent
import java.util.Collections
import java.util.WeakHashMap

object OverflowParticlesEventHandler {

    private val LivingEntity.isBlind: Boolean
        get() {
            //? if >1.8.9 {
            return this.hasEffect(MobEffects.BLINDNESS)
            //?} else {
            /*return this.hasStatusEffect(StatusEffect.BLINDNESS.id)
            *///?}
        }

    private var lastAttacker: Player? = null

    private var targetId = -1

    private val damagedEntities: MutableSet<Entity> = Collections.synchronizedSet(Collections.newSetFromMap(WeakHashMap()))

    fun initialize() {
        eventHandler { _: WorldEvent.Unload -> ParticlePreview.clear() }.register()

        eventHandler { event: PacketEvent.Receive ->
            if (!OverflowParticlesConfig.modEnabled || OverflowParticlesConfig.invulnerabilityCheck == OverflowParticlesConfig.INVULNERABILITY_OFF) {
                return@eventHandler
            }

            val world = mc.level ?: return@eventHandler
            //? if >1.8.9 {
            val packet = event.getPacket<Packet<*>>() as? ClientboundDamageEventPacket ?: return@eventHandler
            val target = world.getEntity(packet.entityId()) ?: return@eventHandler
            //?} else {
            /*val packet = event.getPacket<Packet<*>>() as? ClientboundEntityEventPacket ?: return@eventHandler
            if (packet.event != 2.toByte()) return@eventHandler
            val target = packet.getEntity(world) ?: return@eventHandler
            *///?}

            damagedEntities.add(target)

            val attacker = lastAttacker
            if (attacker != null && targetId == target.id) {
                doCritical(attacker, target)
                doSharpness(attacker, target)
                lastAttacker = null
                targetId = -1
            }
        }.register()

        eventHandler { event: AttackEntityEvent ->
            //? if >1.8.9 {
            val targetWorld = event.target.level()

            val isClientWorld = targetWorld.isClientSide
            //?} else {
            /*val isClientWorld = event.target.world.isClient
            *///?}

            if (!OverflowParticlesConfig.modEnabled || !isClientWorld) {
                return@eventHandler
            }

            val mode = OverflowParticlesConfig.invulnerabilityCheck
            if (mode == OverflowParticlesConfig.INVULNERABILITY_OFF
                || (mode == OverflowParticlesConfig.INVULNERABILITY_DAMAGEABLE && event.target in damagedEntities)
            ) {
                doSharpness(event.player, event.target)
                doCritical(event.player, event.target)
                return@eventHandler
            }

            if (event.player.id == mc.player?.id) {
                lastAttacker = event.player
                targetId = event.target.id
            }
        }.register()
    }

    private fun doCritical(attacker: Player, target: Entity) {
        if (!OverflowParticlesConfig.alwaysCritical) {
            return
        }

        val criticalHit = attacker.fallDistance > 0.0F
            //? if >1.8.9 {
            && !attacker.onGround()
            && !attacker.onClimbable()
            //?} else {
            /*&& !attacker.onGround
            && !attacker.isClimbing
            *///?}
            && !attacker.isInWater()
            && !attacker.isBlind
            && attacker.vehicle == null
            && target is LivingEntity

        if (!criticalHit) {
            //? if >1.8.9 {
            mc.particleEngine.createTrackingEmitter(target, ParticleTypes.CRIT)
            //?} else {
            /*mc.particleManager.addEmitter(target, ParticleTypes.CRIT)
            *///?}
        }
    }

    private fun doSharpness(attacker: Player, target: Entity) {
        if (!OverflowParticlesConfig.alwaysSharp) {
            return
        }

        if (target is LivingEntity) {
            val heldItem = attacker.mainHandItem
            //? if >1.8.9 {
            if (heldItem.isEnchanted()) {
            //?} else
            //if (heldItem != null && heldItem.hasEnchantments()) {
                return
            }

            //? if >1.8.9 {
            mc.particleEngine.createTrackingEmitter(target, ParticleTypes.ENCHANTED_HIT)
            //?} else
            //mc.particleManager.addEmitter(target, ParticleTypes.CRIT_MAGIC)
        }
    }
}
