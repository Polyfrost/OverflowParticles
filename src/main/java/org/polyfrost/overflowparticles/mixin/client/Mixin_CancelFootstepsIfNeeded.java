package org.polyfrost.overflowparticles.mixin.client;

//? if =1.8.9 {
/*import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.polyfrost.overflowparticles.client.config.BlockParticleEntry;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.particles.VanillaParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class Mixin_CancelFootstepsIfNeeded {
    @Shadow public Level world;

    @Inject(method = "doSprintingEffect", at = @At("HEAD"), cancellable = true)
    private void overflowparticles$runningParticle(CallbackInfo ci) {
        if (!OverflowParticlesConfig.getModEnabled() || (this.world != null && !this.world.isClient)) {
            return;
        }

        BlockParticleEntry entry = PerParticleConfigManager.getBlockSetting();
        if (!PerParticleConfigManager.getConfigByType(VanillaParticles.BLOCKS).getEnabled()
                || (entry.getHideRunning() && (entry.getHideMode() == 1 || !((Entity) (Object) this).isInvisible()))) {
            ci.cancel();
        }
    }
}
*///?}
