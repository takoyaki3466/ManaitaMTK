#version 150

// ManaitaMTK: ManaitaGodSword の時間停止演出
//  0.00-0.55s 白い閃光 + 色が反転したドームが画面中心から広がる(境界はゆがみ、色がずれる)
//  0.55-0.95s 反転ドームが中心へ縮み、通り過ぎた後は冷たい白黒で止まる
//  0.95s-     止まった世界(白黒・周辺減光)
//  終了0.6s前- 色が中心から波のように戻る
//  雷(BoltsSampler)は最後に加算するので、色を保つ

uniform sampler2D DiffuseSampler;
uniform sampler2D BoltsSampler;

uniform vec2 OutSize;
uniform float Elapsed;
uniform float Duration;

in vec2 texCoord;

out vec4 fragColor;

const float EXPAND_END = 0.55;
const float SHRINK_END = 0.95;
const float RESUME_TIME = 0.6;
const float MAX_RADIUS = 1.35;

vec3 stoppedColor(vec3 c) {
    float gray = dot(c, vec3(0.299, 0.587, 0.114));
    // ほんの少し青みがかった、冷たい白黒
    return vec3(gray) * vec3(0.93, 0.97, 1.07);
}

void main() {
    float t = Elapsed;
    float aspect = OutSize.x / max(OutSize.y, 1.0);
    vec2 centered = (texCoord - 0.5) * vec2(aspect, 1.0);
    float dist = length(centered);
    vec2 dir = dist > 0.0001 ? centered / dist : vec2(0.0);

    // ドームの半径
    float expand = clamp(t / EXPAND_END, 0.0, 1.0);
    float radiusOut = pow(expand, 0.6) * MAX_RADIUS;
    float shrink = clamp((t - EXPAND_END) / (SHRINK_END - EXPAND_END), 0.0, 1.0);
    float radiusIn = (1.0 - shrink * shrink) * MAX_RADIUS;
    float ringRadius = t < EXPAND_END ? radiusOut : radiusIn;

    // ドームの境界: 外向きのゆがみと色ずれ
    float ring = t < SHRINK_END ? exp(-pow((dist - ringRadius) * 14.0, 2.0)) : 0.0;
    vec2 offset = dir * ring * 0.025 / vec2(aspect, 1.0);
    vec3 base;
    base.r = texture(DiffuseSampler, texCoord + offset * 1.7).r;
    base.g = texture(DiffuseSampler, texCoord + offset).g;
    base.b = texture(DiffuseSampler, texCoord + offset * 0.3).b;

    vec3 inverted = vec3(1.0) - base;
    inverted = mix(inverted, inverted * vec3(0.8, 1.05, 0.9), 0.5);

    vec3 stopped = stoppedColor(base);
    float vignette = smoothstep(1.15, 0.3, dist);
    stopped *= mix(0.5, 1.0, vignette);

    vec3 color;
    if (t < EXPAND_END) {
        color = dist < radiusOut ? inverted : base;
    } else if (t < SHRINK_END) {
        color = dist < radiusIn ? inverted : stopped;
    } else {
        color = stopped;
    }

    // 発動の瞬間の白い閃光
    float flash = 1.0 - smoothstep(0.0, 0.12, t);
    color = mix(color, vec3(1.0), flash * 0.85);

    // 色が中心から戻る
    float resume = clamp((t - (Duration - RESUME_TIME)) / RESUME_TIME, 0.0, 1.0);
    if (resume > 0.0) {
        float resumeRadius = resume * (MAX_RADIUS + 0.2);
        float back = 1.0 - smoothstep(resumeRadius - 0.18, resumeRadius, dist);
        float edge = exp(-pow((dist - resumeRadius) * 16.0, 2.0)) * (1.0 - resume);
        color = mix(color, base, back) + vec3(edge * 0.35);
    }

    // ドームの境界を光らせる
    color += vec3(ring * 0.55);

    // 雷は白黒の影響を受けない
    vec3 bolts = texture(BoltsSampler, texCoord).rgb;
    fragColor = vec4(color + bolts, 1.0);
}
