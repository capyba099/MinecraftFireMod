#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform sampler2D Sampler2;

uniform vec4 ColorModulator;
uniform float GameTime;
uniform float FireIntensity;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in vec4 vertexColor;
in vec2 texCoord0;
in vec2 texCoord2;
in float vertexDistance;

out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    float a = hash(i);
    float b = hash(i + vec2(1.0, 0.0));
    float c = hash(i + vec2(0.0, 1.0));
    float d = hash(i + vec2(1.0, 1.0));
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(a, b, u.x) + (c - a) * u.y * (1.0 - u.x) + (d - b) * u.x * u.y;
}

void main() {
    vec2 uv = texCoord0;
    float t = GameTime * 0.05;
    vec2 distort = vec2(
        noise(uv * 6.0 + vec2(t, 0.0)) - 0.5,
        noise(uv * 8.0 + vec2(0.0, t * 1.3)) - 0.5
    ) * 0.035;

    vec4 tex = texture(Sampler0, uv + distort);
    float flicker = 0.85 + 0.15 * sin(t * 8.0 + uv.y * 12.0);
    float heat = smoothstep(0.05, 0.95, uv.y + noise(uv * 4.0 + t) * 0.15);

    vec3 hotCore = mix(vec3(1.0, 0.25, 0.0), vec3(1.0, 0.95, 0.35), heat);
    vec3 color = tex.rgb * hotCore * flicker * FireIntensity;
    float alpha = tex.a * vertexColor.a * (0.65 + heat * 0.35);

    vec4 finalColor = vec4(color, alpha) * ColorModulator * vertexColor;
    if (finalColor.a < 0.03) {
        discard;
    }

    float dist = length(vec2(0.5) - uv);
    finalColor.rgb += vec3(0.15, 0.05, 0.0) * (1.0 - dist) * heat;

    fragColor = linear_fog(finalColor, vertexDistance, FogStart, FogEnd, FogColor);
}
