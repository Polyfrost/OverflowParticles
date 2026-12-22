package org.polyfrost.overflowparticles.mixin.client;

//? if >1.8.9 && <1.21.11 {
/*import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.shaders.Program;
import org.polyfrost.overflowparticles.client.utils.BlendShader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// VulkanMod overwrites compileShaderInternal at the default priority, and only later mixins can inject into that
@Mixin(value = Program.class, priority = 1100)
public class Mixin_Program {
    @ModifyArg(
            method = "compileShaderInternal",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/preprocessor/GlslPreprocessor;process(Ljava/lang/String;)Ljava/util/List;"),
            index = 0
    )
    private static String overflowparticles$fadeBlendModes(
            String source,
            @Local(argsOnly = true) Program.Type type,
            @Local(argsOnly = true, ordinal = 0) String name
    ) {
        boolean ours = type == Program.Type.FRAGMENT && (name.equals("particle") || name.equals("position_tex"));
        return ours ? BlendShader.patch(source) : source;
    }
}
*///?}
