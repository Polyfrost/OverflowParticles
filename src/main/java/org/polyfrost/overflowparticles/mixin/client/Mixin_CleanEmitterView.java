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
    //? if >1.8.9 {
    @Shadow
    @Final
    private Entity entity;
    //?} else
    //@Shadow private Entity target;

    public Mixin_CleanEmitterView() {
        super(null, 0, 0, 0, 0, 0, 0);
    }

    @WrapMethod(method = "tick")
    private void overflowparticles$inline$cleanView(Operation<Void> original) {
        //? if >1.8.9 {
        if (OverflowParticlesConfig.getModEnabled() && OverflowParticlesConfig.isCleanView() && this.entity.equals(Minecraft.getInstance().player)) {
        //?} else
        //if (OverflowParticlesConfig.getModEnabled() && OverflowParticlesConfig.isCleanView() && this.target.equals(Minecraft.getInstance().player)) {
            this.remove();
        } else {
            original.call();
        }
    }
}
