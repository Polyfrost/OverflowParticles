package org.polyfrost.overflowparticles.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
//? if >1.8.9 {
import net.minecraft.world.level.block.state.BlockState;
//?} else
//import net.minecraft.block.state.BlockState;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.particles.VanillaParticles;
import org.spongepowered.asm.mixin.Mixin;

//? if >=1.21.10 {
@Mixin(ClientLevel.class)
//?} else {
/*@Mixin(ParticleEngine.class)
*///?}
public class Mixin_CancelBreakingParticles {
    @WrapMethod(
            //? if >=1.21.10 {
            method = "addDestroyBlockEffect"
            //?} elif >1.8.9 {
            /*method = "destroy"
            *///?} else {
            /*method = "addBlockMiningParticles(Lnet/minecraft/core/BlockPos;Lnet/minecraft/block/state/BlockState;)V"
            *///?}
    )
    private void overflowparticles$cancelBlockDestroy(BlockPos pos, BlockState state, Operation<Void> original) {
        if (OverflowParticlesConfig.getModEnabled() && (!PerParticleConfigManager.getConfigByType(VanillaParticles.BLOCKS).getEnabled() || PerParticleConfigManager.getBlockSetting().getHideDigging())) {
            return;
        }
        original.call(pos, state);
    }
}
