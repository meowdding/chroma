layout(std140) uniform MeowddingChromaUniform {
    int systemtime;
};

const vec4 colors[] = COLORS;
const vec2 direction = DIRECTION;
const float speed = SPEED;
const float width = WIDTH;

vec4 SMOOTHY(float x) {
    x *= colors.length();
    return mix(
        colors[int(x)],
        colors[int(mod(int(x) + 1, colors.length()))],
        smoothstep(0.0, 1.0, fract(x))
    );
}

vec4 calculate_gradient_color(vec2 coords) {
    float position = dot(coords, direction) / (500.0 * width);
    float scroll = systemtime * speed * 0.075 / 500.0;
    vec3 smoothy = SMOOTHY(fract(position + scroll)).rgb;
    return vec4(smoothy, 1.0);
}
