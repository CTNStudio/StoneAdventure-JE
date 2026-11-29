#version 150

in vec3 Position;

out vec2 screenUV;

void main() {
    // 直接铺满 NDC，和窗口/缩放无关，不会出现盖不满屏幕的情况
    gl_Position = vec4(Position.xy, 0.0, 1.0);
    screenUV = Position.xy;
}
