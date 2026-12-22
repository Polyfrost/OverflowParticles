package org.polyfrost.overflowparticles.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TrackingEmitter;
import net.minecraft.world.entity.Entity;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(TrackingEmitter.class)
public abstract class Mixin_CleanEmitterView extends Particle {
    @Shadow
    @Final
    private Entity entity;

    // never runs, Mixin only copies the members below into the target
    @SuppressWarnings("NullAway")
    public Mixin_CleanEmitterView() {
        super(null, 0, 0, 0, 0, 0, 0);
    }

    @WrapMethod(method = "tick")
    private void overflowparticles$inline$cleanView(Operation<Void> original) {
        Entity player = Minecraft.getInstance().player;
        if (OverflowParticlesConfig.getModEnabled() && OverflowParticlesConfig.isCleanView() && player != null && this.entity.equals(player)) {
            this.remove();
        } else {
            original.call();
        }
    }
}
