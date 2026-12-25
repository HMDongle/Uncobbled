package holdmydongle.uncobbled;

import org.joml.Vector3f;

/** Colour maths shared by the skin baker. Pixels are ARGB ints. No Minecraft classes, so it can be tested alone. */
public final class Pixels {
    public final int width, height;
    public final int[] argb;

    public Pixels(int width, int height, int[] argb) {
        this.width = width; this.height = height; this.argb = argb;
    }

    /** One matched colour area: centre in weighted Lab, luminance range, and the Callisto colour ramp it takes. */
    public record Region(float l, float a, float b, float low, float high, int source) {}
    public record Source(int[] ramp, float glow) {}
    public record Result(int[] colour, int[] emission, int[] overlay, boolean glows) {}

    private int at(int x, int y, int w, int h) { return argb[y * height / h * width + x * width / w]; }

    /** RareCandy's layered and masked colour methods, evaluated once per texel. */
    public static Pixels compose(int method, Pixels diffuse, Pixels layer, Pixels mask, Vector3f[] base, Vector3f[] glow, float[] strength) {
        if (method == 0) return diffuse;
        // The masks can be sharper than the base texture, so work at the largest size.
        int w = diffuse.width, h = diffuse.height;
        for (Pixels p : new Pixels[] {method == 1 ? layer : null, mask}) if (p != null) { w = Math.max(w, p.width); h = Math.max(h, p.height); }
        int[] out = new int[w * h];
        float[] c = new float[3], r = new float[3], m = new float[5];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int d = diffuse.at(x, y, w, h);
            for (int i = 0; i < 3; i++) r[i] = c[i] = (d >> (16 - 8 * i) & 255) / 255f;
            float k = mask == null ? 0 : (mask.at(x, y, w, h) >> 16 & 255) / 255f;
            if (method == 2) {
                for (int i = 0; i < 3; i++) r[i] += (c[i] * base[0].get(i) - r[i]) * k;
            } else {
                int l = layer == null ? 0 : layer.at(x, y, w, h);
                m[0] = twice(l >> 16); m[1] = twice(l >> 8); m[2] = twice(l); m[3] = twice(l >>> 24); m[4] = Math.min(1, k * 2);
                for (int j = 0; j < 5; j++) for (int i = 0; i < 3; i++) r[i] += (c[i] * base[j].get(i) - r[i]) * m[j];
                for (int j = 0; j < 5; j++) for (int i = 0; i < 3; i++) {
                    float from = j < 4 ? r[i] : 0;
                    r[i] += (from + (glow[j].get(i) - from) * strength[j] - r[i]) * m[j];
                }
            }
            out[y * w + x] = d & 0xFF000000 | pack(r[0], r[1], r[2]);
        }
        return new Pixels(w, h, out);
    }

    private static float twice(int v) { return Math.min(1, (v & 255) / 127.5f); }

    /** Repaints each matched area with Callisto's colours, following the original shading. */
    public Result repaint(Region[] regions, Source[] sources) {
        int n = argb.length;
        int[] colour = new int[n], emission = new int[n], overlay = new int[n];
        boolean glows = false;
        float[] lab = new float[3], d = new float[regions.length];
        int lastIn = 0, lastOut = 0, lastGlow = 0;
        boolean have = false;
        for (int i = 0; i < n; i++) {
            int in = argb[i];
            if (!have || (in & 0xFFFFFF) != (lastIn & 0xFFFFFF)) {
                float r = (in >> 16 & 255) / 255f, g = (in >> 8 & 255) / 255f, b = (in & 255) / 255f;
                float light = r * .299f + g * .587f + b * .114f;
                toLab(r, g, b, lab);
                float best = Float.MAX_VALUE;
                for (int k = 0; k < d.length; k++) {
                    float x = lab[0] * .6f - regions[k].l, y = lab[1] - regions[k].a, z = lab[2] - regions[k].b;
                    d[k] = x * x + y * y + z * z;
                    best = Math.min(best, d[k]);
                }
                float total = 0, or = 0, og = 0, ob = 0, shine = 0;
                for (int k = 0; k < d.length; k++) {
                    if (d[k] - best > 360) continue;
                    float w = (float) Math.exp((best - d[k]) / 40);
                    total += w;
                    Region q = regions[k];
                    if (q.source < 0) { or += w * r; og += w * g; ob += w * b; continue; }
                    Source s = sources[q.source];
                    float p = Math.max(0, Math.min(1, (light - q.low) / Math.max(1e-4f, q.high - q.low))) * 8;
                    int at = Math.min(7, (int) p);
                    float f = p - at;
                    at *= 3;
                    or += w * (s.ramp[at] + (s.ramp[at + 3] - s.ramp[at]) * f) / 255;
                    og += w * (s.ramp[at + 1] + (s.ramp[at + 4] - s.ramp[at + 1]) * f) / 255;
                    ob += w * (s.ramp[at + 2] + (s.ramp[at + 5] - s.ramp[at + 2]) * f) / 255;
                    shine += w * s.glow;
                }
                lastOut = pack(or / total, og / total, ob / total);
                lastGlow = Math.round(Math.max(0, Math.min(1, shine / total)) * 255);
                lastIn = in;
                have = true;
            }
            int alpha = in >>> 24;
            colour[i] = alpha << 24 | lastOut;
            emission[i] = 0xFF000000 | lastGlow * 0x010101;
            overlay[i] = lastGlow * alpha / 255 << 24 | lastOut;
            glows |= lastGlow > 6;
        }
        return new Result(colour, emission, overlay, glows);
    }

    /** Adds the model's own glow map. Either argument may be missing. */
    public Result withEmission(Result painted, Pixels own) {
        int n = argb.length;
        int[] colour = painted == null ? argb : painted.colour, emission = new int[n], overlay = new int[n];
        boolean glows = false;
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            int i = y * width + x;
            int s = Math.max(painted == null ? 0 : painted.emission[i] & 255, own == null ? 0 : own.at(x, y, width, height) >> 16 & 255);
            emission[i] = 0xFF000000 | s * 0x010101;
            overlay[i] = s * (colour[i] >>> 24) / 255 << 24 | colour[i] & 0xFFFFFF;
            glows |= s > 6;
        }
        return new Result(colour, emission, overlay, glows);
    }

    /** The eyes of an Alpha: every shade turns into a glowing red, dark ones deep and bright ones hot. */
    public Result red() {
        int n = argb.length;
        int[] colour = new int[n], emission = new int[n], overlay = new int[n];
        for (int i = 0; i < n; i++) {
            int in = argb[i];
            float v = Math.max(in >> 16 & 255, Math.max(in >> 8 & 255, in & 255)) / 255f, hot = v * v * v;
            int rgb = pack(.34f + .66f * (float) Math.pow(v, .7), .015f + .3f * hot, .02f + .2f * hot), s = Math.round(150 + 105 * v);
            colour[i] = in & 0xFF000000 | rgb;
            emission[i] = 0xFF000000 | s * 0x010101;
            overlay[i] = s * (in >>> 24) / 255 << 24 | rgb;
        }
        return new Result(colour, emission, overlay, true);
    }

    /** The colour formula used by the installed 0.2.2 port. Kept for skins that were approved with it. */
    public Result legacy(float[][] anchors, boolean bodyOnly) {
        int n = argb.length;
        int[] colour = new int[n], emission = new int[n], overlay = new int[n];
        boolean glows = false;
        for (int i = 0; i < n; i++) {
            int in = argb[i];
            float r = (in >> 16 & 255) / 255f, g = (in >> 8 & 255) / 255f, b = (in & 255) / 255f, shine = 0;
            float[] o = new float[3];
            if (bodyOnly) {
                float v = Math.max(0, Math.min(1.15f, (r * .299f + g * .587f + b * .114f) * 1.45f));
                for (int c = 0; c < 3; c++) o[c] = anchors[0][3 + c] * v;
            } else {
                float total = 0;
                for (float[] a : anchors) {
                    float x = r - a[0], y = g - a[1], z = b - a[2], q = x * x + y * y + z * z + .018f, w = 1 / (q * q);
                    float shade = x * .299f + y * .587f + z * .114f;
                    for (int c = 0; c < 3; c++) o[c] += Math.max(0, Math.min(1, a[3 + c] + shade)) * w;
                    shine += a[6] * w;
                    total += w;
                }
                for (int c = 0; c < 3; c++) o[c] /= total;
                shine /= total;
            }
            int s = Math.round(Math.max(0, Math.min(1, shine)) * 255), rgb = pack(o[0], o[1], o[2]);
            colour[i] = in & 0xFF000000 | rgb;
            emission[i] = 0xFF000000 | s * 0x010101;
            overlay[i] = s * (in >>> 24) / 255 << 24 | rgb;
            glows |= s > 6;
        }
        return new Result(colour, emission, overlay, glows);
    }

    private static int pack(float r, float g, float b) { return channel(r) << 16 | channel(g) << 8 | channel(b); }
    private static int channel(float v) { return Math.round(Math.max(0, Math.min(1, v)) * 255); }

    private static float linear(float c) { return c > .04045f ? (float) Math.pow((c + .055) / 1.055, 2.4) : c / 12.92f; }
    private static float root(float v) { return v > .008856f ? (float) Math.cbrt(v) : 7.787f * v + 16f / 116; }

    static void toLab(float r, float g, float b, float[] out) {
        r = linear(r); g = linear(g); b = linear(b);
        float x = root((r * .4124f + g * .3576f + b * .1805f) / .9505f);
        float y = root(r * .2126f + g * .7152f + b * .0722f);
        float z = root((r * .0193f + g * .1192f + b * .9505f) / 1.089f);
        out[0] = 116 * y - 16; out[1] = 500 * (x - y); out[2] = 200 * (y - z);
    }
}
