#version 330

#moj_import <meowdding-chroma:smoothy.glsl>

#moj_import <minecraft:globals.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    #ifdef GRAYSCALE
    vec4 texColor = texture(Sampler0, texCoord0).rrrr;
    #else
    vec4 texColor = texture(Sampler0, texCoord0);
    #endif

    if (texColor.a < 0.1) {
        discard;
    }

    vec4 color = texColor * vertexColor * ColorModulator;

    vec4 finalColor = color;

    if (length(color.rgb) != 0.0) {
        color = calculate_gradient_color(gl_FragCoord.xy) * color;
    }

    fragColor = color;
}
