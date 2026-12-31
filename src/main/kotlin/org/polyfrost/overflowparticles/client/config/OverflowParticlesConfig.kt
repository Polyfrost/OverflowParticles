package org.polyfrost.overflowparticles.client.config

import org.apache.logging.log4j.LogManager
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.ENABLE_TOGGLE_KEY
import org.polyfrost.oneconfig.api.config.v1.MetaKeys
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.Trees
import org.polyfrost.oneconfig.api.config.v1.annotations.Dropdown
import org.polyfrost.oneconfig.api.config.v1.annotations.Include
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.disableAllUnless
import org.polyfrost.oneconfig.api.config.v1.set
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.overflowparticles.client.ParticlePreview
import org.polyfrost.overflowparticles.client.particles.ParticleRegistry
import org.polyfrost.overflowparticles.client.particles.VanillaParticles

//? if >=1.16.5 {
import net.minecraft.core.particles.ParticleTypes
//?}

object OverflowParticlesConfig : Config("overflowparticles.json", "/assets/overflowparticles/overflowparticles.svg", "OverflowParticles", Category.COMBAT) {
    private val LOGGER = LogManager.getLogger("OverflowParticles / Config")

    private const val CONFIG_VERSION = 4

    const val INVULNERABILITY_OFF = 0
    const val INVULNERABILITY_DAMAGEABLE = 1
    const val INVULNERABILITY_DAMAGED = 2

    @Switch(title = "overflowparticles.config.mod-enabled", description = "overflowparticles.config.mod-enabled.description")
    @JvmStatic
    var modEnabled = true

    @Switch(
        title = "overflowparticles.config.is-clean-view",
        description = "overflowparticles.config.is-clean-view.description",
        subcategory = "overflowparticles.config.subcategory.features"
    )
    @JvmStatic
    var isCleanView = true

    @Switch(
        title = "overflowparticles.config.is-static-particle-color",
        description = "overflowparticles.config.is-static-particle-color.description",
        subcategory = "overflowparticles.config.subcategory.features"
    )
    @JvmStatic
    var isStaticParticleColor = false

    @Switch(
        title = "overflowparticles.config.particle-no-clip",
        description = "overflowparticles.config.particle-no-clip.description",
        subcategory = "overflowparticles.config.subcategory.features"
    )
    var particleNoClip = false

    @Switch(
        title = "overflowparticles.config.particle-shield",
        description = "overflowparticles.config.particle-shield.description",
        subcategory = "overflowparticles.config.subcategory.particle-shield"
    )
    @JvmStatic
    var particleShield = false

    @Slider(
        title = "overflowparticles.config.shield-size",
        description = "overflowparticles.config.shield-size.description",
        subcategory = "overflowparticles.config.subcategory.particle-shield",
        min = 0f, max = 5f, step = 0.1f
    )
    @JvmStatic
    var shieldSize = 1.4f

    @Switch(
        title = "overflowparticles.config.always-critical",
        subcategory = "overflowparticles.config.subcategory.hit-particle"
    )
    var alwaysCritical = false

    @Switch(
        title = "overflowparticles.config.always-sharp",
        subcategory = "overflowparticles.config.subcategory.hit-particle"
    )
    var alwaysSharp = false

    @Dropdown(
        title = "overflowparticles.config.invulnerability-check",
        description = "overflowparticles.config.invulnerability-check.description",
        subcategory = "overflowparticles.config.subcategory.hit-particle",
        options = ["overflowparticles.config.invulnerability-check.option.every-hit", "overflowparticles.config.invulnerability-check.option.skip-holograms", "overflowparticles.config.invulnerability-check.option.only-real-damage"]
    )
    var invulnerabilityCheck = INVULNERABILITY_OFF

    // the switch invulnerabilityCheck replaced. OverflowAnimations still reads it, and posts no attacks while it's on
    @Include
    var checkInvulnerable = false

    @Include
    var configVersion = 0

    override fun initialize(byConfigManager: Boolean) {
        super.initialize(byConfigManager)
        if (tree != null) disableAllUnless("modEnabled")
        try {
            migrate()
        } catch (e: Throwable) {
            LOGGER.error("Failed to migrate config to version {}", CONFIG_VERSION, e)
        }
    }

    // The config file is shared between game versions, and OneConfig re-adds saved keys this version doesn't
    // register. Hide those keys from search but keep them, so the other version's settings survive a save.
    //
    // The opt-in is for ParticlePreview, as OneConfig's ConfigPreview is still experimental.
    @OptIn(ExperimentalOneConfigUiApi::class)
    override fun onInitialized(tree: Tree) {
        tree.addMetadata("preview", ParticlePreview)
        val known = PerParticleConfigManager.configs.keys.mapTo(HashSet()) { it.toString() }
        if (mergeLegacyParticles(tree, known)) save()
        for ((key, node) in tree.map) {
            if (node is Tree && ':' in key && !key.startsWith("reserved:") && key !in known) {
                node[MetaKeys.HIDDEN] = true
            }
        }
        for ((key, config) in PerParticleConfigManager.configs) {
            for (node in (tree.get(key.toString()) as? Tree ?: continue).map.values) {
                (node as? Property<*>)?.addCallback {
                    ParticlePreview.show(config)
                    false
                }
            }
        }
    }

    // 1.8.9 used to key particles by their enum names, such as minecraft:villager_angry for minecraft:angry_villager.
    // Fold each property into its current entry unless that property was already changed. Runs on every load as both
    // versions share the file. Targets this version doesn't register have no defaults to compare with, so a version
    // that registers them migrates those instead.
    private fun mergeLegacyParticles(tree: Tree, known: Set<String>): Boolean {
        var merged = false
        for ((legacy, current) in ParticleRegistry.LEGACY_IDS) {
            if ("minecraft:$current" !in known) continue
            val old = tree.get("minecraft:$legacy") as? Tree ?: continue
            val target = tree.get("minecraft:$current") as? Tree ?: continue
            for ((key, node) in old.map) {
                val prop = target.get(key) as? Property<*> ?: continue
                if (node is Property<*> && prop.get() == prop.getMetadata<Any?>("default")) {
                    prop.overwrite(node, false, false, null)
                }
            }
            tree.remove("minecraft:$legacy")
            merged = true
        }
        return merged
    }

    internal fun migrate() {
        if (tree == null || configVersion >= CONFIG_VERSION) return

        if (configVersion < 1) {
            isStaticParticleColor = false
        }

        if (configVersion < 2) {
            isCleanView = true
        }

        if (configVersion < 3 && checkInvulnerable) {
            invulnerabilityCheck = INVULNERABILITY_DAMAGED
        }

        checkInvulnerable = false

        configVersion = CONFIG_VERSION
        save()
    }

    override fun makeTree(): Tree {
        val tree = super.makeTree()
        PerParticleConfigManager.fillConfigs()

        val priorityTypes = listOf(VanillaParticles.CRITICAL.id, VanillaParticles.CRITICAL_MAGIC.id)
        val orderedConfigs = PerParticleConfigManager.configs.entries.sortedBy {
            val index = priorityTypes.indexOf(it.value.particleType)
            if (index >= 0) index else priorityTypes.size
        }
        var i = -1
        for (particle in orderedConfigs) {
            i++
            val name = particle.key.toString()
            //? if >=1.16.5 {
            val t: Tree = if (particle.value.particleType == ParticleTypes.BLOCK) {
            //?} else {
            /*val t: Tree = if (particle.value.particleType == VanillaParticles.BLOCKS.id) {
            *///?}
                Trees.fromObject(PerParticleConfigManager.blockSetting, name)
                //todo t.addDependency("hideMode", "hideRunning")
            } else {
                Trees.fromObject(particle.value, name).also(particle.value::handle)
            }
            t[MetaKeys.TITLE] = particle.value.name
            t[MetaKeys.DESCRIPTION] = "Settings for the ${particle.value.name} particle."
            t[MetaKeys.ICON] = particle.value.icon()
            t[MetaKeys.CATEGORY] = "overflowparticles.config.category.general"
            t[MetaKeys.SUBCATEGORY] = "overflowparticles.config.subcategory.particles"
            t[MetaKeys.ORDER] = i
            t[MetaKeys.COLLAPSED] = particle.value.particleType !in priorityTypes
            t.getProp("enabled")?.let { toggle ->
                toggle[MetaKeys.TITLE] = particle.value.name
                t.addMetadata(ENABLE_TOGGLE_KEY, toggle)
                t.disableAllUnless("enabled")
            }
            tree.put(t)
        }
        return tree
    }
}
