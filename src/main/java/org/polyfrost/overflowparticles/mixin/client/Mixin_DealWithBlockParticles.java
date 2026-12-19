package org.polyfrost.overflowparticles.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.multiplayer.ClientPacketListener;
//? if >1.8.9 {
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
//?} else
//import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.particles.VanillaParticles;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ClientPacketListener.class)
public class Mixin_DealWithBlockParticles {
    //? if >1.8.9 {
    @WrapMethod(method = "handleParticleEvent")
    private void overflowparticles$onServerFell(ClientboundLevelParticlesPacket packetIn, Operation<Void> original) {
        //~ if < 26.3 'particle()' -> 'getParticle()'
        boolean blockDust = packetIn.particle().getType().equals(VanillaParticles.BLOCK_DUST.getId());
    //?} else {
    /*@WrapMethod(method = "handleParticle")
    private void overflowparticles$onServerFell(ParticleS2CPacket packetIn, Operation<Void> original) {
    boolean blockDust = packetIn.getType() == VanillaParticles.BLOCK_DUST.getId();
    *///?}
        boolean hidden = blockDust && OverflowParticlesConfig.getModEnabled()
                && (!PerParticleConfigManager.getConfigByType(VanillaParticles.BLOCKS).getEnabled() || PerParticleConfigManager.getBlockSetting().getHideRunning());
        if (!hidden) {
            original.call(packetIn);
        }
    }
}
