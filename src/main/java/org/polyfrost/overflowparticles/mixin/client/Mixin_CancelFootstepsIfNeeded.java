package org.polyfrost.overflowparticles.mixin.client;

//? if =1.8.9 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.polyfrost.overflowparticles.client.config.BlockParticleEntry;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
import org.polyfrost.overflowparticles.client.config.PerParticleConfigManager;
import org.polyfrost.overflowparticles.client.particles.VanillaParticles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Entity.class)
public class Mixin_CancelFootstepsIfNeeded {
    @Shadow public Level world;

    @WrapMethod(method = "doSprintingEffect")
    private void overflowparticles$inline$runningParticle(Operation<Void> original) {
        boolean hidden = false;
        if (OverflowParticlesConfig.getModEnabled() && (this.world == null || this.world.isClient)) {
            BlockParticleEntry entry = PerParticleConfigManager.getBlockSetting();
            hidden = !PerParticleConfigManager.getConfigByType(VanillaParticles.BLOCKS).getEnabled()
                    || (entry.getHideRunning() && (entry.getHideMode() == 1 || !((Entity) (Object) this).isInvisible()));
        }

        if (!hidden) {
            original.call();
        }
    }
}
*///?}
