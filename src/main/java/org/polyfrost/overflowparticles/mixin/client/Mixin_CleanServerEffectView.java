package org.polyfrost.overflowparticles.mixin.client;

//? if >1.8.9 {
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//?} else {
/*import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.util.math.Vec3d;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
*///?}
import org.spongepowered.asm.mixin.Mixin;

//? if >1.8.9 {
@Mixin(ClientPacketListener.class)
public class Mixin_CleanServerEffectView {
    @WrapWithCondition(
        //? if >=26.3 {
        method = "tryAddParticle",
        //?} else
        /*method = "handleParticleEvent",*/
        at = @At(
            value = "INVOKE",
            //? if >=1.21.11 {
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;ZZDDDDDD)V"
            //?} else
            /*target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;ZDDDDDD)V"*/
        )
    )
    private boolean overflowparticles$cleanServerEffectView(
            ClientLevel level,
            ParticleOptions particle,
            boolean overrideLimiter,
            //? if >=1.21.11
            boolean alwaysShow,
            double x, double y, double z,
            double xSpeed, double ySpeed, double zSpeed
    ) {
        return !overflowparticles$shouldBlock(particle, x, y, z);
    }

    @Unique
    private static boolean overflowparticles$shouldBlock(ParticleOptions particle, double x, double y, double z) {
        if (particle.getType() != ParticleTypes.ENTITY_EFFECT) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (!OverflowParticlesConfig.getModEnabled() || !OverflowParticlesConfig.isCleanView() || !minecraft.options.getCameraType().isFirstPerson()) {
            return false;
        }

        Entity player = minecraft.player;
        return player != null && player.getBoundingBox().inflate(1.0, 0.5, 1.0).contains(x, y, z);
    }
}
//?} else {
/*@Mixin(ClientPlayNetworkHandler.class)
public class Mixin_CleanServerEffectView {
    @WrapWithCondition(
        method = "handleParticle",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/world/ClientLevel;addParticle(Lnet/minecraft/entity/particle/ParticleType;ZDDDDDD[I)V"
        )
    )
    private boolean overflowparticles$cleanServerEffectView(
            ClientLevel level,
            ParticleType particle,
            boolean ignoreDistance,
            double x, double y, double z,
            double xSpeed, double ySpeed, double zSpeed,
            int[] parameters
    ) {
        return !overflowparticles$shouldBlock(particle, x, y, z);
    }

    @Unique
    private static boolean overflowparticles$shouldBlock(ParticleType particle, double x, double y, double z) {
        if (particle != ParticleType.SPELL_MOB && particle != ParticleType.SPELL_MOB_AMBIENT) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (!OverflowParticlesConfig.getModEnabled() || !OverflowParticlesConfig.isCleanView() || minecraft.options.perspective != 0) {
            return false;
        }

        Entity player = minecraft.player;
        return player != null && player.getShape().grown(1.0, 0.5, 1.0).contains(new Vec3d(x, y, z));
    }
}
*///?}
