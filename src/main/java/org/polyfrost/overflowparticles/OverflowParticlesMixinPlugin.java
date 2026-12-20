package org.polyfrost.overflowparticles;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class OverflowParticlesMixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        //? if >=26.4 {
        return List.of("client.Mixin_ShaderManager", "client.Mixin_BlendParticles", "client.Mixin_BlendedParticleOrder", "client.Mixin_ImprovedTransparency");
        //?} elif >=26.3 {
        /*return List.of("client.Mixin_RenderPipelinesAccessor", "client.Mixin_ShaderManager", "client.Mixin_BlendParticles", "client.Mixin_BlendedParticleOrder", "client.Mixin_ImprovedTransparency");
        *///?} elif >=26.2 {
        /*return List.of("client.Mixin_RenderPipelinesAccessor", "client.Mixin_ShaderManager", "client.Mixin_BlendParticles", "client.Mixin_BlendedParticleOrder");
        *///?} elif >=26.1 {
        /*return List.of("client.Mixin_RenderPipelinesAccessor", "client.Mixin_ShaderManager", "client.Mixin_BlendParticles", "client.Mixin_GlCommandEncoder", "client.Mixin_BlendedParticleOrder");
        *///?} elif >=1.21.11 {
        /*return List.of("client.Mixin_RenderPipelinesAccessor", "client.Mixin_ShaderManager", "client.Mixin_BlendParticles", "client.Mixin_GlCommandEncoder");
        *///?} elif >1.8.9 {
        /*return List.of("client.Mixin_AccessParticleEngine", "client.Mixin_Program");
        *///?} else
        //return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
