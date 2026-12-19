plugins {
    id("dev.kikugie.stonecutter")
    id("org.polyfrost.mod.root")
}

stonecutter active "26.4-fabric" /* [SC] DO NOT EDIT */

polyfrost {
    replacements {
        classTweakerNamed()
    }
    format { ratchetFrom = "origin/main" }
}

stonecutter parameters {
    replacements {
        string(eval(current.version, "= 1.8.9")) {
            replace(
                "import net.minecraft.core.particles.ParticleType\n",
                "import org.polyfrost.overflowparticles.utils.ParticleType\n",
            )
            replace(
                "import net.minecraft.core.particles.ParticleTypes\n",
                "import net.minecraft.entity.particle.ParticleType as ParticleTypes\n",
            )
        }
    }
}
