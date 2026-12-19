package org.polyfrost.overflowparticles.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=26.3
import net.minecraft.world.level.block.state.BlockState;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.particles.VanillaParticles;
import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21.10 {
@Mixin(ClientLevel.class)
//?} else {
/*@Mixin(ParticleEngine.class)
*///?}
public class Mixin_CancelDiggingParticles {
    @WrapMethod(
            // 26.3 merged the hit sound into addBreakingBlockEffects, so only the particle helper is wrapped
            //? if >=26.3 {
            method = "addBreakingParticles"
            //?} elif >=1.21.10 {
            /*method = "addBreakingBlockEffect"
            *///?} elif >1.8.9 {
            /*method = "crack"
            *///?} else {
            /*method = "addBlockMiningParticles(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)V"
            *///?}
    )
    private void overflowparticles$cancelBlockHit(
            BlockPos pos,
            Direction direction,
            //? if >=26.3
            BlockState state,
            Operation<Void> original
    ) {
        if (OverflowParticlesConfig.getModEnabled() && (!PerParticleConfigManager.getConfigByType(VanillaParticles.BLOCKS).getEnabled() || PerParticleConfigManager.getBlockSetting().getHideDigging())) {
            return;
        }
        //? if >=26.3 {
        original.call(pos, direction, state);
        //?} else
        //original.call(pos, direction);
    }
}
