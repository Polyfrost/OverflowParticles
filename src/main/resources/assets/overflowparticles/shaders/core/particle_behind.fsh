#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:fog.glsl>
#include <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

#ifdef DEPTH_BOUNDS_ATTACHMENT
layout (input_attachment_index = 0) uniform subpassInput DepthBoundsSampler;
#define DEPTH_BOUNDS subpassLoad(DepthBoundsSampler)
#else
uniform sampler2D DepthBoundsSampler;
#define DEPTH_BOUNDS texelFetch(DepthBoundsSampler, ivec2(gl_FragCoord.xy), 0)
#endif

layout(location = 0) in float sphericalVertexDistance;
layout(location = 1) in float cylindricalVertexDistance;
layout(location = 2) in vec2 texCoord0;
layout(location = 3) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
    if (color.a < 0.1 || gl_FragCoord.z >= DEPTH_BOUNDS.b) {
        discard;
    }
    fragColor = apply_fog(color, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
    #ifdef POLYFROST_BLEND_NEUTRAL
    fragColor.rgb = mix(vec3(POLYFROST_BLEND_NEUTRAL), fragColor.rgb, fragColor.a);
    #endif
}
