#version 330
#extension GL_ARB_separate_shader_objects : require

#include <meowdding-chroma:smoothy.glsl>

#include <minecraft:globals.glsl>
#include <minecraft:dynamictransforms.glsl>

const vec2 direction = DIRECTION;
const float speed = SPEED;

layout(location = 0) in vec4 vertexColor;
layout(location = 0) out vec4 fragColor;

void main() {
    if (vertexColor.a < 0.1) {
        discard;
    }

    vec4 color = vertexColor * ColorModulator;

    if (length(color.rgb) != 0.0) {
        vec2 coords = gl_FragCoord.xy;
        color = vec4(SMOOTHY(float(int(length(coords + (direction * GameTime * 24000 * speed) * 2)) % 500) / 500.0).rgb, 1) * color;
    }

    fragColor = color;
}
