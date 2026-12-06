//? if >1.8.9 {
#version 150

in vec4 Position;

out vec2 texCoord;
//?} else {
/*#version 120

#define Position gl_Vertex

varying vec2 texCoord;
*///?}

void main() {
    gl_Position = vec4(Position.xy * 2.0 - 1.0, 0.0, 1.0);
    texCoord = Position.xy;
}
