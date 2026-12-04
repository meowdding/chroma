#version 150

#moj_import <meowdding-chroma:smoothy.glsl>

#moj_import <minecraft:globals.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

in vec4 vertexColor;
out vec4 fragColor;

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
