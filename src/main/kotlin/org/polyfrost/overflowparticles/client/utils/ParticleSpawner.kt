@file:JvmName("ParticleSpawner")

package org.polyfrost.overflowparticles.client.utils

//? if >1.8.9 {
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.level.Level
//?} else {
/*import net.minecraft.entity.particle.ParticleType
import net.minecraft.world.World
*///?}
import org.polyfrost.overflowparticles.client.config.ParticleConfig
import kotlin.math.ceil

var isMultiplied = false

private const val PARTICLE_SPREAD = 0.125
private const val LARGE_SPREAD = 0.5

fun color(color: Int, targetColor: Float, config: ParticleConfig): Float {
    if (config.customColor) {
        val scalar = if (config.colorMode == 1) 1f else targetColor
        return color / 255f * scalar
    }

    return targetColor
}

const val FULL_BRIGHT = 0xF000F0

fun invertTint(config: ParticleConfig): Int =
    if (config.customColor) config.color.red shl 16 or (config.color.green shl 8) or config.color.blue else 0xFFFFFF

fun colorInt(color: Int, targetColor: Float, cfg: ParticleConfig): Int {
    return (color(color, targetColor, cfg) * 255f).toInt()
}

private fun jitter(copy: Int, spread: Double): Double {
    return if (copy == 0) 0.0 else (Math.random() * 2.0 - 1.0) * spread
}

//? if >1.8.9 {
private fun spreadOf(options: ParticleOptions): Double {
    return when (options.type) {
        ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER,
        ParticleTypes.SONIC_BOOM, ParticleTypes.GUST -> LARGE_SPREAD
        else -> PARTICLE_SPREAD
    }
}

fun spawn(
    options: ParticleOptions,
    config: ParticleConfig,
    level: Level,
    ignoreRange: Boolean,
    x: Double, y: Double, z: Double,
    xOffset: Double, yOffset: Double, zOffset: Double,
) {
    val spread = spreadOf(options)
    repeat(ceil(config.multiplier).toInt()) { copy ->
        isMultiplied = true
        level.addParticle(
            options,
            ignoreRange,
            //? if >=1.21.4 {
            true,
            //?}
            x + jitter(copy, spread), y + jitter(copy, spread), z + jitter(copy, spread),
            xOffset, yOffset, zOffset,
        )
    }
}
//?} else {
/*private fun spreadOf(type: ParticleType): Double {
    return if (type == ParticleType.EXPLOSION_LARGE || type == ParticleType.EXPLOSION_HUGE) LARGE_SPREAD else PARTICLE_SPREAD
}

fun spawn(
    type: ParticleType,
    config: ParticleConfig,
    level: World,
    ignoreRange: Boolean,
    x: Double, y: Double, z: Double,
    xOffset: Double, yOffset: Double, zOffset: Double,
    vararg parameters: Int,
) {
    val spread = spreadOf(type)
    repeat(ceil(config.multiplier).toInt()) { copy ->
        isMultiplied = true
        level.addParticle(
            type,
            ignoreRange,
            x + jitter(copy, spread), y + jitter(copy, spread), z + jitter(copy, spread),
            xOffset, yOffset, zOffset,
            *parameters,
        )
    }
}
*///?}
