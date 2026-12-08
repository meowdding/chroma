#version 330
#extension GL_ARB_separate_shader_objects : require

#include <meowdding-chroma:smoothy.glsl>

#include <minecraft:globals.glsl>
#include <minecraft:dynamictransforms.glsl>

layout(location = 0) in vec4 vertexColor;
layout(location = 0) out vec4 fragColor;

void main() {
    if (vertexColor.a < 0.1) {
        discard;
    }

    vec4 color = vertexColor * ColorModulator;

    if (length(color.rgb) != 0.0) {
        color = calculate_gradient_color(gl_FragCoord.xy) * color;
    }

    fragColor = color;
}
