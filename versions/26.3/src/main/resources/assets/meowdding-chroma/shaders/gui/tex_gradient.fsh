#version 330
#extension GL_ARB_separate_shader_objects : require

#include <meowdding-chroma:smoothy.glsl>

#include <minecraft:globals.glsl>
#include <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

layout(location = 0) in vec2 texCoord0;
layout(location = 1) in vec4 vertexColor;

layout(location = 0) out vec4 fragColor;

void main() {
    #ifdef IS_GRAYSCALE
    vec4 texColor = texture(Sampler0, texCoord0).rrrr;
    #else
    vec4 texColor = texture(Sampler0, texCoord0);
    #endif

    if (texColor.a < 0.1) {
        discard;
    }

    vec4 color = texColor * vertexColor * ColorModulator;

    if (length(color.rgb) != 0.0) {
        color = calculate_gradient_color(gl_FragCoord.xy) * color;
    }

    fragColor = color;
}
