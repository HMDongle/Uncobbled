package holdmydongle.uncobbled;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import static holdmydongle.uncobbled.Aura.*;

/** What surrounds an Exalted Pokemon: a few small, lifelike things that come off its body. Legendaries each have their own. */
final class Motes {
    static final float PI = (float) Math.PI;
    static final Vector3f P = new Vector3f(), L = new Vector3f();
    static final Quaternionf Q = new Quaternionf();
    static PokemonEntity who;
    /** The measure for everything small. */
    static float unit;

    private Motes() {}

    static void draw(PokemonEntity e) {
        who = e;
        unit = .026f + .026f * Math.min(5.5f, h);
        if (legend(e.getExposedSpecies().getResourceIdentifier().method_12832())) return;
        nature(Exalted.element(e));
        climb(main);
    }

    // ---- small things. k is their size, way their direction.

    /** A grain of light with a faint halo. */
    static void mote(float x, float y, float z, float k, int rgb) {
        lamp = FULL;
        k *= 1.5f;
        sprite(clear, MOTE, x, y, z, k, k, 0, cover(mix(rgb, 0xFFFFFF, .22f), .95f));
        sprite(light, GLOW, x, y, z, k * 1.5f, k * 1.5f, 0, lit(rgb, .42f));
    }
    static void glint(float x, float y, float z, float k, int rgb) {
        lamp = FULL;
        sprite(clear, STAR, x, y, z, k * 2.6f, k * 2.6f, 0, cover(mix(rgb, 0xFFFFFF, .3f), .85f));
        sprite(light, STAR, x, y, z, k * 3, k * 3, 0, lit(mix(rgb, 0xFFFFFF, .4f), .8f));
    }
    static void feather(float x, float y, float z, Quaternionf way, float k, int rgb, int tip) {
        lamp = world;
        place(x, y, z, way, k);
        picture(cut, FEATHER, (u, v, o) -> { float q = u - .5f, s = v - .5f; o.set(q * 1.35f + .22f * s * s, .55f * s * s - .5f * q * q - .14f, s * 3.4f); }, 4, 8,
            (u, v, n, eye) -> matte(mix(rgb, tip, smooth(v * 1.6f - .6f)), .22f, 14, .35f, 1, n, eye));
    }
    /** Its root is at x y z. */
    static void petal(float x, float y, float z, Quaternionf way, float k, int rgb, int heart) {
        lamp = world;
        place(x, y, z, way, k);
        picture(cut, PETAL, (u, v, o) -> { float q = u - .5f; o.set(q * 1.15f, .34f * v * v + .85f * q * q * v, v * 1.25f); }, 4, 5,
            (u, v, n, eye) -> matte(mix(heart, rgb, smooth(v * 1.9f)), .12f, 10, .4f, 1, n, eye));
    }
    static void leaf(float x, float y, float z, Quaternionf way, float k, int rgb) {
        lamp = world;
        place(x, y, z, way, k);
        picture(cut, LEAF, (u, v, o) -> { float q = u - .5f, s = v - .5f; o.set(q * 1.15f, .5f * Math.abs(q) + .5f * s * s, s * 2.1f); }, 4, 6,
            (u, v, n, eye) -> matte(mix(mix(rgb, 0, .16f), rgb, v), .25f, 18, .3f, 1, n, eye));
    }
    static void flake(float x, float y, float z, Quaternionf way, float k, int rgb) {
        lamp = world;
        place(x, y, z, way, k * 1.7f);
        picture(cut, SNOW, (u, v, o) -> o.set(u - .5f, v - .5f, 0), 1, 1, (u, v, n, eye) -> matte(mix(rgb, 0xFFFFFF, .6f), .6f, 20, 0, 1, n, eye));
    }
    /** A drop of water, drawn out along its way. */
    static void drop(float x, float y, float z, Quaternionf way, float k, float longer, int deep, int pale) {
        lamp = world;
        place(x, y, z, way, k * .62f);
        plain(clear, ball(1, longer), fine(14, k), fine(10, k), true, true, (u, v, n, eye) -> water(deep, pale, n, eye));
        sprite(light, GLOW, x + k * .16f, y + k * .26f, z, k * .3f, k * .3f, 0, lit(0xFFFFFF, .5f));
    }
    static Surface ball(float wide, float tall) {
        return (u, v, o) -> { float a = u * TAU, b = .03f + v * (PI - .06f); o.set(cos(a) * sin(b) * wide, cos(b) * tall, sin(a) * sin(b) * wide); };
    }
    static float bumps(float x, float y, float z, float s) { return sin(x * 2.1f + s) * sin(y * 2.7f + s * 1.7f) + .6f * sin(z * 3.3f + s * 2.3f) * cos(x * 3.1f - s) + .35f * sin(y * 6.1f + s) * sin(z * 5.3f - x * 4.7f + s); }
    /** A piece of rock. Its cracks glow if hot is not black. */
    static void rock(float x, float y, float z, Quaternionf way, float k, float s, int rgb, int hot, float heat) {
        lamp = world;
        place(x, y, z, way, k);
        Surface f = (u, v, o) -> {
            ball(1, 1).at(u, v, o);
            // Flat broken sides between rounded edges.
            float r = 1 + .16f * bumps(o.x, o.y, o.z, s);
            for (int i = 0; i < 5; i++) { float a = s * 3 + i * 2.4f, b = sin(s * 5 + i * 1.9f), c = (float) Math.sqrt(1 - b * b), to = o.x * cos(a) * c + o.y * b + o.z * sin(a) * c; if (to > .1f) r = Math.min(r, (.74f + .1f * sin(s + i * 3)) / to); }
            o.mul(r, r * .82f, r);
        };
        int a = fine(22, k), b = fine(14, k);
        float v0 = BASALT / 4 * ROW + .002f, v1 = v0 + ROW - .004f, u0 = (s * .37f) % 1;
        net(body, f, a, b, u0, v0, u0 + 1, v1, true, true, (u, v, n, eye) -> matte(rgb, .1f, 12, .12f, 1, n, eye));
        if (hot == 0) return;
        lamp = FULL;
        net(light, f, a, b, u0, v0, u0 + 1, v1, true, true, (u, v, n, eye) -> lit(hot, heat));
        sprite(light, GLOW, x, y, z, k * 1.7f, k * 1.6f, 0, lit(hot, .2f * heat));
    }
    /** A cut stone: flat sides that flash as it turns. */
    static void gem(float x, float y, float z, Quaternionf way, float k, int rgb) { gem(x, y, z, way, k, 1, rgb); }
    /** tall stretches it. */
    static void gem(float x, float y, float z, Quaternionf way, float k, float tall, int rgb) {
        lamp = world;
        place(x, y, z, way, k);
        for (int i = 0; i < 6; i++) for (int part = 0; part < 3; part++) {
            float a0 = i * TAU / 6, a1 = a0 + TAU / 6, r0 = part == 0 ? .02f : .46f, r1 = part == 2 ? .02f : .46f, y0 = part == 0 ? 1.15f : part == 1 ? .42f : -.42f, y1 = part == 0 ? .42f : part == 1 ? -.42f : -1.15f;
            plain(clear, (u, v, o) -> { float r = r0 + (r1 - r0) * v, x0 = cos(a0) * r, z0 = sin(a0) * r; o.set(x0 + (cos(a1) * r - x0) * u, (y0 + (y1 - y0) * v) * tall, z0 + (sin(a1) * r - z0) * u); }, 1, 1, false, true,
                (u, v, n, eye) -> n.dot(eye) <= 0 ? 0 : matte(mix(rgb, 0xFFFFFF, .12f + .25f * Math.max(0, n.y)), .75f, 16, .7f, .86f, n, eye));
        }
        sprite(light, GLOW, x, y, z, k * 1.1f, k * 1.5f, 0, lit(rgb, .22f));
    }
    /** A block with soft edges and corners. */
    static Surface pillow(float a, float b, float c, float round) {
        return (u, v, o) -> { float p = u * TAU, q = .03f + v * (PI - .06f); o.set(a * soft(cos(p), round) * soft(sin(q), round), b * soft(sin(p), round) * soft(sin(q), round), c * soft(cos(q), round)); };
    }
    static float soft(float v, float e) { return Math.signum(v) * (float) Math.pow(Math.abs(v), e); }

    static void flame(float x, float y, float z, float k, int i, int rgb, int tip) {
        lamp = FULL;
        // Two pictures melt into each other, so the flame never jumps.
        float f = t * 7 + i * 1.3f, u = f - (float) Math.floor(f), lean = .16f * sin(t * 3 + i);
        for (int j = 0; j < 2; j++) {
            int cell = FLAME + Math.floorMod((int) Math.floor(f) + j, 4);
            float p = j == 0 ? 1 - u : u;
            sprite(clear, cell, x, y, z, k, k * 1.35f, lean, cover(rgb, .75f * p));
            sprite(light, cell, x, y - k * .12f, z, k * .75f, k * 1.1f, lean, lit(tip, .95f * p));
        }
        sprite(light, GLOW, x, y - k * .3f, z, k * 1.5f, k * 1.5f, 0, lit(rgb, .28f));
    }
    static void smoke(float x, float y, float z, float k, float turn, int rgb, float thick) { lamp = world; sprite(clear, PUFF, x, y, z, k, k, turn, cover(rgb, thick)); }

    /** Lightning between two places. It strikes anew several times a second. */
    static void bolt(Vector3f from, Vector3f to, float thick, int id, float k, int rgb, boolean branches) {
        lamp = FULL;
        int beat = (int) (t * 11), n = branches ? 9 : 6;
        float size = from.distance(to), wild = size * .085f;
        Vector3f[] knots = new Vector3f[n + 1];
        for (int i = 0; i <= n; i++) {
            float s = (float) i / n, off = wild * Math.min(1, 5 * s * (1 - s) + .02f);
            knots[i] = new Vector3f(from).lerp(to, s).add((hash(id + i, beat) - .5f) * 2 * off, (hash(id + i, beat + 7) - .5f) * off, (hash(id + i, beat + 13) - .5f) * 2 * off);
        }
        Path path = (s, o) -> { float q = Math.min(s * n, n - .001f); int i = (int) q; o.set(knots[i]).lerp(knots[i + 1], q - i); };
        k *= .75f + .25f * hash(id, beat + 3);
        float bright = k;
        ribbon(clear, CORE, n * 3, path, s -> thick * 2.6f * (1 - .5f * s), s -> .8f * bright, rgb, rgb);
        ribbon(light, BAND, n * 3, path, s -> thick * 4.5f * (1 - .5f * s), s -> .55f * bright, rgb, rgb);
        ribbon(light, CORE, n * 3, path, s -> thick * 2.4f * (1 - .5f * s), s -> bright, 0xFFFFFF, 0xFFFFFF);
        if (branches) for (int j = 0; j < 2; j++) {
            Vector3f start = knots[3 + j * 3], end = new Vector3f(start).add((hash(id, beat + 20 + j) - .5f) * size * .5f, -size * .16f, (hash(id, beat + 30 + j) - .5f) * size * .5f);
            bolt(start, end, thick * .5f, id + 50 + j, k * .8f, rgb, false);
        }
    }

    // ---- building blocks

    /** A place given from the Pokemon's own view: to its side, up, and behind it. */
    static Vector3f local(float side, float up, float back) { return P.set(cos(yaw) * side + sin(yaw) * back, up, sin(yaw) * side - cos(yaw) * back); }
    static Quaternionf facing() { return new Quaternionf().rotationY(-yaw); }
    static Quaternionf seen() { return new Quaternionf().rotationY((float) Math.atan2(-ox, -oz)); }

    interface Thing { void draw(int i, float x, float y, float z, Quaternionf way, float k, float age); }

    /**
     * Things that leave the body, drift and dwindle. They stay behind a little when the Pokemon moves.
     * up and out are speeds, low and high the part of the body they come from, idle the share that sits out.
     */
    static void drift(Thing thing, int set, int n, float shortest, float longest, float up, float out, float sway, float spin, float size, float low, float high, float idle) {
        float pace = .3f + .13f * h;
        for (int j = 0; j < n; j++) {
            int i = j + set * 64;
            float last = shortest + (longest - shortest) * hash(i, 1), life = t / last + hash(i, 2);
            int g = (int) Math.floor(life);
            float age = (life - g) * last;
            if (hash(i, g + 3) < idle) continue;
            float turn = hash(i, g + 10) * TAU, r = w * (.34f + .24f * hash(i, g + 11)) + out * pace * age, beat = age * 1.7f + i * 2, swing = sway * unit * 4 * sin(beat);
            float y = h * (low + (high - low) * hash(i, g + 12)) + up * pace * (.75f + .5f * hash(i, 5)) * age + sway * unit * .8f * sin(beat * 2);
            if (y < unit * .3f) continue;
            float k = unit * size * (.7f + .6f * hash(i, 4)) * smooth(age / .5f) * smooth((last - age) / .8f);
            Exalted.behind(who, age, L);
            // Falling things rock from side to side as they swing.
            Q.rotationYXZ(-turn + age * spin + i * 2, .35f + .3f * sin(beat + .8f), sway * .55f * cos(beat));
            thing.draw(i, cos(turn) * r - sin(turn) * swing + L.x * .5f, y + L.y * .5f, sin(turn) * r + cos(turn) * swing + L.z * .5f, Q, k, age);
        }
    }

    static Thing dust(int... colors) { return (i, x, y, z, way, k, age) -> mote(x, y, z, k * (.85f + .15f * sin(t * 4 + i * 2)), colors[i % colors.length]); }

    /** Now and then a few glints run up the body, one after the other. */
    static void climb(int rgb) {
        for (int i = 0; since < 1 && i < 13; i++) {
            float k = bump((since - .06f - .66f * i / 13) / .24f), turn = yaw + i * 1.05f, r = w * (.6f - .12f * i / 13);
            if (k > 0) glint(cos(turn) * r, h * (.08f + .98f * i / 13), sin(turn) * r, unit * 1.05f * k, rgb);
        }
    }

    // ---- everyone else

    /** One small thing that fits its type. */
    static void nature(String type) {
        int n = Math.round(6 + 3 * w), a = main, b = second;
        switch (type) {
            case "water" -> drift((i, x, y, z, way, k, age) -> drop(x, y, z, STILL, k, 1.12f, mix(a, 0x2F86E0, .5f), 0xF0FBFF), 0, n + 3, 2.2f, 3.8f, .32f, .05f, .5f, 0, 1, .05f, .75f, .15f);
            case "fire" -> { drift((i, x, y, z, way, k, age) -> flame(x, y, z, k, i, a, mix(b, 0xFFFFFF, .3f)), 0, n, 1.1f, 2, .5f, .03f, .3f, 0, 2.1f, .05f, .7f, .15f); drift(dust(a, b), 1, n, 1.4f, 2.6f, .7f, .08f, .7f, 0, .42f, .1f, .8f, .1f); return; }
            case "grass" -> drift((i, x, y, z, way, k, age) -> leaf(x, y, z, way, k, i % 3 == 0 ? b : a), 0, n, 3.4f, 5.2f, -.3f, .09f, 1.4f, .7f, 1.5f, .55f, 1.05f, .15f);
            case "electric" -> sparks(n, a);
            case "ice" -> drift((i, x, y, z, way, k, age) -> flake(x, y, z, way, k, a), 0, n + 3, 3.4f, 5.4f, -.24f, .07f, 1, .5f, 1.4f, .5f, 1.1f, .15f);
            case "fairy", "normal" -> drift((i, x, y, z, way, k, age) -> petal(x, y, z, way, k, i % 3 == 0 ? b : a, mix(a, 0xFFFFFF, .5f)), 0, n, 3.2f, 5, -.26f, .09f, 1.4f, .8f, 1.5f, .5f, 1.05f, .15f);
            case "flying" -> drift((i, x, y, z, way, k, age) -> feather(x, y, z, way, k, i % 3 == 0 ? b : a, mix(a, 0xFFFFFF, .4f)), 0, n, 3.6f, 5.4f, -.24f, .08f, 1.6f, .6f, 1.25f, .55f, 1.05f, .15f);
            case "steel", "dragon" -> drift((i, x, y, z, way, k, age) -> gem(x, y, z, way, k, i % 3 == 0 ? b : a), 0, n, 3, 5, .2f, .05f, .5f, .7f, .95f, .1f, .8f, .15f);
            case "rock", "ground" -> drift((i, x, y, z, way, k, age) -> rock(x, y, z, way, k, i, mix(a, 0x8A7F76, .55f), 0, 0), 0, n, 3, 5, .16f, .05f, .3f, .6f, .8f, .05f, .5f, .15f);
            case "ghost", "dark", "poison" -> drift((i, x, y, z, way, k, age) -> smoke(x, y, z, k * (1 + .4f * age), i + age * .3f, mix(a, 0x1A1522, .35f), .55f), 0, n + 3, 2.4f, 4, .4f, .05f, .8f, 0, 2, .05f, .6f, .1f);
            default -> drift((i, x, y, z, way, k, age) -> glint(x, y, z, k * (.8f + .2f * sin(t * 4 + i)), i % 3 == 0 ? b : a), 0, n, 2.2f, 3.8f, .35f, .05f, .6f, 0, .8f, .1f, .85f, .15f);
        }
        drift(dust(a, b), 1, n / 2 + 2, 1.8f, 3.4f, .25f, .05f, .5f, 0, .42f, .1f, .9f, .1f);
    }

    /** Short arcs that leap from one spot of the body to another. */
    static void sparks(int n, int rgb) {
        for (int i = 0; i < n; i++) {
            float life = t * (.75f + .4f * hash(i, 1)) + hash(i, 2);
            int g = (int) Math.floor(life);
            float u = life - g;
            if (u > .26f || hash(i, g + 3) < .25f) continue;
            float turn = hash(i, g + 10) * TAU, r = w * .6f, y = h * (.2f + .75f * hash(i, g + 11)), next = turn + .8f + .6f * hash(i, g + 12);
            bolt(new Vector3f(cos(turn) * r, y, sin(turn) * r), new Vector3f(cos(next) * r, y + h * .22f * (hash(i, g + 13) - .4f), sin(next) * r), unit * .27f, i * 40, smooth((.26f - u) * 12), rgb, false);
        }
    }

    // ---- legendaries

    static final int[] RAINBOW = {0xE8443E, 0xF58A2C, 0xF6CB3C, 0x4FBF55, 0x3AA5EC, 0x4A5DE0, 0xA652DC};
    static final int[] TYPES = {0xA8A77A, 0xEE8130, 0x6390F0, 0xF7D02C, 0x7AC74C, 0x96D9D6, 0xC22E28, 0xA33EA1, 0xE2BF65, 0xA98FF3, 0xF95587, 0xA6B91A, 0xB6A136, 0x735797, 0x6F35FC, 0x705746, 0xB7B7CE, 0xD685AD};

    static boolean legend(String name) {
        switch (name) {
            case "groudon" -> groudon();
            case "kyogre" -> kyogre();
            case "rayquaza" -> rayquaza();
            case "mewtwo" -> mewtwo();
            case "dialga" -> dialga();
            case "giratina" -> giratina();
            case "hooh" -> hooh();
            case "lugia" -> lugia();
            case "arceus" -> arceus();
            case "xerneas" -> xerneas();
            case "lunala" -> lunala();
            case "zapdos" -> zapdos();
            default -> { return Legends.draw(name); }
        }
        return true;
    }

    /** Cracked basalt hangs in the heat, and lava leaps up beside it. */
    static void groudon() {
        drift(dust(0xFF7A1E, 0xFFA63A, 0xFF5A14), 0, 24, 1.4f, 3, .6f, .07f, .8f, 0, .36f, .02f, .55f, .1f);
        for (int i = 0; i < 6; i++) {
            float turn = i * TAU / 6 + t * .1f + hash(i, 1) * .6f, r = w * (.7f + .12f * hash(i, 2)) + .1f, y = h * (.12f + .3f * hash(i, 3)) + .025f * h * sin(t * .9f + i * 2) + h * .14f * smooth(moment) * (.5f + hash(i, 4)), spin = t * .22f * (i % 2 == 0 ? 1 : -1) + i;
            rock(cos(turn) * r, y, sin(turn) * r, new Quaternionf().rotationYXZ(spin, .3f + .2f * sin(t * .4f + i), i), unit * (1.05f + .85f * hash(i, 5)), i + 1.3f, 0x5A4C46, 0xFF6A14, .8f + .2f * sin(t * 1.6f + i));
        }
        for (int s = 0; since < 1 && s < 4; s++) for (int j = 0; j < 20; j++) {
            int id = s * 24 + j;
            float u = (since - .04f - .14f * s - .22f * j / 20) / .38f;
            if (u <= 0 || u >= 1) continue;
            float turn = yaw + .7f + s * TAU / 4 + (hash(id, 6) - .5f) * .5f * u, r = w * .66f + w * .22f * hash(id, 7) * u, high = h * (.28f + .27f * hash(id, 8)), y = high * 4 * u * (1 - u), k = unit * (.3f + .85f * hash(id, 9) * hash(id, 12)) * (1 - .45f * u) * smooth(u * 8);
            int hot = u < .45f ? mix(0xFFE28A, 0xFF7A1C, u / .45f) : mix(0xFF7A1C, 0x8E2A12, (u - .45f) / .55f);
            lamp = FULL;
            place(cos(turn) * r, y + k * .4f, sin(turn) * r, new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(cos(turn) * w * .22f, high * 4 * (1 - 2 * u), sin(turn) * w * .22f).normalize()), k * .7f);
            plain(body, ball(1, 1 + .9f * Math.abs(1 - 2 * u)), fine(12, k), fine(8, k), true, true, (a, b, n, eye) -> 0xFF000000 | mix(mix(hot, 0x7A1E08, .55f), mix(hot, 0xFFF2B8, .75f * (1 - u)), smooth(n.dot(eye) * 1.25f - .1f)));
            sprite(light, GLOW, cos(turn) * r, y + k * .4f, sin(turn) * r, k * 2, k * 2, 0, lit(hot, .5f * (1 - .6f * u)));
        }
    }

    /** Two currents of water swim around it, and drops leap over its back. */
    static void kyogre() {
        int deep = 0x1C78D8, pale = 0xE6F9FF;
        float thick = unit * .85f;
        for (int k = 0; k < 2; k++) {
            int arm = k;
            Path path = (s, o) -> {
                float q = t - (1 - s) * 2.1f, p = q * .85f * (arm == 0 ? 1 : -1) + arm * 2.2f, r = w * (.66f + .05f * sin(q * 1.9f)) + .12f;
                o.set(cos(p) * r, h * (.45f + (arm == 0 ? .2f : -.18f) * sin(p + .5f) + .04f * sin(q * 3.4f)), sin(p) * r);
            };
            lamp = world;
            tube(clear, path, s -> thick * (float) Math.pow(Math.max(0, sin(PI * (float) Math.pow(s, 1.7))), .7) * (1 + .22f * sin(s * 26 - t * 5) + .1f * sin(s * 57 - t * 9)), fine(12, thick * 2), 46, -1, (u, v, n, eye) -> water(deep, pale, n, eye));
            for (int j = 0; j < 7; j++) {
                float s = .02f + .13f * j / 7 + .02f * sin(t * 2 + j);
                path.at(s, L);
                drop(L.x + thick * sin(j * 3 + t), L.y - thick * (.6f + .8f * hash(j, 71)), L.z, STILL, unit * (.35f + .4f * hash(j, 70)), 1, deep, pale);
            }
        }
        drift((i, x, y, z, way, k, age) -> drop(x, y, z, STILL, k, 1.1f, deep, pale), 0, 11, 2, 3.6f, .25f, .04f, .5f, 0, .75f, .1f, .7f, .15f);
        for (int i = 0; since < 1 && i < 18; i++) {
            float u = (since - .04f - .4f * hash(i, 21)) / .5f;
            if (u <= 0 || u >= 1) continue;
            float turn = yaw + (i % 2 == 0 ? 0 : PI) + (hash(i, 22) - .5f) * 1.2f, way = w * (.62f - 1.05f * u), high = 2.4f + 1.1f * hash(i, 23);
            // Stretched along the way it flies.
            Quaternionf q = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(-cos(turn) * w * 1.05f, h * high * (1 - 2 * u), -sin(turn) * w * 1.05f).normalize());
            drop(cos(turn) * way, h * (.25f + high * u * (1 - u)), sin(turn) * way, q, unit * (.8f + .7f * hash(i, 24)) * smooth(u * 6) * smooth((1 - u) * 5), 1.35f, deep, pale);
        }
    }

    /** A slender dragon of its own colours winds its way around the great one. */
    static void rayquaza() {
        float lift = smooth(moment), thick = unit * .8f;
        Path path = (s, o) -> {
            float q = t - (1 - s) * 2.3f, p = q * 1.1f, r = w * (.66f + .07f * sin(q * 1.7f)) + .15f;
            o.set(cos(p) * r, h * (.48f + .28f * sin(q * .6f) + .05f * sin(q * 2.6f) + .1f * lift), sin(p) * r);
        };
        int back = main, belly = mix(second, 0xFFFFFF, .35f);
        lamp = world;
        // A thin tail, a full body, a narrow neck and a pointed head.
        Shape girth = s -> thick * (s < .9f ? (float) Math.pow(s / .9f, .7) * (.84f + .16f * cos((s - .5f) * 7.8f)) : .02f + .68f * (float) Math.pow(Math.max(0, 1 - Math.pow((s - .9f) / .1f, 2)), .6) + .24f * bump((s - .9f) / .07f));
        tube(body, path, girth, 12, 72, SCALE, (u, v, n, eye) -> matte(mix(back, belly, smooth(-n.y * 1.6f + .1f)), .45f, 26, .5f, 1, n, eye));
        // The fin along its back and two whiskers.
        place(0, 0, 0, STILL, 1);
        plain(cut, (u, v, o) -> { float s = .12f + .76f * u; path.at(s, o); float g = girth.of(s); o.y += g * .8f + v * g * (.6f + .1f * sin(u * 44)) * sin(PI * u); }, 60, 1, false, false, (u, v, n, eye) -> matte(mix(second, 0xFFFFFF, .15f * v), .2f, 12, .4f, 1, n, eye));
        for (int side = -1; side <= 1; side += 2) {
            float sign = side;
            Path whisker = (s, o) -> { path.at(.975f - .13f * s, o); path.at(.96f - .13f * s, L); float x = o.x - L.x, z = o.z - L.z, l = (float) Math.sqrt(x * x + z * z) + 1e-5f, off = thick * sign * (.8f + 1.5f * s); o.x -= z / l * off; o.z += x / l * off; o.y += thick * (.3f + 1.1f * s + .3f * sin(t * 3 + s * 4 + sign)); };
            tube(body, whisker, s -> thick * .13f * (1.05f - s), 6, 12, -1, (u, v, n, eye) -> matte(second, .3f, 20, .3f, 1, n, eye));
        }
        drift((i, x, y, z, way, k, age) -> gem(x, y, z, way, k, main), 0, 6, 2.6f, 4.2f, .3f, .05f, .5f, .8f, .7f, .15f, .85f, .15f);
        drift(dust(main, second), 1, 12, 2, 3.4f, .35f, .05f, .5f, 0, .4f, .15f, .9f, .1f);
        climb(main);
    }

    /** Silver spoons hang in the air around it, and now and then they bend. */
    static void mewtwo() {
        float bend = since < 1 ? 1.35f * smooth(since * 3.4f) * smooth((1 - since) * 3.4f) : 0;
        for (int i = 0; i < 3; i++) {
            float turn = yaw + i * TAU / 3 + t * .28f, r = w * .55f + .16f, k = unit * 1.9f;
            Quaternionf way = seen().rotateY(.55f * sin(t * .5f + i * 2) * (1 - bend / 1.35f) + (i == 1 ? -1 : 1) * .95f * bend).rotateZ(.22f * sin(t * .6f + i));
            float x = cos(turn) * r, z = sin(turn) * r, y = h * (.56f + .07f * sin(t * .8f + i * 2));
            lamp = world;
            // How far the neck has turned, and where it is, at each point along the spoon.
            Path spine = (s, o) -> { float a = 0, py = 0, pz = 0; for (int j = 0; j < 14; j++) { float q = (j + .5f) / 14 * s; a = bend * smooth((q - .42f) * 3.2f); py += cos(a) * s / 14 * 2.6f; pz += sin(a) * s / 14 * 2.6f; } o.set(a, py - 1.3f, pz); };
            place(x, y, z, way, k);
            plain(body, (u, v, o) -> { spine.at(v * .74f, o); float a = o.x, p = u * TAU, wide = .05f + .07f * (float) Math.pow(1 - v, 2.2), thin = .034f; if (v > .999f || v < .001f) { wide *= .3f; thin *= .3f; } float q = sin(p) * thin; o.set(cos(p) * wide, o.y - sin(a) * q, o.z + cos(a) * q); }, 10, 22, true, false, (u, v, n, eye) -> metal(0xD3D8E4, n, eye));
            for (int side = 0; side < 2; side++) {
                float deep = side == 0 ? .17f : .14f;
                plain(body, (u, v, o) -> { spine.at(.72f, o); float a = o.x, p = u * TAU, q = .02f + v * .98f, up = .44f + .5f * q * cos(p), across = .33f * q * sin(p) * (1 - .14f * cos(p)), sink = -deep * (1 - q * q); o.set(across, o.y + cos(a) * up - sin(a) * sink, o.z + sin(a) * up + cos(a) * sink); }, 18, 7, true, false, (u, v, n, eye) -> metal(0xD3D8E4, n, eye));
            }
        }
        drift(dust(0xA765F0, 0xD0A0FF, main), 0, 16, 2.2f, 4, .32f, .04f, .5f, 0, .5f, .05f, .85f, .1f);
        climb(0xB98CFF);
    }

    /** Crystal hours and silver hands behind its head. In the moment, time runs away. */
    static void dialga() {
        float whole = (float) Math.floor(t), tick = whole + smooth((t - whole) * 5), rush = since < 1 ? smooth(since) * TAU * 2 : 0, hand = tick * TAU / 12 + rush, hour = tick * TAU / 144 + rush / 2, wide = h * .37f, mid = h * .76f, back = w * .3f;
        for (int i = 0; i < 12; i++) {
            float a = i * TAU / 12, near = (float) Math.pow(Math.max(0, cos(hand - a)), 12), k = unit * (i % 3 == 0 ? 1.15f : .7f) * (1 + .22f * near);
            local(sin(a) * wide, mid + cos(a) * wide, back);
            gem(P.x, P.y, P.z, facing().rotateZ(-a).rotateY(.4f * sin(t * .6f + i)), k, mix(0x4FB8F2, 0xDDF6FF, near));
        }
        for (int i = 0; i < 2; i++) {
            float a = i == 0 ? hand : hour, size = wide * (i == 0 ? .84f : .56f), across = unit * (i == 0 ? .2f : .28f);
            local(0, mid, back - unit * .3f * i);
            lamp = world;
            place(P.x, P.y, P.z, facing().rotateZ(-a), 1);
            plain(body, (u, v, o) -> { float p = u * TAU, r = across * (v < .16f ? .35f + v * 4 : .99f * (float) Math.pow((1 - v) / .84f, .8) + .03f); o.set(cos(p) * r, (v * 1.14f - .14f) * size, sin(p) * r * .4f); }, 8, 16, true, false, (u, v, n, eye) -> metal(0xDCE6F2, n, eye));
        }
        local(0, mid, back - unit * .25f);
        lamp = world;
        place(P.x, P.y, P.z, STILL, unit * .34f);
        plain(body, ball(1, 1), 14, 10, true, true, (u, v, n, eye) -> metal(0xDCE6F2, n, eye));
        drift(dust(0x5FC4F5, 0xBFEBFF), 0, 14, 2, 3.8f, .3f, .04f, .4f, 0, .4f, .05f, .85f, .1f);
    }

    /** Broken land from another world hangs around it, shadow rises, and six dark arms reach out. */
    static void giratina() {
        for (int i = 0; i < 6; i++) {
            float turn = i * TAU / 6 - t * .09f + hash(i, 1) * .7f, r = w * (.74f + .14f * hash(i, 2)) + .12f, y = h * (.3f + .6f * hash(i, 3)) + .03f * h * sin(t * .6f + i * 2);
            rock(cos(turn) * r, y, sin(turn) * r, new Quaternionf().rotationYXZ(t * .15f + i, .4f * sin(t * .3f + i), i), unit * (.8f + .8f * hash(i, 5)), i + 7.1f, 0x4A4356, 0xC0203A, .55f + .25f * sin(t * 1.2f + i));
        }
        drift((i, x, y, z, way, k, age) -> smoke(x, y, z, k * (1 + .35f * age), i + age * .25f, 0x17131F, .6f), 0, 13, 2.4f, 4.4f, .4f, .03f, .7f, 0, 2.6f, 0, .4f, .1f);
        drift(dust(0xD8304A, 0xE9B95C), 1, 9, 2, 3.6f, .5f, .03f, .4f, 0, .4f, 0, .6f, .1f);
        float grow = since < 1 ? smooth(since * 2.4f) * smooth((1 - since) * 2.6f) : 0;
        for (int i = 0; grow > .02f && i < 6; i++) {
            float sign = i % 2 == 0 ? 1 : -1, rank = i / 2, id = i, thick = unit * .85f;
            Path arm = (q, o) -> {
                float s = q * grow;
                o.set(local(sign * (w * .16f + w * .74f * s + .05f * w * sin(t * 2 + s * 5 + id)), h * (.5f + .13f * rank + (.42f - .2f * (2 - rank)) * sin(s * 2.1f)) + .02f * h * sin(t * 2.4f + s * 6 + id), w * (.34f + .1f * s)));
            };
            lamp = world;
            tube(body, arm, q -> thick * (q < .8f ? .95f - .45f * q : .85f * (float) Math.pow((1 - q) / .2f, .8)) * Math.min(1, grow * 1.5f), 10, 30, -1, (u, v, n, eye) -> matte(mix(0x1D1926, 0xC8243C, smooth((v - .72f) * 9)), .5f, 24, .55f, 1, n, eye));
        }
    }

    /** Feathers in every colour of the rainbow, which open into a fan behind it. */
    static void hooh() {
        drift((i, x, y, z, way, k, age) -> feather(x, y, z, way, k, RAINBOW[i % 7], RAINBOW[(i + 1) % 7]), 0, 13, 3.6f, 5.6f, -.26f, .06f, 1.6f, .6f, 1.35f, .5f, 1.05f, .12f);
        drift(dust(0xFFC93C, 0xFFE58A), 1, 16, 1.8f, 3.4f, .4f, .04f, .5f, 0, .4f, .1f, .85f, .1f);
        for (int i = 0; since < 1 && i < 7; i++) {
            float open = smooth((since - .03f - .04f * i) * 4.2f) * smooth((.98f - since - .02f * i) * 4.5f), a = (i - 3) * .34f * (.35f + .65f * open), way = h * (.3f + .16f * open);
            if (open <= 0) continue;
            local(sin(a) * way, h * .62f + cos(a) * way, w * .3f + .1f);
            feather(P.x, P.y, P.z, facing().rotateZ(-a).rotateX(-PI / 2 + .1f * sin(t * 1.6f + i)), unit * 3.3f * open, RAINBOW[i], mix(RAINBOW[i], 0xFFE9A0, .5f));
        }
    }

    /** Pale down on two soft curls of wind. */
    static void lugia() {
        float wide = 1 + .22f * smooth(moment);
        for (int k = 0; k < 3; k++) {
            int arm = k;
            Path path = (s, o) -> {
                float q = t - (1 - s) * 1.5f, p = q * 1.15f + arm * TAU / 3, r = (w * (.66f + .08f * sin(q * .8f + arm)) + .1f) * wide;
                o.set(cos(p) * r, h * (.5f + .28f * sin(q * .7f + arm * 2.2f)), sin(p) * r);
            };
            lamp = world;
            ribbon(clear, BAND, 40, path, s -> unit * .75f * sin(PI * s), s -> .5f * sin(PI * s) * (.7f + .3f * moment), 0xBFDDF7, 0xFFFFFF);
            ribbon(clear, CORE, 40, path, s -> unit * .5f * sin(PI * s), s -> .8f * sin(PI * s), 0xFFFFFF, 0xFFFFFF);
        }
        drift((i, x, y, z, way, k, age) -> feather(x, y, z, way, k, i % 3 == 0 ? 0x9CC4EE : 0xF1F6FC, i % 3 == 0 ? 0xDCEBFA : 0x8DB9E8), 0, 12, 3.8f, 5.8f, -.2f, .06f, 1.8f, .5f, 1.3f, .5f, 1.05f, .12f);
        climb(0xA9D2FF);
    }

    /** The plates of all eighteen types circle their maker, and rise behind it as a crown. */
    static void arceus() {
        float g = since < 1 ? smooth(since * 3.4f) * smooth((1 - since) * 3.4f) : 0;
        for (int i = 0; i < 18; i++) {
            float turn = i * TAU / 18 + t * .16f, r = w * .74f + .18f, y = h * (.5f + .15f * sin(turn - yaw)) + .012f * h * sin(t * 1.4f + i), x = cos(turn) * r, z = sin(turn) * r, a = (i - 8.5f) / 8.5f * 1.85f, way = h * .56f;
            local(sin(a) * way, h * .62f + cos(a) * way, w * .4f + .1f);
            float shine = since < 1 ? bump((since - .3f - .3f * i / 18) / .16f) : 0, k = unit * (.78f + .12f * g + .2f * shine);
            Quaternionf q = new Quaternionf().rotationY(-turn + PI / 2 + .3f * sin(t * .7f + i)).slerp(facing().rotateZ(-a), g);
            int rgb = TYPES[i];
            x += (P.x - x) * g; y += (P.y - y) * g; z += (P.z - z) * g;
            lamp = shine > .3f ? FULL : world;
            place(x, y, z, q, k);
            plain(body, pillow(.62f, .82f, .13f, .28f), 24, 8, true, true, (u, v, n, eye) -> matte(mix(rgb, 0xFFFFFF, .1f + .35f * shine), .7f, 30, .55f, 1, n, eye));
            place(x, y, z, q, k);
            plain(body, pillow(.4f, .58f, .19f, .4f), 20, 8, true, true, (u, v, n, eye) -> matte(mix(rgb, 0xFFFFFF, .38f + .4f * shine), .8f, 40, .5f, 1, n, eye));
            lamp = FULL;
            if (shine > 0) sprite(light, GLOW, x, y, z, k * 2.2f, k * 2.2f, 0, lit(rgb, .6f * shine));
        }
        drift(dust(0xFFD25A, 0xFFEBA8), 0, 16, 2.2f, 4, .32f, .04f, .5f, 0, .42f, .05f, .9f, .1f);
    }

    /** Whether there is ground to grow things on. */
    static boolean grounded() {
        var at = net.minecraft.class_2338.method_49637(who.method_23317(), who.method_23318() - .05, who.method_23321());
        var world = who.method_37908();
        return !world.method_8320(at).method_26220(world, at).method_1110() || !world.method_8320(at.method_10074()).method_26220(world, at.method_10074()).method_1110();
    }

    /** Flowers open where it stands. */
    static void xerneas() {
        if (grounded()) {
        for (int i = 0; i < 12; i++) {
            float last = 5 + 3 * hash(i, 1), life = t / last + hash(i, 2);
            int g = (int) Math.floor(life);
            float age = (life - g) * last;
            flower(i, g, w * (.5f + .55f * hash(i, g + 11)), smooth(age / 1.3f) * smooth((last - age) / .9f));
        }
        for (int i = 0; since < 1 && i < 18; i++) {
            float out = hash(i, 31);
            flower(i + 40, 0, w * (.45f + .75f * out), smooth((since - .05f - .25f * out) * 4) * smooth((.98f - since - .1f * out) * 5));
        }
        }
        drift((i, x, y, z, way, k, age) -> petal(x, y, z, way, k, PETALS[i % 5], mix(PETALS[i % 5], 0xFFFFFF, .5f)), 0, 11, 3.2f, 5.2f, .12f, .06f, 1.3f, .8f, 1.05f, .15f, 1, .15f);
        drift(dust(0x9FE8FF, 0xFFD98A, 0xF8A8E0), 1, 14, 2.2f, 4, .3f, .04f, .5f, 0, .4f, .05f, .9f, .1f);
    }
    static final int[] PETALS = {0xF07FB4, 0xFFC94F, 0x74B4F8, 0xB98AF5, 0xFBF6FF};
    static void flower(int i, int g, float r, float grown) {
        if (grown < .03f) return;
        float turn = hash(i, g + 10) * TAU, c = hash(i, g + 13), k = unit * (1.05f + .6f * c), x = cos(turn) * r, z = sin(turn) * r, high = k * (1.5f + .8f * hash(i, g + 14)) * grown, leanX = k * .3f * (sin(turn * 5) + .35f * sin(t * 1.3f + i)), leanZ = k * .3f * (cos(turn * 7) + .35f * cos(t * 1.1f + i));
        int color = PETALS[(int) (c * 4.99f)], n = 5 + (int) (hash(i, g + 15) * 2);
        lamp = world;
        tube(body, (s, o) -> o.set(x + leanX * s * s, high * s, z + leanZ * s * s), s -> k * .055f * grown, 6, 6, -1, (u, v, m, eye) -> matte(0x4C9A3E, .15f, 12, .2f, 1, m, eye));
        for (int j = 0; j < 2; j++) leaf(x + leanX * .1f + cos(turn + j * PI) * k * .42f * grown, high * .34f + k * .1f, z + leanZ * .1f + sin(turn + j * PI) * k * .42f * grown, new Quaternionf().rotationY(-turn - j * PI + PI / 2).rotateX(-.55f), k * .42f * grown, 0x55A845);
        // The bud opens as the stem grows.
        float open = smooth((grown - .35f) * 1.6f), rise = 1.45f - 1.12f * open, size = k * .72f * smooth(grown * 1.4f);
        for (int j = 0; j < n; j++) petal(x + leanX, high, z + leanZ, new Quaternionf().rotationXYZ(leanZ / k * .4f, 0, -leanX / k * .4f).rotateY(turn + j * TAU / n).rotateX(-rise), size, color, mix(color, 0xFFF3C8, .55f));
        lamp = world;
        place(x + leanX, high + size * .13f, z + leanZ, STILL, size * .2f);
        plain(body, ball(1, .75f), 10, 7, true, true, (u, v, m, eye) -> matte(0xF2B632, .2f, 14, .3f, 1, m, eye));
    }

    /** A moon that waxes and wanes above it. */
    static void lunala() {
        float r = h * .15f, phase = PI + 2.3f * sin(TAU * (t - 1.6f) / 18), x = sin(yaw) * w * .2f, y = h * 1.08f + r + .012f * h * sin(t * .8f), z = -cos(yaw) * w * .2f, full = .5f - .5f * cos(phase);
        Vector3f to = new Vector3f(-x - ox, -y - oy, -z - oz).normalize(), side = new Vector3f(to).cross(0, 1, 0).normalize(), sun = new Vector3f(to).mul(-cos(phase)).add(side.mul(-sin(phase)));
        lamp = FULL;
        place(x, y, z, seen(), r);
        float v0 = MOON / 4 * ROW + .001f;
        net(cut, ball(1, 1), 40, 26, .1f, v0, 1.1f, v0 + ROW - .002f, true, true, (u, v, n, eye) -> { float day = smooth(n.dot(sun) * 2.4f + .12f); return Math.round(255 * clamp(day * 1.3f)) << 24 | mix(0x5A5A86, 0xFFF6DA, day); });
        sprite(light, GLOW, x, y, z, r * 2.3f, r * 2.3f, 0, lit(0xD8D2FF, .34f * full));
        drift((i, a, b, c, way, k, age) -> glint(a, b, c, k * (.75f + .25f * sin(t * 3 + i)), i % 2 == 0 ? 0xE9E2FF : 0xB9A4FF), 0, 12, 2.6f, 4.6f, .1f, .05f, .3f, 0, .75f, .1f, 1.05f, .12f);
        drift(dust(0xBFA8FF, 0xFFF0C0), 1, 12, 2.4f, 4.2f, .15f, .05f, .5f, 0, .4f, .1f, 1, .1f);
        climb(0xD9CFFF);
    }

    /** Arcs snap over its body, and three times lightning comes down. */
    static void zapdos() {
        sparks(9, 0xFFC928);
        drift(dust(0xFFD23A, 0xFFF0A0), 0, 14, 1.4f, 2.8f, .3f, .06f, .4f, 0, .4f, .1f, .9f, .1f);
        for (int s = 0; since < 1 && s < 3; s++) {
            float u = (since - .08f - .24f * s) / .17f;
            if (u <= 0 || u >= 1) continue;
            float turn = yaw + .9f + s * 2.1f, r = w * .8f + .1f, x = cos(turn) * r, z = sin(turn) * r, k = smooth((1 - u) * 3.5f);
            bolt(new Vector3f(x + h * .12f * sin(s * 4), h * 1.9f, z), new Vector3f(x, .03f, z), unit * .5f, 500 + s * 100, k, 0xFFBE14, true);
            sprite(light, GLOW, x, unit, z, unit * 5 * k, unit * 3 * k, 0, lit(0xFFD860, .6f * k));
        }
    }
}