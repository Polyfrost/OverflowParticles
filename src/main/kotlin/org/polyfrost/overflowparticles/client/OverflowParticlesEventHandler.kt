package org.polyfrost.overflowparticles.client

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
//? if >1.8.9 {
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.enchantment.Enchantments
//?} else {
/*import net.minecraft.enchantment.EnchantmentHelper
import net.minecraft.entity.living.effect.StatusEffect
*///?}
import net.minecraft.world.entity.player.Player
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket
//? if >1.8.9
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket
import net.minecraft.core.particles.ParticleTypes
import org.polyfrost.oneconfig.api.event.v1.eventHandler
import org.polyfrost.oneconfig.api.event.v1.events.PacketEvent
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

    private var targetId = -1

    private var lastVanillaCritical = false

    private var lastVanillaSharpness = false

    private val damagedEntities: MutableSet<Entity> = Collections.synchronizedSet(Collections.newSetFromMap(WeakHashMap()))

    fun initialize() {
        eventHandler { event: PacketEvent.Receive ->
            if (!OverflowParticlesConfig.modEnabled || OverflowParticlesConfig.invulnerabilityCheck == OverflowParticlesConfig.INVULNERABILITY_OFF) {
                return@eventHandler
            }

            //? if >1.8.9 {
            val world = mc.level ?: return@eventHandler
            val packet = event.getPacket<Packet<*>>() as? ClientboundDamageEventPacket ?: return@eventHandler
            val target = world.getEntity(packet.entityId()) ?: return@eventHandler
            //?} else {
            /*val world = mc.world ?: return@eventHandler
            val packet = event.getPacket<Packet<*>>() as? ClientboundEntityEventPacket ?: return@eventHandler
            if (packet.event != 2.toByte()) return@eventHandler
            val target = packet.getEntity(world) ?: return@eventHandler
            *///?}

            damagedEntities.add(target)

            //? if >1.8.9 {
            if (targetId == target.id) {
            //?} else {
            /*if (targetId == target.networkId) {
            *///?}
                doCritical(target, lastVanillaCritical)
                doSharpness(target, lastVanillaSharpness)
                targetId = -1
            }
        }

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
                doSharpness(event.target, isVanillaSharpness(event.player, event.target))
                doCritical(event.target, isVanillaCritical(event.player, event.target))
                return@eventHandler
            }

            //? if >1.8.9 {
            if (event.player.id == mc.player?.id) {
                targetId = event.target.id
                lastVanillaCritical = isVanillaCritical(event.player, event.target)
                lastVanillaSharpness = isVanillaSharpness(event.player, event.target)
            }
            //?} else {
            /*if (event.player.networkId == mc.player?.networkId) {
                targetId = event.target.networkId
                lastVanillaCritical = isVanillaCritical(event.player, event.target)
                lastVanillaSharpness = isVanillaSharpness(event.player, event.target)
            }
            *///?}
        }
    }

    private fun isVanillaCritical(attacker: Player, target: Entity): Boolean {
        return attacker.fallDistance > 0.0F
                //? if >1.8.9 {
                && attacker.getAttackStrengthScale(0.5F) > 0.9F
                && !attacker.isSprinting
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
    }

    private fun doCritical(target: Entity, vanillaCritical: Boolean) {
        if (!OverflowParticlesConfig.alwaysCritical) {
            return
        }

        if (!vanillaCritical) {
            //? if >1.8.9 {
            mc.particleEngine.createTrackingEmitter(target, ParticleTypes.CRIT)
            //?} else {
            /*mc.particleManager.addEmitter(target, ParticleTypes.CRIT)
            *///?}
        }
    }

    private fun isVanillaSharpness(attacker: Player, target: Entity): Boolean {
        //? if >1.8.9 {
        val targetType = BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(target.type)
        return attacker.mainHandItem.enchantments.keySet().any {
            it.`is`(Enchantments.SHARPNESS)
                    || it.`is`(Enchantments.SMITE) && targetType.`is`(EntityTypeTags.SENSITIVE_TO_SMITE)
                    || it.`is`(Enchantments.BANE_OF_ARTHROPODS) && targetType.`is`(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)
                    || it.`is`(Enchantments.IMPALING) && targetType.`is`(EntityTypeTags.SENSITIVE_TO_IMPALING)
        }
        //?} else {
        /*val heldItem = attacker.itemInHand
        return heldItem != null && target is LivingEntity && EnchantmentHelper.modifyDamage(heldItem, target.mobType) > 0.0F
        *///?}
    }

    private fun doSharpness(target: Entity, vanillaSharpness: Boolean) {
        if (!OverflowParticlesConfig.alwaysSharp || vanillaSharpness) {
            return
        }

        if (target is LivingEntity) {
            //? if >1.8.9 {
            mc.particleEngine.createTrackingEmitter(target, ParticleTypes.ENCHANTED_HIT)
            //?} else {
            /*mc.particleManager.addEmitter(target, ParticleTypes.CRIT_MAGIC)
            *///?}
        }
    }
}
