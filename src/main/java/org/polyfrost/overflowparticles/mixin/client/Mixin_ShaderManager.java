package org.polyfrost.overflowparticles.mixin.client;

//? if >=1.21.11 {
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import org.polyfrost.overflowparticles.client.utils.BlendShader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ShaderManager.class)
public class Mixin_ShaderManager {
    @ModifyArg(
            method = "loadShader",
            at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableMap$Builder;put(Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap$Builder;", remap = false),
            index = 1
    )
    private static Object overflowparticles$fadeBlendModes(Object source, @Local(argsOnly = true) Identifier file) {
        String path = file.getPath();
        boolean ours = path.equals("shaders/core/particle.fsh") || path.equals("shaders/core/position_tex_color.fsh");
        return ours ? BlendShader.patch((String) source) : source;
    }
}
//?}
