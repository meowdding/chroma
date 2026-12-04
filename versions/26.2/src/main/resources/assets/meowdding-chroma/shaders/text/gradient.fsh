#version 330

#moj_import <meowdding-chroma:smoothy.glsl>

#if !defined(IS_GUI) && !defined(IS_SEE_THROUGH)
#moj_import <minecraft:fog.glsl>
#endif

#moj_import <minecraft:globals.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;

#if !defined(IS_GUI) && !defined(IS_SEE_THROUGH)
in float sphericalVertexDistance;
in float cylindricalVertexDistance;
#endif

in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    #ifdef IS_GRAYSCALE
    vec4 texColor = texture(Sampler0, texCoord0).rrrr;
    #else
    vec4 texColor = texture(Sampler0, texCoord0);
    #endif

    if (texColor.a < 0.1) {
        discard;
    }


    #ifdef IS_SEE_THROUGH
    vec4 color = texColor * vertexColor;
    #else
    vec4 color = texColor * vertexColor * ColorModulator;
    #endif


    vec4 finalColor = color;

    if (length(finalColor.rgb) != 0.0) {
        finalColor = calculate_gradient_color(gl_FragCoord.xy) * vertexColor;
    }

    #ifdef IS_SEE_THROUGH
    fragColor = finalColor * ColorModulator;
    #elif defined(IS_GUI)
    fragColor = finalColor;
    #else
    fragColor = apply_fog(finalColor, sphericalVertexDistance, cylindricalVertexDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
    #endif
}
