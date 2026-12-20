package org.polyfrost.overflowparticles.mixin.client;

//? if >1.8.9 && <1.21.11 {
/*import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.Queue;

@Mixin(ParticleEngine.class)
public interface Mixin_AccessParticleEngine {
    @Accessor("particles") Map<ParticleRenderType, Queue<Particle>> overflowparticles$getParticles();
}
*///?}
