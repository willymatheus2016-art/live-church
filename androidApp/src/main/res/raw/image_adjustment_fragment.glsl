precision mediump float;
varying vec2 uv;
uniform sampler2D frame;
uniform float zoom;
uniform vec2 texel;
uniform vec4 tone; // brightness, contrast, saturation, temperature
uniform vec2 detail; // exposure multiplier, sharpening amount

void main() {
    vec2 sampleUv = (uv - 0.5) / zoom + 0.5;
    vec4 source = texture2D(frame, sampleUv);
    vec3 rgb = source.rgb;
    if (detail.y > 0.0) {
        vec3 neighbors = texture2D(frame, sampleUv + vec2(texel.x, 0.0)).rgb
                       + texture2D(frame, sampleUv - vec2(texel.x, 0.0)).rgb
                       + texture2D(frame, sampleUv + vec2(0.0, texel.y)).rgb
                       + texture2D(frame, sampleUv - vec2(0.0, texel.y)).rgb;
        rgb += detail.y * (rgb - neighbors * 0.25);
    }
    rgb = rgb * detail.x + tone.x;
    rgb += vec3(tone.w, 0.0, -tone.w);
    rgb = (rgb - 0.5) * tone.y + 0.5;
    float luma = dot(rgb, vec3(0.2126, 0.7152, 0.0722));
    gl_FragColor = vec4(clamp(mix(vec3(luma), rgb, tone.z), 0.0, 1.0), source.a);
}
