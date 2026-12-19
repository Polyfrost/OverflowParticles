package org.polyfrost.overflowparticles.client.particles

import net.minecraft.core.particles.ParticleType
//? if >=1.21.11 {
import net.minecraft.resources.Identifier as ResourceLocation
//?} else {
/*import net.minecraft.resources.ResourceLocation
*///?}
import org.apache.logging.log4j.LogManager
import java.util.concurrent.ConcurrentHashMap

//? if >=1.20.1 {
import net.minecraft.core.registries.BuiltInRegistries
//?}

object ParticleRegistry {
    private val LOGGER = LogManager.getLogger("OverflowParticles / Particle Registry")

    // Filled lazily from particle extraction, which Polydium can run on several threads.
    private val _cache = ConcurrentHashMap<ParticleType<*>, ResourceLocation>()
    private val _registry = mutableMapOf<ParticleType<*>, ParticleInfo>()

    /**
     * Read only view of the particle type registry
     */
    val registry: Map<ParticleType<*>, ParticleInfo>
        get() = _registry.toMap()

    fun create(
        name: String,
        id: ParticleType<*>,
        redirectsTo: ParticleInfo? = null,
        isIgnored: Boolean = false,
        isUnfair: Boolean = false
    ): ParticleInfo {
        val particleInfo = ParticleInfo(name, id, redirectsTo, isIgnored, isUnfair)
        if (particleInfo.id in _registry) {
            LOGGER.warn("Particle with id ${location(particleInfo.id)} is already registered.")
            return particleInfo
        }

        _registry[particleInfo.id] = particleInfo
        return particleInfo
    }

    @JvmStatic
    fun ofSingular(id: ParticleType<*>): ParticleInfo? {
        return _registry[id]
    }

    @JvmStatic
    fun of(id: ParticleType<*>): ParticleInfo? {
        val value = ofSingular(id) ?: return null
        return value.redirectsTo ?: value
    }

    /**
     * The modern id of each 1.8.9 particle whose enum name differs from it, so every version shares one config entry
     */
    val LEGACY_IDS = mapOf(
        "explosion_normal" to "poof",
        "explosion_large" to "explosion",
        "fireworks_spark" to "firework",
        "water_bubble" to "bubble",
        "water_splash" to "splash",
        "water_wake" to "fishing",
        "suspended" to "underwater",
        "crit_magic" to "enchanted_hit",
        "smoke_normal" to "smoke",
        "smoke_large" to "large_smoke",
        "spell" to "effect",
        "spell_instant" to "instant_effect",
        "spell_mob" to "entity_effect",
        "spell_mob_ambient" to "ambient_entity_effect",
        "spell_witch" to "witch",
        "drip_water" to "dripping_water",
        "drip_lava" to "dripping_lava",
        "villager_angry" to "angry_villager",
        "villager_happy" to "happy_villager",
        "town_aura" to "mycelium",
        "enchantment_table" to "enchant",
        "redstone" to "dust",
        "snowball" to "item_snowball",
        "slime" to "item_slime",
        "item_crack" to "item",
        "block_crack" to "block",
        "water_drop" to "rain",
    )

    @JvmStatic
    fun location(id: ParticleType<*>): ResourceLocation {
        return _cache.getOrPut(id) {
            //? if >=1.20.1 {
            BuiltInRegistries.PARTICLE_TYPE.getKey(id) ?: ResourceLocation.withDefaultNamespace("unknown")
            //?} else {
            /*id.name.lowercase().let { ResourceLocation(LEGACY_IDS[it] ?: it) }
            *///?}
        }
    }
}
