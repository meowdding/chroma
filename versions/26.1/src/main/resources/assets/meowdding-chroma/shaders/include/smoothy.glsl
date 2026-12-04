#moj_import <minecraft:globals.glsl>

const vec4 colors[] = COLORS;
const vec2 direction = DIRECTION;
const float speed = SPEED;

vec4 SMOOTHY(float x) {
    x *= (colors.length());
    return mix(colors[int(x)], colors[int(mod(int(x) + 1, colors.length()))], smoothstep(0.0, 1.0, fract(x)));
}

vec4 calculate_gradient_color(vec2 coords) {
    vec3 smoothy = SMOOTHY(float(int(length(coords + (direction * GameTime * 24000 * speed) * 2)) % 500) / 500.0).rgb;
    return vec4(smoothy, 1);
}
