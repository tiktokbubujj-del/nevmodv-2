#version 150
uniform sampler2D Sampler0;
uniform float Saturation;
in vec2 uv;
out vec4 fragColor;
void main() {
    vec3 c = texture(Sampler0, uv).rgb;
    float gray = dot(c, vec3(0.299, 0.587, 0.114));
    fragColor = vec4(clamp(mix(vec3(gray), c, Saturation), 0.0, 1.0), 1.0);
}
