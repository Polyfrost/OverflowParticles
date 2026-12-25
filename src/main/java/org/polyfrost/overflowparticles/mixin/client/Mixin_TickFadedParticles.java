package org.polyfrost.overflowparticles.mixin.client;

//? if >1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpellParticle;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// these work out their next alpha from the current one, so each tick would build on the fade
@Mixin({CampfireSmokeParticle.class, SpellParticle.class})
public class Mixin_TickFadedParticles {
    @ModifyExpressionValue(
            method = "tick",
            at = {
                    @At(value = "FIELD", target = "Lnet/minecraft/client/particle/CampfireSmokeParticle;alpha:F", opcode = Opcodes.GETFIELD),
                    @At(value = "FIELD", target = "Lnet/minecraft/client/particle/SpellParticle;alpha:F", opcode = Opcodes.GETFIELD)
            }
    )
    private float overflowparticles$unfade(float original) {
        return ((Particle) (Object) this).overflowparticles$unfade(original);
    }
}
//?}
