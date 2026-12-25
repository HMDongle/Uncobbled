package holdmydongle.uncobbled;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import static holdmydongle.uncobbled.Aura.*;
import static holdmydongle.uncobbled.Motes.*;

/** More small things and ways to arrange them, shared by the legendaries. */
final class Shapes {
    static final float PI = (float) Math.PI;

    private Shapes() {}

    // ---- things

    static Skin shiny(int rgb) { return (u, v, n, eye) -> matte(rgb, .55f, 28, .5f, 1, n, eye); }
    static Skin steel(int rgb) { return (u, v, n, eye) -> metal(rgb, n, eye); }

    interface Outline { void at(float a, Vector3f out); }
    /** A flat thing with rounded edges, given by its outline. */
    static void badge(float x, float y, float z, Quaternionf way, float k, float thick, int around, Outline line, Skin skin) {
        lamp = world;
        place(x, y, z, way, k);
        plain(body, (u, v, o) -> { float q = .03f + v * (PI - .06f), s = soft(sin(q), .4f); line.at(u * TAU, o); o.x *= s; o.y *= s; o.z = cos(q) * thick; }, around, 8, true, false, skin);
    }
    static final Outline DISC = (a, o) -> o.set(cos(a), sin(a), 0);
    static final Outline HEART = (a, o) -> { float s = sin(a); o.set(.94f * s * s * s, .06f * (13 * cos(a) - 5 * cos(2 * a) - 2 * cos(3 * a) - cos(4 * a)) + .1f, 0); };
    static final Outline STAR5 = (a, o) -> { float f = a / TAU * 5 % 1, r = .46f + .54f * Math.abs(f * 2 - 1); o.set(sin(a) * r, cos(a) * r, 0); };
    static final Outline HEX = (a, o) -> { float r = hex(a); o.set(cos(a) * r, sin(a) * r, 0); };
    static final Outline SHIELD = (a, o) -> { float c = cos(a), s = sin(a); o.set(.82f * soft(s, .6f) * (c > 0 ? 1 : 1 + .25f * c), c > 0 ? .75f * soft(c, .45f) : 1.15f * c, 0); };
    static float hex(float a) { float q = (a % (TAU / 6) + TAU / 6) % (TAU / 6) - TAU / 12; return .87f / cos(q); }

    static void heart(float x, float y, float z, Quaternionf way, float k, int rgb) { badge(x, y, z, way, k * .8f, .38f, 28, HEART, shiny(rgb)); }
    static void star(float x, float y, float z, Quaternionf way, float k, int rgb) { badge(x, y, z, way, k * .9f, .3f, 30, STAR5, shiny(rgb)); }
    static void cell(float x, float y, float z, Quaternionf way, float k, int rgb) {
        badge(x, y, z, way, k * .8f, .16f, 24, HEX, shiny(rgb));
        sprite(light, GLOW, x, y, z, k * 1.2f, k * 1.2f, 0, lit(rgb, .3f));
    }

    static void ring(Sheet s, float x, float y, float z, Quaternionf way, float k, float thin, Skin skin) {
        place(x, y, z, way, k);
        plain(s, (u, v, o) -> { float a = u * TAU, b = v * TAU, r = 1 + cos(b) * thin; o.set(cos(a) * r, sin(a) * r, sin(b) * thin); }, fine(34, k * 1.4f), 8, true, false, skin);
    }
    /** A flat body with a round hole: nuts and gears. */
    static void washer(float x, float y, float z, Quaternionf way, float k, float hole, float thick, int around, Shape edge, Skin skin) {
        lamp = world;
        place(x, y, z, way, k);
        plain(body, (u, v, o) -> { float a = u * TAU, b = v * TAU, p = .5f + .5f * soft(cos(b), .35f), r = hole + (edge.of(a) - hole) * p; o.set(cos(a) * r, sin(a) * r, thick * soft(sin(b), .35f)); }, around, 12, true, false, skin);
    }
    static void nut(float x, float y, float z, Quaternionf way, float k, int rgb) { washer(x, y, z, way, k * .85f, .48f, .3f, 24, Shapes::hex, steel(rgb)); }
    static void gear(float x, float y, float z, Quaternionf way, float k, int rgb) { washer(x, y, z, way, k * .85f, .34f, .16f, 48, a -> .9f + .17f * soft(sin(a * 8), .35f), steel(rgb)); }

    static void sphere(float x, float y, float z, float k, Skin skin) { lamp = world; place(x, y, z, STILL, k); plain(body, ball(1, 1), fine(20, k), fine(14, k), true, true, skin); }
    /** A ball that shines by itself. */
    static void orb(float x, float y, float z, float k, int rgb, int heart) {
        lamp = FULL;
        place(x, y, z, STILL, k);
        plain(body, ball(1, 1), fine(18, k), fine(12, k), true, true, (u, v, n, eye) -> 0xFF000000 | mix(rgb, heart, smooth(n.dot(eye) * 1.15f - .1f)));
        sprite(light, GLOW, x, y, z, k * 2.3f, k * 2.3f, 0, lit(rgb, .5f));
    }
    /** A soap bubble with the colours of a thin film. */
    static void bubble(float x, float y, float z, float k, int rgb) {
        lamp = world;
        place(x, y, z, STILL, k);
        plain(clear, ball(1, 1), fine(20, k), fine(14, k), true, true, (u, v, n, eye) -> {
            float rim = 1 - Math.abs(n.dot(eye)), spot = shine(n, eye, 60), q = rim * 9 + n.y * 3;
            int c = mix(rgb, Math.round(200 + 55 * sin(q)) << 16 | Math.round(200 + 55 * sin(q + 2)) << 8 | Math.round(215 + 40 * sin(q + 4)), .45f);
            return Math.round(255 * clamp(.07f + .7f * rim * rim + spot)) << 24 | mix(c, 0xFFFFFF, clamp(spot));
        });
        sprite(light, GLOW, x - k * .35f, y + k * .42f, z, k * .2f, k * .2f, 0, lit(0xFFFFFF, .7f));
    }
    /** A slim crescent, open to its left. */
    static void crescent(float x, float y, float z, Quaternionf way, float k, int rgb) {
        lamp = world;
        place(x, y, z, way, k);
        plain(body, (u, v, o) -> { float a = (v - .5f) * 4.3f, b = u * TAU, t = .27f * (float) Math.pow(Math.max(0, sin(PI * v)), .85), r = .72f + cos(b) * t; o.set(cos(a) * r, sin(a) * r, sin(b) * t * .55f); }, 10, 22, true, false, shiny(rgb));
    }
    /** A blade that points up. With a hilt it is a sword. */
    static void blade(float x, float y, float z, Quaternionf way, float k, int rgb, int hilt) {
        lamp = world;
        place(x, y, z, way, k);
        plain(body, (u, v, o) -> { float a = u * TAU, wide = .17f * (v > .72f ? (float) Math.pow((1 - v) / .28f, .7) : 1) * (v < .03f ? .2f : 1); o.set(soft(cos(a), 1.3f) * wide, -.6f + 2.1f * v, soft(sin(a), 1.3f) * wide * .28f); }, 12, 18, true, false, steel(rgb));
        if (hilt == 0) return;
        place(x, y, z, way, k);
        plain(body, (u, v, o) -> { pillow(.42f, .07f, .08f, .6f).at(u, v, o); o.y += .35f * o.x * o.x - .62f; }, 18, 8, true, false, steel(hilt));
        place(x, y, z, way, k);
        plain(body, (u, v, o) -> { float a = u * TAU, r = .055f + .05f * smooth((.12f - v) * 12) * soft(clamp(v * 9), .5f); o.set(cos(a) * r, -1.15f + .52f * v, sin(a) * r); }, 10, 12, true, false, steel(hilt));
    }
    /** A sheet of paper that curls a little. */
    static void paper(float x, float y, float z, Quaternionf way, float k, float wide, float tall, int rgb, int ink) {
        lamp = world;
        place(x, y, z, way, k);
        plain(cut, (u, v, o) -> { float p = u - .5f, q = v - .5f; o.set(p * wide, q * tall, .3f * q * q * tall + .12f * sin(q * 6 + t * 2)); }, 4, 14, false, false,
            (u, v, n, eye) -> matte(u > .15f && u < .85f && v > .1f && v < .9f && Math.round(v * 14) % 3 == 0 ? mix(rgb, ink, .55f) : rgb, .1f, 10, .15f, 1, n, eye));
    }
    static void note(float x, float y, float z, float k, float lean, int rgb) {
        Quaternionf q = seen().rotateZ(lean);
        lamp = world;
        place(x, y, z, q, k);
        plain(body, (u, v, o) -> { ball(.36f, .27f).at(u, v, o); o.x -= .2f; o.y += .5f * o.x - .55f; o.z *= .7f; }, 14, 9, true, false, shiny(rgb));
        place(x, y, z, q, k);
        plain(body, (u, v, o) -> { float a = u * TAU; o.set(.12f + .05f * cos(a), -.5f + 1.45f * v, .05f * sin(a)); }, 8, 2, true, false, shiny(rgb));
        place(x, y, z, q, k);
        plain(body, (u, v, o) -> { float a = u * TAU, g = .1f * (1.05f - v); o.set(.12f + .5f * sin(v * 1.9f), .92f - .75f * v * v - .1f * v + g * cos(a) * 1.4f, g * sin(a) * .6f); }, 8, 9, true, false, shiny(rgb));
    }

    // ---- arrangements

    /** Things on a wide path around it. They tumble, or face outwards. */
    static void orbit(int n, float speed, float out, float y, float wave, float size, boolean tumble, Thing thing) {
        for (int i = 0; i < n; i++) {
            float turn = i * TAU / n + t * speed + .45f * hash(i, 41), r = w * out * (.92f + .16f * hash(i, 42)) + .1f, up = h * (y + wave * sin(turn - yaw + i * 1.9f)) + .02f * h * sin(t * 1.1f + i * 2);
            Quaternionf way = tumble ? new Quaternionf().rotationXYZ(.35f * sin(t * .5f + i), t * .55f + i, .3f * cos(t * .4f + i)) : new Quaternionf().rotationY(PI / 2 - turn + .25f * sin(t * .7f + i));
            thing.draw(i, cos(turn) * r, up, sin(turn) * r, way, unit * size * (.8f + .4f * hash(i, 43)), t);
        }
    }
    /** In its moment, things open into a fan behind it, pointing outwards. */
    static void fan(int n, float step, float out, float size, Thing thing) {
        for (int i = 0; since < 1 && i < n; i++) {
            float open = smooth((since - .03f - .16f * i / n) * 4.2f) * smooth((.98f - since - .1f * i / n) * 4.5f), a = (i - (n - 1) / 2f) * step * (.35f + .65f * open), way = h * out * (.65f + .35f * open);
            if (open <= .01f) continue;
            local(sin(a) * way, h * .6f + cos(a) * way, w * .32f + .1f);
            thing.draw(i, P.x, P.y, P.z, facing().rotateZ(-a), unit * size * open, t);
        }
    }
    /** In its moment, things leap up beside it and fall in an arc, turned along their flight. */
    static void fountain(int spouts, int each, float high, float size, Thing thing) {
        for (int s = 0; since < 1 && s < spouts; s++) for (int j = 0; j < each; j++) {
            int id = s * 24 + j;
            float u = (since - .04f - .4f * s / spouts - .2f * j / each) / .38f;
            if (u <= 0 || u >= 1) continue;
            float turn = yaw + .7f + s * TAU / spouts + (hash(id, 6) - .5f) * .6f * u, r = w * (.62f + .3f * hash(id, 7) * u), top = h * high * (.6f + .5f * hash(id, 8));
            Quaternionf way = new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(cos(turn) * w * .25f, top * 4 * (1 - 2 * u), sin(turn) * w * .25f).normalize());
            thing.draw(id, cos(turn) * r, top * 4 * u * (1 - u), sin(turn) * r, way, unit * size * (.5f + .7f * hash(id, 9)) * smooth(u * 7) * smooth((1 - u) * 5), u);
        }
    }
    /** In its moment, things leave the body in all directions and slow down. */
    static void burst(int n, float reach, float size, Thing thing) {
        for (int i = 0; since < 1 && i < n; i++) {
            float u = (since - .1f - .15f * hash(i, 51)) / .7f;
            if (u <= 0 || u >= 1) continue;
            float turn = i * 2.4f + yaw, lift = 1.7f * hash(i, 52) - .5f, r = w * (.3f + reach * (1 - (1 - u) * (1 - u) * (1 - u))), c = (float) Math.sqrt(Math.max(.1f, 1 - lift * lift * .6f));
            Vector3f to = new Vector3f(cos(turn) * c, lift, sin(turn) * c);
            thing.draw(i, to.x * r, Math.max(unit * .5f, h * .5f + to.y * r), to.z * r, new Quaternionf().rotationTo(new Vector3f(0, 1, 0), to.normalize()), unit * size * smooth(u * 5) * smooth((1 - u) * 3), u);
        }
    }
    /** Things that are drawn towards it and vanish into its body. */
    static void inward(int n, float size, Thing thing) {
        for (int i = 0; i < n; i++) {
            float last = 1.8f + 1.6f * hash(i, 61), life = t / last + hash(i, 62);
            int g = (int) Math.floor(life);
            float u = life - g, turn = hash(i, g + 10) * TAU + u * 1.1f, r = w * (.2f + .95f * (1 - u * u)), y = h * (.5f + (hash(i, g + 12) - .45f) * (1.25f - .9f * u * u));
            thing.draw(i, cos(turn) * r, Math.max(unit * .4f, y), sin(turn) * r, Q.rotationXYZ(t + i, t * .7f + i, 0), unit * size * smooth(u * 5) * smooth((1 - u) * 4), u);
        }
    }
    /** Things that come out of the ground around it: a few always, more in its moment. k holds how far they have grown. */
    static void grow(int n, int more, Thing thing) {
        if (!grounded()) return;
        for (int i = 0; i < n + (since < 1 ? more : 0); i++) {
            float grown, out;
            int g = 0;
            if (i < n) {
                float last = 5 + 3 * hash(i, 1), life = t / last + hash(i, 2);
                g = (int) Math.floor(life);
                float age = (life - g) * last;
                grown = smooth(age / 1.2f) * smooth((last - age) / .9f);
                out = hash(i, g + 11);
            } else { out = hash(i, 31); grown = smooth((since - .05f - .25f * out) * 4.5f) * smooth((.98f - since - .1f * out) * 5); }
            if (grown < .03f) continue;
            float turn = hash(i, g + 10) * TAU, r = w * (.5f + .6f * out);
            thing.draw(i * 7 + g, cos(turn) * r, 0, sin(turn) * r, new Quaternionf().rotationXYZ(.45f * sin(turn), turn, -.45f * cos(turn)), grown, r);
        }
    }

    /** Where a thing on a winding path around it is, seconds ago. */
    static void wander(float q, int arm, int arms, float speed, float out, Vector3f o) {
        float p = q * speed + arm * TAU / arms, r = w * (out + .07f * sin(q * .9f + arm)) + .1f;
        o.set(cos(p) * r, h * (.5f + .27f * sin(q * .7f + arm * 2.2f)), sin(p) * r);
    }
    /** Curls of wind. */
    static void wind(int arms, float speed, float thick, int rgb, int tip) {
        lamp = world;
        for (int k = 0; k < arms; k++) {
            int arm = k;
            Path path = (s, o) -> wander(t - (1 - s) * 1.6f / Math.abs(speed), arm, arms, speed, .68f, o);
            ribbon(clear, BAND, 40, path, s -> unit * thick * sin(PI * s), s -> .5f * sin(PI * s), rgb, tip);
            ribbon(clear, CORE, 40, path, s -> unit * thick * .65f * sin(PI * s), s -> .8f * sin(PI * s), mix(rgb, 0xFFFFFF, .6f), 0xFFFFFF);
        }
    }
    /** Balls of light that race around it with a tail. */
    static void comets(int n, float speed, float size, int... colors) {
        for (int k = 0; k < n; k++) {
            int arm = k, rgb = colors[k % colors.length];
            Path path = (s, o) -> wander(t - (1 - s) * .9f / Math.abs(speed), arm, n, speed, .7f, o);
            lamp = FULL;
            ribbon(clear, BAND, 26, path, s -> unit * size * .75f * s, s -> .75f * s * s, rgb, rgb);
            ribbon(light, CORE, 26, path, s -> unit * size * .7f * s, s -> .8f * s * s, rgb, 0xFFFFFF);
            path.at(1, L);
            orb(L.x, L.y, L.z, unit * size * .42f, rgb, 0xFFFFFF);
        }
    }
    /** A stream of clear water. */
    static void stream(int arms, float speed, float thick, int deep, int pale) {
        lamp = world;
        for (int k = 0; k < arms; k++) {
            int arm = k;
            tube(clear, (s, o) -> wander(t - (1 - s) * 1.9f / Math.abs(speed), arm, arms, speed, .68f, o), s -> unit * thick * (float) Math.pow(Math.max(0, sin(PI * (float) Math.pow(s, 1.7))), .7) * (1 + .22f * sin(s * 26 - t * 5)), fine(10, unit * thick * 2), 40, -1, (u, v, n, eye) -> water(deep, pale, n, eye));
        }
    }
    /** Lightning comes down beside it, one strike after the other. */
    static void strikes(int n, int rgb) {
        for (int s = 0; since < 1 && s < n; s++) {
            float u = (since - .08f - .24f * s) / .17f;
            if (u <= 0 || u >= 1) continue;
            float turn = yaw + .9f + s * 2.1f, r = w * .8f + .1f, x = cos(turn) * r, z = sin(turn) * r, k = smooth((1 - u) * 3.5f);
            bolt(new Vector3f(x + h * .12f * sin(s * 4), h * 1.7f, z), new Vector3f(x, .03f, z), unit * .5f, 500 + s * 100, k, rgb, true);
            sprite(light, GLOW, x, unit, z, unit * 5 * k, unit * 3 * k, 0, lit(rgb, .6f * k));
        }
    }
    /** Fine dust that rises from it. */
    static void motes(int n, int... colors) { drift(dust(colors), 3, n, 2, 3.8f, .3f, .04f, .5f, 0, .42f, .05f, .9f, .1f); }
    /** Things that sink from it, rocking. */
    static void fall(int n, float size, Thing thing) { drift(thing, 0, n, 3.4f, 5.4f, -.25f, .07f, 1.4f, .6f, size, .5f, 1.05f, .12f); }
    /** Things that float up from it. */
    static void rise(int n, float size, Thing thing) { drift(thing, 1, n, 2.4f, 4.2f, .32f, .05f, .6f, .5f, size, .05f, .75f, .12f); }
}