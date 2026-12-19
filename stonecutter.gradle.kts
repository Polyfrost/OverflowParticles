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
        regex(eval(current.version, "= 1.8.9")) {
            replace("(?<![\\w.])ParticleEngine\\b", "ParticleManager", "(?<![\\w.])ParticleManager\\b", "ParticleEngine")
            replace("(?<![\\w.])TrackingEmitter\\b", "EmitterParticle", "(?<![\\w.])EmitterParticle\\b", "TrackingEmitter")
        }
        string(eval(current.version, "= 1.8.9")) {
            replace("net.minecraft.client.particle.Particle;", "net.minecraft.client.entity.particle.Particle;")
            replace("net.minecraft.client.particle.Particle\n", "net.minecraft.client.entity.particle.Particle\n")
            replace("net.minecraft.client.particle.ParticleEngine", "net.minecraft.client.ParticleManager")
            replace("net.minecraft.client.particle.TrackingEmitter", "net.minecraft.client.entity.particle.EmitterParticle")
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
