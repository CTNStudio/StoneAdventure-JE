#version 150

uniform vec4 ColorModulator;

in vec2 screenUV;

out vec4 fragColor;

void main() {
    // ColorModulator.x = 强度，ColorModulator.y = 中心清晰半径（>1.4 时完全不遮）
    float strength = ColorModulator.x;
    float inner = ColorModulator.y;

    float r = length(screenUV);
    float v = clamp((r - inner) / max(1.0e-4, 1.4142 - inner), 0.0, 1.0);
    v = v * v * (3.0 - 2.0 * v);

    float alpha = v * strength;
    if (alpha < 0.002) {
        discard;
    }
    // 偏冷的黑，接近原版失明压暗的感觉
    fragColor = vec4(0.01, 0.015, 0.012, alpha);
}
