package org.polyfrost.overflowparticles.mixin.client;

import net.minecraft.client.multiplayer.ClientPacketListener;
//? if >1.8.9 {
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
//?} else
//import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.particles.VanillaParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class Mixin_DealWithBlockParticles {
    //? if >1.8.9 {
    @Inject(method = "handleParticleEvent", at = @At("HEAD"), cancellable = true)
    private void overflowparticles$onServerFell(ClientboundLevelParticlesPacket packetIn, CallbackInfo ci) {
        //~ if < 26.3 'particle()' -> 'getParticle()'
        boolean blockDust = packetIn.particle().getType().equals(VanillaParticles.BLOCK_DUST.getId());
    //?} else {
    /*@Inject(method = "handleParticle", at = @At("HEAD"), cancellable = true)
    private void overflowparticles$onServerFell(ParticleS2CPacket packetIn, CallbackInfo ci) {
    boolean blockDust = packetIn.getType() == VanillaParticles.BLOCK_DUST.getId();
    *///?}
        if (blockDust && OverflowParticlesConfig.getModEnabled()
                && (!PerParticleConfigManager.getConfigByType(VanillaParticles.BLOCKS).getEnabled() || PerParticleConfigManager.getBlockSetting().getHideRunning())) {
            ci.cancel();
        }
    }
}
