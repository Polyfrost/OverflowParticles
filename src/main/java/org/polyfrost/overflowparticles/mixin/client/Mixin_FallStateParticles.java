package org.polyfrost.overflowparticles.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
//? if >1.8.9 {
import net.minecraft.world.entity.EntityType;
//?} else
//import net.minecraft.block.material.Material;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.polyfrost.overflowparticles.client.config.BlockParticleEntry;
import org.polyfrost.overflowparticles.client.config.ParticleConfig;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.particles.VanillaParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class Mixin_FallStateParticles extends Entity {
    //? if >1.8.9 {
    public Mixin_FallStateParticles(EntityType<?> arg, Level arg2) {
        super(arg, arg2);
    }

    @ModifyExpressionValue(
            method = "checkFallDamage",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;isAir()Z"
            )
    )
    private boolean overflowparticles$fall(boolean original) {
        Level world = this.level();
        if (!OverflowParticlesConfig.getModEnabled() || (world != null && !world.isClientSide())) {
            return original;
        }

        ParticleConfig config = PerParticleConfigManager.getConfigByType(VanillaParticles.BLOCKS);
        if (!config.getEnabled()) {
            return true;
        }

        BlockParticleEntry entry = PerParticleConfigManager.getBlockSetting();
        if (entry.getHideRunning()) {
            if (entry.getHideMode() == 1) {
                return true;
            } else if (!isInvisible()) {
                return true;
            }
        }

        return original;
    }
    //?} else {
    /*public Mixin_FallStateParticles(Level world) {
        super(world);
    }

    @ModifyExpressionValue(
            method = "checkFallDamage",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;getMaterial()Lnet/minecraft/block/material/Material;"
            )
    )
    private Material overflowparticles$fall(Material original) {
        if (!OverflowParticlesConfig.getModEnabled() || (this.world != null && !this.world.isClient)) {
            return original;
        }

        ParticleConfig config = PerParticleConfigManager.getConfigByType(VanillaParticles.BLOCKS);
        if (!config.getEnabled()) {
            return Material.AIR;
        }

        BlockParticleEntry entry = PerParticleConfigManager.getBlockSetting();
        if (entry.getHideRunning()) {
            if (entry.getHideMode() == 1) {
                return Material.AIR;
            } else if (!isInvisible()) {
                return Material.AIR;
            }
        }

        return original;
    }
    *///?}
}
