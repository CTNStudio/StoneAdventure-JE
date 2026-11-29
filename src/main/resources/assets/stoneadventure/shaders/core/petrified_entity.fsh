#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in float vertexDistance;
in vec4 vertexColor;
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0);
    if (color.a < 0.1) {
        discard;
    }

    // 使用生物原本的贴图、模型光照和受击 overlay，只改变颜色表现
    color *= vertexColor * ColorModulator;
    color.rgb = mix(overlayColor.rgb, color.rgb, overlayColor.a);

    // 去色后压暗部、封顶更低的亮度，得到中性的石灰色而不是发白
    float luminance = dot(color.rgb, vec3(0.299, 0.587, 0.114));
    float stone = clamp(luminance * 0.50 + 0.31, 0.32, 0.66);
    vec3 stoneColor = vec3(stone * 1.005, stone * 1.002, stone * 0.985);
    color.rgb = mix(color.rgb, stoneColor, 0.94);

    color *= lightMapColor;
    fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}
