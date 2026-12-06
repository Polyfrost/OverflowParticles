package org.polyfrost.overflowparticles.client.glow;

//? if >1.8.9 {
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;
//? if >=1.21.4 {
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;
import net.minecraft.client.renderer.LevelTargetBundle;
//?}
//? if >=1.21.5 {
import java.util.OptionalDouble;
import net.minecraft.client.renderer.RenderPipelines;
//?}
//? if >=1.21.8 {
import com.mojang.blaze3d.buffers.Std140Builder;
import net.minecraft.client.renderer.MappableRingBuffer;
//?}
//? if >=26.3 {
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFactor;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
//?} elif >=1.21.5 {
/*import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.textures.FilterMode;
*///?}
//? if >=1.21.8 && <26.3 {
/*import com.mojang.blaze3d.textures.GpuTextureView;
*///?}
//? if =26.2 {
/*import com.mojang.blaze3d.GpuFormat;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BindGroupLayout;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.platform.BlendFactor;
import com.mojang.blaze3d.textures.GpuSampler;
*///?}
//? if =26.1 {
/*import com.mojang.blaze3d.pipeline.ColorTargetState;
*///?}
//? if >=26.2 {
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.joml.Vector4f;
//?} elif >=1.21.5 {
/*import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import java.util.OptionalInt;
*///?}
//? if >=1.21.10 && <26.2 {
/*import net.minecraft.client.renderer.feature.ParticleFeatureRenderer;
*///?}
//? if >=26.1 {
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
//?} elif >=1.21.10 {
/*import net.minecraft.client.renderer.state.QuadParticleRenderState;
*///?}
//? if <1.21.10 {
/*import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
*///?}
//? if >=1.21.4 && <1.21.10 {
/*import net.minecraft.client.renderer.RenderType;
*///?}
//? if >=1.21.5 && <1.21.8 {
/*import com.mojang.blaze3d.textures.GpuTexture;
*///?}
//? if <1.21.5 {
/*import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import org.lwjgl.opengl.GL11;
*///?}
//? if >1.8.9 && <1.21.5 {
/*import com.mojang.blaze3d.platform.GlStateManager;
*///?}
//? if =1.21.4 {
/*import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.ShaderDefines;
import net.minecraft.client.renderer.ShaderProgram;
*///?}
//? if <1.21.4 {
/*import com.mojang.blaze3d.pipeline.TextureTarget;
import java.io.IOException;
import java.io.UncheckedIOException;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
*///?}
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

public final class ParticleGlow {
    public static boolean hasSource;
    //? if >=1.21.10 {
    public static final QuadParticleRenderState SOURCE = new QuadParticleRenderState();
    //?}

    //? if >=26.2 {
    private static final BlendFunction ADDITIVE = new BlendFunction(BlendFactor.ONE, BlendFactor.ONE, BlendFactor.ZERO, BlendFactor.ONE);
    //?} elif >=1.21.5 {
    /*private static final BlendFunction ADDITIVE = new BlendFunction(SourceFactor.ONE, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE);
    *///?}
    //? if >=1.21.5 {
    private static final RenderPipeline DOWNSAMPLE = blurPipeline("glow_down", "kawase_down", false);
    private static final RenderPipeline UPSAMPLE = blurPipeline("glow_up", "kawase_up", false);
    private static final RenderPipeline UPSAMPLE_ADDITIVE = blurPipeline("glow_up_additive", "kawase_up", true);
    //?} elif >=1.21.4 {
    /*private static final ShaderProgram DOWNSAMPLE = new ShaderProgram(id("post/kawase_down"), DefaultVertexFormat.POSITION, ShaderDefines.EMPTY);
    private static final ShaderProgram UPSAMPLE = new ShaderProgram(id("post/kawase_up"), DefaultVertexFormat.POSITION, ShaderDefines.EMPTY);
    private static final ShaderProgram UPSAMPLE_ADDITIVE = new ShaderProgram(id("post/kawase_up"), DefaultVertexFormat.POSITION, ShaderDefines.builder().define("APPLY_STRENGTH").build());
    *///?} else {
    /*private static EffectInstance DOWNSAMPLE;
    private static EffectInstance UPSAMPLE;
    private static EffectInstance UPSAMPLE_ADDITIVE;
    private static final List<RenderTarget> legacyTargets = new ArrayList<>();
    *///?}

    //? if >=1.21.8
    private static MappableRingBuffer strengthBuffer;

    //? if >=26.2 {
    private static final List<GlowDraw> draws = new ArrayList<>();
    private static FeatureFrameContext context;
    private static GpuBufferSlice dynamicTransforms;

    private record GlowDraw(SingleQuadParticle.Layer layer, StagedVertexBuffer.Draw draw, AbstractTexture texture) {
    }
    //?}
    //? if >=1.21.10 && <26.2 {
    /*private static final ParticleFeatureRenderer.ParticleBufferCache[] bufferCaches = new ParticleFeatureRenderer.ParticleBufferCache[6];
    private static int bufferCacheIndex;
    *///?}
    //? if >=1.21.4 && <1.21.10 {
    /*private static final Map<RenderType, ByteBufferBuilder> buffers = new LinkedHashMap<>();
    private static final Map<RenderType, BufferBuilder> builders = new LinkedHashMap<>();
    *///?} elif <1.21.4 {
    /*private static final Map<ParticleRenderType, ByteBufferBuilder> buffers = new LinkedHashMap<>();
    private static final Map<ParticleRenderType, BufferBuilder> builders = new LinkedHashMap<>();
    *///?}

    private ParticleGlow() {
    }

    //? if >=1.21.5 {
    private static RenderPipeline blurPipeline(String name, String shader, boolean additive) {
        RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
                .withLocation(id("pipeline/" + name))
                //? if >=1.21.10 {
                .withVertexShader("core/screenquad")
                //?} else
                //.withVertexShader("core/blit_screen")
                .withFragmentShader(id("post/" + shader));
        //? if >=26.1 {
        builder.withColorTargetState(additive ? new ColorTargetState(ADDITIVE) : ColorTargetState.DEFAULT);
        //?} else
        //if (additive) builder.withBlend(ADDITIVE);
        //? if >=26.2 {
        builder.withBindGroupLayout(BindGroupLayouts.IN_SAMPLER);
        //?} else
        //builder.withSampler("InSampler");
        if (additive) {
            builder.withShaderDefine("APPLY_STRENGTH");
            //? if >=26.2 {
            builder.withBindGroupLayout(BindGroupLayout.builder().withUniform("GlowConfig", UniformType.UNIFORM_BUFFER).build());
            //?} elif >=1.21.8 {
            /*builder.withUniform("GlowConfig", UniformType.UNIFORM_BUFFER);
            *///?} else
            //builder.withUniform("Strength", UniformType.FLOAT);
        }
        return builder.build();
    }
    //?}

    //? if >=1.21.11 {
    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("overflowparticles", path);
    }
    //?} else {
    /*private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("overflowparticles", path);
    }
    *///?}

    public static boolean isEnabled() {
        return OverflowParticlesConfig.getModEnabled() && OverflowParticlesConfig.getParticleGlow();
    }

    private static void clearSource() {
        //? if >=1.21.10 {
        SOURCE.clear();
        //?} else {
        /*for (BufferBuilder builder : builders.values()) {
            MeshData mesh = builder.build();
            if (mesh != null) mesh.close();
        }
        builders.clear();
        *///?}
        hasSource = false;
    }

    private static int levelCount(RenderTarget main) {
        int passes = OverflowParticlesConfig.getGlowPasses();
        int count = 1;
        while (count <= passes && (main.width >> count > 1 || main.height >> count > 1)) count++;
        return count;
    }

    //? if >=1.21.4 && <1.21.10 {
    /*public static void collect(Particle particle, Camera camera, float partialTick) {
        RenderType type = particle.getRenderType().renderType();
        if (type == null) return;
        BufferBuilder builder = builders.computeIfAbsent(type, renderType -> new BufferBuilder(
                buffers.computeIfAbsent(renderType, ignored -> new ByteBufferBuilder(renderType.bufferSize())),
                renderType.mode(),
                renderType.format()
        ));
        particle.render(builder, camera, partialTick);
        hasSource = true;
    }
    *///?} elif <1.21.4 {
    /*public static void collect(Particle particle, Camera camera, float partialTick) {
        ParticleRenderType type = particle.getRenderType();
        if (type == ParticleRenderType.CUSTOM || type == ParticleRenderType.NO_RENDER) return;
        BufferBuilder builder = builders.computeIfAbsent(type, renderType -> new BufferBuilder(
                buffers.computeIfAbsent(renderType, ignored -> new ByteBufferBuilder(1536)),
                VertexFormat.Mode.QUADS,
                DefaultVertexFormat.PARTICLE
        ));
        particle.render(builder, camera, partialTick);
        hasSource = true;
    }
    *///?}

    //? if >=26.2 {
    public static void prepare(FeatureFrameContext context, GpuBufferSlice dynamicTransforms) {
        draws.clear();
        if (!hasSource) {
            return;
        }

        StagedVertexBuffer stagedBuffer = context.stagedVertexBuffer();
        for (SingleQuadParticle.Layer layer : SOURCE.layers()) {
            StagedVertexBuffer.Draw draw = stagedBuffer.appendDraw(DefaultVertexFormat.PARTICLE, PrimitiveTopology.QUADS);
            SOURCE.buildLayer(layer, stagedBuffer.getVertexBuilder(draw));
            //? if >=26.3
            stagedBuffer.requestIndexCount(draw);
            draws.add(new GlowDraw(layer, draw, context.textureManager().getTexture(layer.textureAtlasLocation())));
        }
        draws.sort(Comparator.comparing(draw -> draw.layer().translucent()));
        clearSource();
        ParticleGlow.context = context;
        ParticleGlow.dynamicTransforms = dynamicTransforms;
    }

    public static void release() {
        draws.clear();
        context = null;
        dynamicTransforms = null;
    }
    //?}

    //? if >=1.21.4 {
    public static void addToFrame(FrameGraphBuilder frame, LevelTargetBundle targets, boolean afterTransparency) {
        //? if <26.3 {
        /*if ((targets.particles != null) != afterTransparency) return;
        *///?}
        //? if >=26.2 {
        boolean ready = !draws.isEmpty();
        //?} elif >=1.21.10 {
        /*boolean ready = hasSource;
        *///?} else
        //boolean ready = true;
        if (!isEnabled() || !ready) {
            clearSource();
            return;
        }

        //? if >=26.2 {
        RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget();
        //?} else
        //RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        FramePass pass = frame.addPass("overflowparticles_glow");
        targets.main = pass.readsAndWrites(targets.main);
        //? if <1.21.10 {
        /*if (targets.particles != null) pass.reads(targets.particles);
        *///?}

        List<ResourceHandle<RenderTarget>> levels = new ArrayList<>();
        for (int i = 0, count = levelCount(main); i < count; i++) {
            levels.add(pass.createsInternal("overflowparticles_glow_" + i, levelDescriptor(Math.max(1, main.width >> i), Math.max(1, main.height >> i), i == 0)));
        }

        //? if >=26.2 {
        List<GlowDraw> frameDraws = List.copyOf(draws);
        FeatureFrameContext frameContext = context;
        GpuBufferSlice frameTransforms = dynamicTransforms;
        //?}
        float strength = OverflowParticlesConfig.getGlowStrength();
        ResourceHandle<RenderTarget> mainHandle = targets.main;
        pass.executes(() -> {
            //? if <1.21.10 {
            /*if (!hasSource) return;
            *///?}
            RenderTarget mainTarget = mainHandle.get();
            List<RenderTarget> levelTargets = levels.stream().map(ResourceHandle::get).toList();
            //? if >=26.2 {
            try (RenderPass renderPass = renderPass("Particle glow source", levelTargets.getFirst(), mainTarget)) {
                drawSource(renderPass, frameContext, frameTransforms, frameDraws);
            }
            //?} else
            //drawSource(levelTargets.getFirst(), mainTarget);
            blur(mainTarget, levelTargets, strength);
        });
    }

    private static RenderTargetDescriptor levelDescriptor(int width, int height, boolean depth) {
        //? if >=26.3 {
        return new RenderTargetDescriptor(width, height, new RenderTargetDescriptor.TextureProperties(new Vector4f(0f), GpuFormat.RGBA8_UNORM), null);
        //?} elif =26.2 {
        /*return new RenderTargetDescriptor(width, height, false, new Vector4f(0f), GpuFormat.RGBA8_UNORM);
        *///?} elif >=1.21.5 {
        /*return new RenderTargetDescriptor(width, height, false, 0);
        *///?} else
        //return new RenderTargetDescriptor(width, height, depth);
    }
    //?} else {
    /*public static void render(boolean afterTransparency) {
        Minecraft minecraft = Minecraft.getInstance();
        if ((minecraft.levelRenderer.getParticlesTarget() != null) != afterTransparency) return;
        if (!isEnabled() || !hasSource) {
            clearSource();
            return;
        }

        loadEffects();
        RenderTarget main = minecraft.getMainRenderTarget();
        int count = levelCount(main);
        for (int i = 0; i < count; i++) {
            int width = Math.max(1, main.width >> i);
            int height = Math.max(1, main.height >> i);
            if (i == legacyTargets.size()) {
                legacyTargets.add(new TextureTarget(width, height, i == 0, Minecraft.ON_OSX));
            } else if (legacyTargets.get(i).width != width || legacyTargets.get(i).height != height) {
                legacyTargets.get(i).resize(width, height, Minecraft.ON_OSX);
            }
        }

        List<RenderTarget> levels = legacyTargets.subList(0, count);
        drawSource(levels.getFirst(), main);
        blur(main, levels, OverflowParticlesConfig.getGlowStrength());
    }

    private static void loadEffects() {
        if (DOWNSAMPLE != null) return;
        ResourceManager resources = Minecraft.getInstance().getResourceManager();
        ResourceProvider provider = location -> resources.getResource(id(location.getPath().replace("shaders/program/", "shaders/post/")));
        try {
            DOWNSAMPLE = new EffectInstance(provider, "legacy_kawase_down");
            UPSAMPLE = new EffectInstance(provider, "legacy_kawase_up");
            UPSAMPLE_ADDITIVE = new EffectInstance(provider, "legacy_kawase_up");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
    *///?}

    private static void blur(RenderTarget main, List<RenderTarget> levels, float strength) {
        for (int i = 1; i < levels.size(); i++) {
            blit(DOWNSAMPLE, levels.get(i - 1), levels.get(i), strength);
        }
        for (int i = levels.size() - 2; i > 0; i--) {
            blit(UPSAMPLE, levels.get(i + 1), levels.get(i), strength);
        }
        blit(UPSAMPLE_ADDITIVE, levels.get(Math.min(1, levels.size() - 1)), main, strength);
        //? if <1.21.5 {
        /*RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        main.bindWrite(false);
        *///?}
    }

    //? if >=26.2 {
    private static void drawSource(RenderPass renderPass, FeatureFrameContext context, GpuBufferSlice transforms, List<GlowDraw> draws) {
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", transforms);
        bindTexture(renderPass, "Sampler2", context.lightmap(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        for (GlowDraw draw : draws) {
            StagedVertexBuffer.ExecuteInfo info = context.stagedVertexBuffer().getExecuteInfo(draw.draw());
            if (info == null) continue;
            setPipeline(renderPass, draw.layer().pipeline());
            renderPass.setVertexBuffer(0, info.vertexBuffer().slice());
            renderPass.setIndexBuffer(info.indexBuffer(), info.indexType());
            bindTexture(renderPass, "Sampler0", draw.texture().getTextureView(), draw.texture().getSampler());
            renderPass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);
        }
    }

    private static void bindTexture(RenderPass renderPass, String name, GpuTextureView texture, GpuSampler sampler) {
        //? if >=26.3 {
        renderPass.setUniform(name, texture, sampler);
        //?} else
        //renderPass.bindTexture(name, texture, sampler);
    }
    //?}

    //? if >=1.21.10 && <26.2 {
    /*private static void drawSource(RenderTarget glow, RenderTarget main) {
        Minecraft minecraft = Minecraft.getInstance();
        ParticleFeatureRenderer.ParticleBufferCache solidCache = bufferCache(0);
        ParticleFeatureRenderer.ParticleBufferCache translucentCache = bufferCache(1);
        bufferCacheIndex = (bufferCacheIndex + 2) % bufferCaches.length;
        //? if >=26.1 {
        /^QuadParticleRenderState.PreparedBuffers solid = SOURCE.prepare(solidCache, false);
        QuadParticleRenderState.PreparedBuffers translucent = SOURCE.prepare(translucentCache, true);
        GpuTextureView lightmap = minecraft.gameRenderer.lightmap();
        ^///?} else {
        QuadParticleRenderState.PreparedBuffers solid = SOURCE.prepare(solidCache);
        QuadParticleRenderState.PreparedBuffers translucent = solid;
        translucentCache = solidCache;
        GpuTextureView lightmap = minecraft.gameRenderer.lightTexture().getTextureView();
        //?}
        clearSource();

        try (RenderPass renderPass = renderPass("Particle glow source", glow, main)) {
            renderPass.setUniform("Projection", RenderSystem.getProjectionMatrixBuffer());
            renderPass.setUniform("Fog", RenderSystem.getShaderFog());
            //? if >=1.21.11 {
            /^renderPass.bindTexture("Sampler2", lightmap, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            ^///?} else
            renderPass.bindSampler("Sampler2", lightmap);
            //? if >=26.1 {
            /^if (solid != null) SOURCE.render(solid, solidCache, renderPass, minecraft.getTextureManager());
            if (translucent != null) SOURCE.render(translucent, translucentCache, renderPass, minecraft.getTextureManager());
            ^///?} else {
            if (solid != null) {
                SOURCE.render(solid, solidCache, renderPass, minecraft.getTextureManager(), false);
                SOURCE.render(translucent, translucentCache, renderPass, minecraft.getTextureManager(), true);
            }
            //?}
        }
    }

    private static ParticleFeatureRenderer.ParticleBufferCache bufferCache(int offset) {
        int index = bufferCacheIndex + offset;
        if (bufferCaches[index] == null) {
            bufferCaches[index] = new ParticleFeatureRenderer.ParticleBufferCache();
        }
        return bufferCaches[index];
    }
    *///?}

    //? if >=1.21.8 && <1.21.10 {
    /*private static void drawSource(RenderTarget glow, RenderTarget main) {
        GpuTextureView previousColor = RenderSystem.outputColorTextureOverride;
        GpuTextureView previousDepth = RenderSystem.outputDepthTextureOverride;
        RenderSystem.outputColorTextureOverride = glow.getColorTextureView();
        RenderSystem.outputDepthTextureOverride = main.getDepthTextureView();
        try {
            for (Map.Entry<RenderType, BufferBuilder> entry : builders.entrySet()) {
                MeshData mesh = entry.getValue().build();
                if (mesh != null) entry.getKey().draw(mesh);
            }
        } finally {
            RenderSystem.outputColorTextureOverride = previousColor;
            RenderSystem.outputDepthTextureOverride = previousDepth;
            builders.clear();
            hasSource = false;
        }
    }
    *///?}

    //? if >=1.21.5 && <1.21.8 {
    /*private static void drawSource(RenderTarget glow, RenderTarget main) {
        for (Map.Entry<RenderType, BufferBuilder> entry : builders.entrySet()) {
            MeshData mesh = entry.getValue().build();
            if (mesh != null) drawMesh(entry.getKey(), mesh, glow, main);
        }
        builders.clear();
        hasSource = false;
    }

    private static void drawMesh(RenderType type, MeshData mesh, RenderTarget glow, RenderTarget main) {
        type.setupRenderState();
        try (mesh) {
            RenderPipeline pipeline = type.getRenderPipeline();
            GpuBuffer vertices = pipeline.getVertexFormat().uploadImmediateVertexBuffer(mesh.vertexBuffer());
            RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(mesh.drawState().mode());
            int indexCount = mesh.drawState().indexCount();
            try (RenderPass renderPass = renderPass("Particle glow source", glow, main)) {
                renderPass.setPipeline(pipeline);
                renderPass.setVertexBuffer(0, vertices);
                for (int i = 0; i < 12; i++) {
                    GpuTexture texture = RenderSystem.getShaderTexture(i);
                    if (texture != null) renderPass.bindSampler("Sampler" + i, texture);
                }
                renderPass.setIndexBuffer(indices.getBuffer(indexCount), indices.type());
                renderPass.drawIndexed(0, indexCount);
            }
        }
        type.clearRenderState();
    }
    *///?}

    //? if <1.21.5 {
    /*private static void drawSource(RenderTarget glow, RenderTarget main) {
        glow.setClearColor(0f, 0f, 0f, 0f);
        //? if >=1.21.4 {
        /^glow.clear();
        ^///?} else
        glow.clear(Minecraft.ON_OSX);
        glow.copyDepthFrom(main);
        //? if <1.21.4 {
        LightTexture lightTexture = Minecraft.getInstance().gameRenderer.lightTexture();
        lightTexture.turnOnLightLayer();
        RenderSystem.enableDepthTest();
        //?}
        for (var entry : builders.entrySet()) {
            MeshData mesh = entry.getValue().build();
            if (mesh == null) continue;
            //? if >=1.21.4 {
            /^entry.getKey().setupRenderState();
            ^///?} else
            entry.getKey().begin(Tesselator.getInstance(), Minecraft.getInstance().getTextureManager());
            glow.bindWrite(false);
            BufferUploader.drawWithShader(mesh);
            //? if >=1.21.4 {
            /^entry.getKey().clearRenderState();
            ^///?}
        }
        //? if <1.21.4 {
        RenderSystem.depthMask(true);
        lightTexture.turnOffLightLayer();
        //?}
        builders.clear();
        hasSource = false;
    }

    private static void blit(
            //? if >=1.21.4 {
            /^ShaderProgram shader,
            ^///?} else
            EffectInstance shader,
            RenderTarget input,
            RenderTarget output,
            float strength
    ) {
        boolean additive = shader == UPSAMPLE_ADDITIVE;
        input.setFilterMode(GL11.GL_LINEAR);
        output.bindWrite(true);
        RenderSystem.disableDepthTest();
        //? if >=1.21.4 {
        /^setAdditive(additive);
        CompiledShaderProgram program = RenderSystem.setShader(shader);
        if (program == null) return;
        program.bindSampler("InSampler", input.getColorTextureId());
        if (additive) program.safeGetUniform("Strength").set(strength);
        BufferUploader.drawWithShader(fullscreenQuad());
        ^///?} else {
        shader.setSampler("InSampler", input::getColorTextureId);
        shader.safeGetUniform("InSize").set((float) input.width, (float) input.height);
        if (additive) shader.safeGetUniform("Strength").set(strength);
        shader.apply();
        setAdditive(additive);
        BufferUploader.draw(fullscreenQuad());
        shader.clear();
        //?}
    }

    private static void setAdditive(boolean additive) {
        if (additive) {
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
        } else {
            RenderSystem.disableBlend();
        }
    }

    private static MeshData fullscreenQuad() {
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        builder.addVertex(0f, 0f, 0f);
        builder.addVertex(1f, 0f, 0f);
        builder.addVertex(1f, 1f, 0f);
        builder.addVertex(0f, 1f, 0f);
        return builder.buildOrThrow();
    }
    *///?}

    //? if >=1.21.8 {
    private static GpuBuffer writeStrength(float strength) {
        if (strengthBuffer == null) {
            strengthBuffer = new MappableRingBuffer(() -> "OverflowParticles glow config", GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_MAP_WRITE, 16);
        }
        strengthBuffer.rotate();
        GpuBuffer buffer = strengthBuffer.currentBuffer();
        //? if >=26.2 {
        try (var view = buffer.map(false, true)) {
        //?} else
        //try (var view = RenderSystem.getDevice().createCommandEncoder().mapBuffer(buffer, false, true)) {
            Std140Builder.intoBuffer(view.data()).putFloat(strength);
        }
        return buffer;
    }
    //?}

    //? if >=1.21.5 {
    private static void blit(RenderPipeline pipeline, RenderTarget input, RenderTarget output, float strength) {
        boolean applyStrength = pipeline == UPSAMPLE_ADDITIVE;
        //? if >=1.21.8
        GpuBuffer glowConfig = applyStrength ? writeStrength(strength) : null;
        //? if <1.21.11
        //input.setFilterMode(FilterMode.LINEAR);
        try (RenderPass renderPass = renderPass("Particle glow blur", output, null)) {
            setPipeline(renderPass, pipeline);
            //? if >=1.21.8
            RenderSystem.bindDefaultUniforms(renderPass);
            //? if >=26.3 {
            renderPass.setUniform("InSampler", input.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            //?} elif >=1.21.11 {
            /*renderPass.bindTexture("InSampler", input.getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            *///?} elif >=1.21.8 {
            /*renderPass.bindSampler("InSampler", input.getColorTextureView());
            *///?} else
            //renderPass.bindSampler("InSampler", input.getColorTexture());
            //? if >=1.21.8 {
            if (glowConfig != null) renderPass.setUniform("GlowConfig", glowConfig);
            //?} else
            //if (applyStrength) renderPass.setUniform("Strength", strength);
            drawFullscreen(renderPass);
        }
    }

    private static void drawFullscreen(RenderPass renderPass) {
        //? if >=26.2 {
        renderPass.draw(3, 1, 0, 0);
        //?} elif >=1.21.10 {
        /*renderPass.draw(0, 3);
        *///?} else {
        /*RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        renderPass.setVertexBuffer(0, RenderSystem.getQuadVertexBuffer());
        renderPass.setIndexBuffer(indices.getBuffer(6), indices.type());
        *///?}
        //? if >=1.21.8 && <1.21.10 {
        /*renderPass.drawIndexed(0, 0, 6, 1);
        *///?} elif <1.21.8 {
        /*renderPass.drawIndexed(0, 6);
        *///?}
    }

    private static RenderPass renderPass(String label, RenderTarget color, RenderTarget depth) {
        //? if >=1.21.8 {
        return RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> label,
                color.getColorTextureView(),
                //? if >=26.2 {
                Optional.empty(),
                //?} else
                //OptionalInt.empty(),
                depth == null ? null : depth.getDepthTextureView(),
                OptionalDouble.empty()
        );
        //?} else {
        /*return RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                color.getColorTexture(), OptionalInt.empty(), depth == null ? null : depth.getDepthTexture(), OptionalDouble.empty()
        );
        *///?}
    }

    private static void setPipeline(RenderPass renderPass, RenderPipeline pipeline) {
        //? if >=26.3 {
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
        //?} else
        //renderPass.setPipeline(pipeline);
    }
    //?}
}
//?} else {
/*import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.render.Effect;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.BufferUploader;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import org.lwjgl.opengl.GL11;
import org.polyfrost.overflowparticles.client.config.OverflowParticlesConfig;

public final class ParticleGlow {
    private static final Identifier PARTICLES = new Identifier("textures/particle/particles.png");
    private static final BufferBuilder[] builders = new BufferBuilder[6];
    private static final boolean[] building = new boolean[6];
    private static final BufferUploader uploader = new BufferUploader();
    private static final List<RenderTarget> levels = new ArrayList<>();
    private static Effect downsample;
    private static Effect upsample;
    private static Effect upsampleAdditive;
    private static boolean hasSource;

    private ParticleGlow() {
    }

    public static boolean isEnabled() {
        return OverflowParticlesConfig.getModEnabled() && OverflowParticlesConfig.getParticleGlow() && GLX.useFbo() && GLX.usePostProcess;
    }

    public static void collect(Particle particle, Entity camera, float tickDelta, float dx, float dy, float dz, float forwards, float sideways) {
        int atlas = particle.getAtlasType();
        if (atlas > 2) return;
        int index = atlas * 2 + (particle.getAlpha() != 1.0F ? 0 : 1);
        if (builders[index] == null) builders[index] = new BufferBuilder(262144);
        if (!building[index]) {
            builders[index].begin(GL11.GL_QUADS, DefaultVertexFormat.PARTICLE);
            building[index] = true;
        }
        particle.render(builders[index], camera, tickDelta, dx, dy, dz, forwards, sideways);
        hasSource = true;
    }

    private static void clearSource() {
        for (int i = 0; i < builders.length; i++) {
            if (!building[i]) continue;
            builders[i].end();
            builders[i].clear();
            building[i] = false;
        }
        hasSource = false;
    }

    public static void render() {
        if (!isEnabled() || !hasSource) {
            clearSource();
            return;
        }

        loadEffects();
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget main = minecraft.getRenderTarget();
        int passes = OverflowParticlesConfig.getGlowPasses();
        int count = 1;
        while (count <= passes && (main.width >> count > 1 || main.height >> count > 1)) count++;
        for (int i = 0; i < count; i++) {
            int width = Math.max(1, main.width >> i);
            int height = Math.max(1, main.height >> i);
            if (i == levels.size()) {
                levels.add(new RenderTarget(width, height, false));
            } else if (levels.get(i).width != width || levels.get(i).height != height) {
                levels.get(i).resize(width, height);
            }
        }

        drawSource(minecraft, levels.get(0), main);

        GlStateManager.disableDepthTest();
        GlStateManager.depthMask(false);
        GlStateManager.disableAlphaTest();
        float strength = OverflowParticlesConfig.getGlowStrength();
        for (int i = 1; i < count; i++) {
            blit(downsample, levels.get(i - 1), levels.get(i), strength);
        }
        for (int i = count - 2; i > 0; i--) {
            blit(upsample, levels.get(i + 1), levels.get(i), strength);
        }
        blit(upsampleAdditive, levels.get(Math.min(1, count - 1)), main, strength);

        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
        GlStateManager.depthMask(true);
        GlStateManager.enableDepthTest();
        GlStateManager.disableBlend();
        main.bindWrite(true);
    }

    private static void drawSource(Minecraft minecraft, RenderTarget glow, RenderTarget main) {
        glow.bindWrite(true);
        GLX.framebufferRenderbuffer(GLX.GL_FRAMEBUFFER, GLX.GL_DEPTH_ATTACHMENT, GLX.GL_RENDERBUFFER, main.depthBufferId);
        glow.setClearColor(0f, 0f, 0f, 0f);
        glow.clear();
        glow.bindWrite(true);

        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.alphaFunc(GL11.GL_GREATER, 0.003921569F);
        GlStateManager.color4f(1f, 1f, 1f, 1f);
        for (int i = 0; i < builders.length; i++) {
            if (!building[i]) continue;
            building[i] = false;
            GlStateManager.depthMask(i % 2 == 1);
            minecraft.getTextureManager().bind(i / 2 == 1 ? TextureAtlas.BLOCKS_LOCATION : PARTICLES);
            builders[i].end();
            uploader.end(builders[i]);
        }
        hasSource = false;
    }

    private static void blit(Effect effect, RenderTarget input, RenderTarget output, float strength) {
        boolean additive = effect == upsampleAdditive;
        input.setFilterMode(GL11.GL_LINEAR);
        output.bindWrite(true);
        effect.setSampler("InSampler", input);
        effect.safeGetUniform("InSize").set((float) input.width, (float) input.height);
        if (additive) effect.safeGetUniform("Strength").set(strength);
        effect.apply();
        if (additive) {
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE);
        } else {
            GlStateManager.disableBlend();
        }
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.getBuffer();
        builder.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION);
        builder.vertex(0.0, 0.0, 0.0).nextVertex();
        builder.vertex(1.0, 0.0, 0.0).nextVertex();
        builder.vertex(1.0, 1.0, 0.0).nextVertex();
        builder.vertex(0.0, 1.0, 0.0).nextVertex();
        tesselator.end();
        effect.clear();
    }

    private static void loadEffects() {
        if (downsample != null) return;
        ResourceManager resources = Minecraft.getInstance().getResourceManager();
        ResourceManager provider = new ResourceManager() {
            @Override
            public Set<String> getNamespaces() {
                return resources.getNamespaces();
            }

            @Override
            public Resource getResource(Identifier location) throws IOException {
                return resources.getResource(remap(location));
            }

            @Override
            public List<Resource> getResources(Identifier location) throws IOException {
                return resources.getResources(remap(location));
            }
        };
        try {
            downsample = new Effect(provider, "legacy_kawase_down");
            upsample = new Effect(provider, "legacy_kawase_up");
            upsampleAdditive = new Effect(provider, "legacy_kawase_up");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Identifier remap(Identifier location) {
        return new Identifier("overflowparticles", location.getPath().replace("shaders/program/", "shaders/post/"));
    }
}
*///?}
