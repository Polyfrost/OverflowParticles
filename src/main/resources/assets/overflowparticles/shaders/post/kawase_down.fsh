//? if >=1.21.10 {
#version 330
//?} elif >1.8.9 {
/*#version 150
*///?} else {
/*#version 120
*///?}
//? if >=26.3 {
#extension GL_ARB_separate_shader_objects : require
//?}

uniform sampler2D InSampler;

//? if >=26.3 {
layout(location = 0) in vec2 texCoord;

layout(location = 0) out vec4 fragColor;
//?} elif >1.8.9 {
/*in vec2 texCoord;

out vec4 fragColor;
*///?} else {
/*varying vec2 texCoord;

#define texture texture2D
#define fragColor gl_FragColor
*///?}
//? if <1.21.4 {
/*uniform vec2 InSize;
*///?}

void main() {
    //? if >=1.21.4 {
    vec2 halfPixel = 0.5 / vec2(textureSize(InSampler, 0));
    //?} else {
    /*vec2 halfPixel = 0.5 / InSize;
    *///?}
    vec4 sum = texture(InSampler, texCoord) * 4.0;
    sum += texture(InSampler, texCoord - halfPixel);
    sum += texture(InSampler, texCoord + halfPixel);
    sum += texture(InSampler, texCoord + vec2(halfPixel.x, -halfPixel.y));
    sum += texture(InSampler, texCoord - vec2(halfPixel.x, -halfPixel.y));
    fragColor = sum / 8.0;
}
