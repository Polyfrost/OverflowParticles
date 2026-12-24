package org.polyfrost.overflowparticles.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TrackingEmitter;
import net.minecraft.world.entity.Entity;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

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

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void overflowparticles$cleanView(CallbackInfo ci) {
        Entity player = Minecraft.getInstance().player;
        if (OverflowParticlesConfig.getModEnabled() && OverflowParticlesConfig.isCleanView() && player != null && this.entity.equals(player)) {
            this.remove();
            ci.cancel();
        }
    }
}
