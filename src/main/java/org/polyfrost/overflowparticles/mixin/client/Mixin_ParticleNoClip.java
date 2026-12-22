package org.polyfrost.overflowparticles.mixin.client;

import net.minecraft.client.particle.Particle;
import net.minecraft.world.phys.AABB;
import org.polyfrost.overflowparticles.client.ParticlePreview;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.16.5 {
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Final;
//?} else {
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
*///?}

//? if >=1.12.2 {
@Mixin(Particle.class)
//?} else {
/*@Mixin(Entity.class)
*///?}
public abstract class Mixin_ParticleNoClip {
    @Shadow
    //? if >=1.16.5 {
    @Final
    protected ClientLevel level;
    //?} else {
    /*public Level world;
    *///?}

    @Inject(method = "move(DDD)V", at = @At("HEAD"), cancellable = true)
    private void overflowparticles$enableNoClip(double x, double y, double z, CallbackInfo ci) {
        //? if >=1.16.5 {
        boolean clientParticle = this.level == null || this.level.isClientSide();
        //?} else
        //boolean clientParticle = (this.world == null || this.world.isClient) && ((Object) this) instanceof Particle;
        if (clientParticle && (ParticlePreview.active || (OverflowParticlesConfig.getModEnabled() && OverflowParticlesConfig.INSTANCE.getParticleNoClip()))) {
            //? if >=1.16.5 {
            this.setBoundingBox(this.getBoundingBox().move(x, y, z));
            this.setLocationFromBoundingbox();
            //?} else {
            /*this.setShape(this.getBoundingBox().moved(x, y, z));
            this.setPositionFromShape();
            *///?}
            ci.cancel();
        }
    }

    @Shadow
    public abstract AABB getBoundingBox();
    //? if >=1.16.5 {
    @Shadow
    public abstract void setBoundingBox(AABB bb);
    @Shadow
    protected abstract void setLocationFromBoundingbox();
    //?} else {
    /*@Shadow public abstract void setShape(AABB bb);
    @Shadow private void setPositionFromShape() {}
    *///?}
}
