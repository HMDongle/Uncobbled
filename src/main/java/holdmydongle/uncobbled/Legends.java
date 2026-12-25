package holdmydongle.uncobbled;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import static holdmydongle.uncobbled.Aura.*;
import static holdmydongle.uncobbled.Motes.*;
import static holdmydongle.uncobbled.Shapes.*;

/** What is special about each of the other legendary and mythical Pokemon. The first twelve are in Motes. */
final class Legends {
    private static final float PI = (float) Math.PI;

    private Legends() {}

    // Things that several of them share, in a colour of choice.
    private static Thing gems(float tall, int... c) { return (i, x, y, z, way, k, age) -> gem(x, y, z, way, k, tall, c[i % c.length]); }
    private static Thing rocks(int rgb, int hot) { return (i, x, y, z, way, k, age) -> rock(x, y, z, way, k, i + 2.3f, rgb, hot, .8f); }
    private static Thing plumes(int... c) { return (i, x, y, z, way, k, age) -> feather(x, y, z, way, k, c[i % c.length], c[(i + 1) % c.length]); }
    /** Feathers and petals of a fan point outwards. */
    private static Thing out(Thing thing) { return (i, x, y, z, way, k, age) -> thing.draw(i, x, y, z, way.rotateX(-PI / 2 + .1f * sin(t * 1.6f + i)), k, age); }
    private static Thing petals(int... c) { return (i, x, y, z, way, k, age) -> petal(x, y, z, way, k, c[i % c.length], mix(c[i % c.length], 0xFFFFFF, .5f)); }
    private static Thing leaves(int... c) { return (i, x, y, z, way, k, age) -> leaf(x, y, z, way, k, c[i % c.length]); }
    private static Thing flames(int rgb, int tip) { return (i, x, y, z, way, k, age) -> flame(x, y, z, k, i, rgb, tip); }
    private static Thing clouds(int rgb, float thick) { return (i, x, y, z, way, k, age) -> smoke(x, y, z, k * (1 + .15f * sin(t + i)), i + t * .15f, rgb, thick); }
    private static Thing drops(int deep, int pale) { return (i, x, y, z, way, k, age) -> drop(x, y, z, way, k, 1.25f, deep, pale); }
    private static Thing bubbles(int... c) { return (i, x, y, z, way, k, age) -> bubble(x, y, z, k, c[i % c.length]); }
    private static Thing flakes(int rgb) { return (i, x, y, z, way, k, age) -> flake(x, y, z, way, k, rgb); }
    private static Thing glints(int... c) { return (i, x, y, z, way, k, age) -> glint(x, y, z, k * (.75f + .25f * sin(t * 3 + i)), c[i % c.length]); }
    private static Thing orbs(int... c) { return (i, x, y, z, way, k, age) -> orb(x, y, z, k * .6f, c[i % c.length], mix(c[i % c.length], 0xFFFFFF, .75f)); }
    private static Thing blades(int rgb, int hilt) { return (i, x, y, z, way, k, age) -> blade(x, y, z, way, k, rgb, hilt); }
    private static Thing hoops(float thin, int... c) { return (i, x, y, z, way, k, age) -> { lamp = world; ring(body, x, y, z, way, k, thin, steel(c[i % c.length])); }; }
    private static Thing discs(int... c) { return (i, x, y, z, way, k, age) -> { badge(x, y, z, way, k * .8f, .12f, 28, DISC, steel(0xC8CCD6)); badge(x, y, z, way, k * .52f, .26f, 22, DISC, shiny(c[i % c.length])); }; }
    private static Thing crystals(float tall, int... c) { return (i, x, y, z, way, grown, r) -> { float k = unit * (.8f + .7f * hash(i, 71)); gem(x, (grown * 1.5f - .9f) * k * tall * .7f, z, way, k, tall, c[Math.floorMod(i, c.length)]); }; }
    private static Thing flowers() { return (i, x, y, z, way, grown, r) -> flower(i, 0, r, grown); }
    private static Thing sprouts(int rgb) { return (i, x, y, z, way, grown, r) -> { float k = unit * (.9f + .5f * hash(i, 71)) * grown; for (int j = 0; j < 3; j++) leaf(x + sin(way.y * 3 + j * TAU / 3) * k * .5f, k * .55f, z + cos(way.y * 3 + j * TAU / 3) * k * .5f, new Quaternionf().rotationY(way.y * 3 + j * TAU / 3).rotateX(-.75f), k, rgb); }; }
    /** Coloured things that hang at a fixed place around its head, given in the Pokemon's own view. */
    private static void sun(float r, int rgb, int heart, int rays) {
        local(0, h * 1.06f + r * 1.5f + .012f * h * sin(t * .8f), w * .15f);
        float x = P.x, y = P.y, z = P.z;
        orb(x, y, z, r, rgb, heart);
        Quaternionf face = seen();
        for (int i = 0; i < rays; i++) {
            float a = i * TAU / rays + t * .2f, reach = r * (1.55f + (i % 2 == 0 ? .28f : 0) + .3f * moment);
            Vector3f to = face.transform(new Vector3f(sin(a), cos(a), 0));
            gem(x + to.x * reach, y + to.y * reach, z + to.z * reach, new Quaternionf(face).rotateZ(-a), r * .2f, 1.5f, i % 2 == 0 ? rgb : heart);
        }
    }

    static boolean draw(String name) {
        switch (name) {
            // Kanto to Johto
            case "articuno" -> { fall(14, 1.4f, flakes(0xBFE9FF)); orbit(5, .2f, .72f, .5f, .2f, .9f, true, gems(1.5f, 0x9ADCFF, 0xE8F8FF)); fan(9, .24f, .52f, 1.25f, gems(2.6f, 0x8FD4FF, 0xDDF5FF)); motes(8, 0xCFF0FF); }
            case "moltres" -> { rise(12, 1.9f, flames(0xFF7A1C, 0xFFD968)); motes(20, 0xFF9A2E, 0xFF5A1C); fan(9, .27f, .5f, 3.4f, flames(0xFF6A14, 0xFFE07A)); }
            case "mew" -> { orbit(5, .32f, .85f, .55f, .28f, 1.7f, true, bubbles(0xFFB4DC, 0xD8C0FF)); comets(1, 1.7f, .8f, 0xFF9AD0); motes(9, 0xFFC0E4, 0xFFFFFF); burst(14, .8f, .9f, bubbles(0xFFB4DC, 0xBFE4FF)); }
            case "raikou" -> { sparks(8, 0xFFD02A); orbit(6, .12f, .55f, 1.02f, .03f, 3, false, clouds(0x5A5668, .6f)); strikes(3, 0xFFC814); motes(8, 0xFFE27A); }
            case "entei" -> { rise(9, 1.7f, flames(0xF2541C, 0xFFC04A)); motes(18, 0xFF7A2A, 0xFFB050); drift(clouds(0x4A4340, .45f), 2, 8, 2.6f, 4.2f, .45f, .04f, .5f, 0, 2.2f, .6f, 1, .1f); fountain(1, 22, .75f, .75f, orbs(0xFF6A18, 0xFFA030)); }
            case "suicune" -> { wind(2, 1, .75f, 0x8FE0F0, 0xE6FBFF); orbit(5, .22f, .75f, .45f, .22f, .95f, true, gems(1.7f, 0x6FD0F0, 0xC8A8F4)); rise(8, .75f, drops(0x46AEE0, 0xF0FCFF)); burst(16, .7f, .9f, gems(1.6f, 0x9BE6F6)); }
            case "celebi" -> { fall(8, 1.3f, leaves(0x7CCB4A, 0xB4E46A)); comets(2, -1.2f, .65f, 0x9BF08A, 0xD8FFB0); motes(9, 0xB8F29A, 0xF4FFD0); grow(3, 9, sprouts(0x74C64A)); }
            // Hoenn
            case "regirock" -> { orbit(7, .14f, .8f, .42f, .22f, 1.25f, true, rocks(0xB08458, 0)); fan(7, .34f, .56f, 1.5f, rocks(0xC09464, 0)); motes(7, 0xE2B476); }
            case "regice" -> { orbit(7, .14f, .8f, .45f, .22f, 1.25f, true, gems(1.2f, 0x8FDCFF, 0xD6F4FF)); fall(7, 1.2f, flakes(0xD8F4FF)); grow(0, 14, crystals(2.2f, 0xA6E4FF, 0xE4F8FF)); }
            case "registeel" -> { orbit(7, .14f + 0, .8f, .48f, .2f, .8f, false, (i, x, y, z, way, k, age) -> sphere(x, y, z, k, steel(0xC2CAD6))); fan(7, .34f, .56f, .85f, (i, x, y, z, way, k, age) -> sphere(x, y, z, k, steel(0xDCE2EC))); motes(7, 0xD04A4A, 0xE8EEF6); }
            case "latias" -> { fall(8, 1.2f, plumes(0xE8505A, 0xFFF0F0)); comets(1, 1.5f, 1, 0xFF7A86); orbit(3, .3f, .7f, .6f, .1f, 1.1f, false, bubbles(0xFFB0C0)); motes(8, 0xFFA8B4, 0xFFFFFF); }
            case "latios" -> { comets(2, 1.7f, 1, 0x4A8CF4, 0x9CC8FF); fall(6, 1.2f, plumes(0x4A7CE0, 0xEAF2FF)); motes(8, 0x86B4FF, 0xFFFFFF); }
            case "jirachi" -> { orbit(3, .35f, .85f, .55f, .1f, 1.3f, false, (i, x, y, z, way, k, age) -> paper(x, y, z, way, k, .75f, 2, 0x7ADCCB, 0x2A6E78)); rise(6, .85f, (i, x, y, z, way, k, age) -> star(x, y, z, way, k, 0xFFD84A)); motes(8, 0xFFE88A, 0xFFFFFF);
                for (int i = 0; since < 1 && i < 6; i++) { float u = (since - .05f - .13f * i) / .3f, s = (hash(i, 81) - .5f) * 3 * w; if (u <= 0 || u >= 1) continue; lamp = FULL; Path p = (q, o) -> { float v = u - .3f * (1 - q); o.set(local(s + (v - .5f) * w * 2.6f, h * (1.75f - .9f * v), w * .7f)); }; float k = bump(u); ribbon(clear, BAND, 12, p, q -> unit * .5f * q, q -> .7f * q * k, 0xFFE27A, 0xFFF4C0); ribbon(light, CORE, 12, p, q -> unit * .5f * q, q -> q * k, 0xFFE27A, 0xFFFFFF); } }
            case "deoxys" -> { for (int j = 0; j < 2; j++) { float half = j * PI; int rgb = j == 0 ? 0xF0683A : 0x3FC4B8; lamp = world; tube(body, (s, o) -> helix(s, half, o), s -> unit * .22f * (float) Math.pow(sin(PI * clamp(s * .98f + .01f)), .5), 8, 70, -1, shiny(rgb)); }
                for (int j = 1; j < 18; j++) { Vector3f a = new Vector3f(), b = new Vector3f(); helix(j / 18f, 0, a); helix(j / 18f, PI, b); lamp = world; tube(body, (s, o) -> o.set(a).lerp(b, s), s -> unit * .1f, 6, 2, -1, shiny(j % 2 == 0 ? 0xE8D8F0 : 0xA88CE0)); }
                motes(10, 0xB48CFF, 0x6FE0D4); }
            // Sinnoh
            case "uxie" -> { orbit(4, .25f, .9f, .55f, .18f, 1.5f, false, (i, x, y, z, way, k, age) -> paper(x, y, z, way, k, 1.1f, 1.5f, 0xFFF4D0, 0x8A6A2E)); motes(10, 0xFFE27A, 0xFFF6CC); fan(7, .3f, .75f, 1.3f, (i, x, y, z, way, k, age) -> paper(x, y, z, way, k, 1, 1.5f, 0xFFF0C0, 0x8A6A2E)); }
            case "mesprit" -> { orbit(5, .25f, .85f, .55f, .2f, 1.1f, false, (i, x, y, z, way, k, age) -> heart(x, y, z, way, k * (1 + .1f * sin(t * 5 + i)), i % 2 == 0 ? 0xF4709C : 0xFFB4CC)); motes(10, 0xFFA4C4, 0xFFE4EE); burst(12, .8f, .8f, (i, x, y, z, way, k, age) -> heart(x, y, z, seen(), k, 0xF8829E)); }
            case "azelf" -> { orbit(5, .4f, .85f, .55f, .2f, 1.1f, false, (i, x, y, z, way, k, age) -> star(x, y, z, way.rotateZ(t + i), k, i % 2 == 0 ? 0x4A9CF0 : 0xA8DCFF)); motes(10, 0x7CC0FF, 0xE0F2FF); fan(7, .3f, .75f, 1.3f, (i, x, y, z, way, k, age) -> star(x, y, z, way, k, 0x58A8F4)); }
            case "palkia" -> { orbit(8, .2f, .8f, .5f, .2f, .7f, false, (i, x, y, z, way, k, age) -> sphere(x, y, z, k, shiny(i % 3 == 0 ? 0xF0A8D8 : 0xF8E4F2))); motes(10, 0xE88CD0, 0xFFD8F2);
                // Space opens in circles behind its back.
                for (int i = 0; since < 1 && i < 4; i++) { float u = clamp((since - .05f - .11f * i) / .55f); if (u <= 0 || u >= 1) continue; float a = .85f * bump(u); local(0, h * .66f, w * .35f + .1f); lamp = FULL; int c = i % 2 == 0 ? 0xE05CB8 : 0xFFB8E8; ring(clear, P.x, P.y, P.z, facing().rotateZ(t), h * (.08f + .42f * smooth(u)), .018f, (q, v, n, eye) -> cover(c, a)); } }
            case "heatran" -> { drift(orbs(0xFF6A18, 0xFF9A2C), 0, 11, 1.6f, 2.8f, -.4f, .05f, .2f, 0, .7f, .3f, .8f, .1f); drift(clouds(0xD8D0CC, .4f), 1, 9, 2.2f, 3.8f, .5f, .05f, .6f, 0, 2.2f, .5f, 1, .1f); orbit(4, .13f, .78f, .3f, .1f, 1.1f, true, rocks(0x6A5650, 0xFF5A14)); fountain(3, 14, .6f, .65f, orbs(0xFF6A18, 0xFFB040)); motes(10, 0xFF8A34); }
            case "regigigas" -> { orbit(9, .12f, .76f, .45f, .22f, 1, true, golems()); fan(9, .27f, .56f, 1.15f, golems()); motes(9, 0xFFE28A, 0xA8D878); grow(3, 6, sprouts(0x6AA84A)); }
            case "cresselia" -> { orbit(5, .2f, .8f, .55f, .2f, 1.35f, false, (i, x, y, z, way, k, age) -> crescent(x, y, z, way.rotateZ(.3f * sin(t * .8f + i)), k, i % 2 == 0 ? 0xFFE08A : 0xF4B8E8)); wind(2, .7f, .6f, 0xF2B4E4, 0xFFF0C8); motes(12, 0xF8C4F0, 0xFFEDB0); }
            case "phione" -> { orbit(5, .3f, .9f, .5f, .25f, 1.4f, false, bubbles(0x9CDCFF)); rise(8, .9f, drops(0x4AA8F0, 0xF0FBFF)); burst(14, .75f, .8f, drops(0x4AA8F0, 0xF0FBFF)); }
            case "manaphy" -> { stream(1, 1.1f, .6f, 0x2E8CE4, 0xE8FAFF); orbit(3, .3f, .8f, .65f, .12f, 1.9f, false, (i, x, y, z, way, k, age) -> { heart(x, y, z, seen(), k * .42f, 0xF8607C); bubble(x, y, z, k, 0xA8E0FF); }); rise(9, .7f, bubbles(0xA8E0FF)); }
            case "darkrai" -> { drift(clouds(0x14121C, .62f), 0, 15, 2.4f, 4.2f, .35f, .05f, .8f, 0, 2.5f, 0, .5f, .1f); orbit(4, -.18f, .78f, .6f, .2f, 1.3f, false, (i, x, y, z, way, k, age) -> crescent(x, y, z, way, k, 0x2A2638)); motes(8, 0xD8344A, 0x8CD8F0); burst(10, .7f, 1.1f, (i, x, y, z, way, k, age) -> crescent(x, y, z, way, k, 0x2A2638)); }
            case "shaymin" -> { grow(9, 20, flowers()); fall(8, 1.2f, petals(0xF490B4, 0xFFFFFF, 0xF8B8CC)); motes(6, 0xC8F0A0, 0xFFD0E0); }
            // Unova
            case "victini" -> { motes(12, 0xFFA03A, 0xFFE07A); orbit(4, .4f, .85f, .5f, .2f, 1.7f, false, flames(0xFF7A24, 0xFFE27A));
                // V for victory.
                for (int i = 0; since < 1 && i < 11; i++) { float s = (i - 5) / 5f, open = smooth((since - .04f - .03f * Math.abs(i - 5)) * 5) * smooth((.98f - since) * 5); local(s * h * .5f, h * (.85f + .75f * Math.abs(s)), w * .3f); flame(P.x, P.y, P.z, unit * 2.2f * open, i, 0xFF6A1C, 0xFFE88C); } }
            case "cobalion" -> { orbit(4, .2f, .82f, .52f, .12f, 1.5f, false, blades(0xC6D6E8, 0)); fan(7, .3f, .6f, 1.7f, blades(0xD2E2F4, 0x4A78C0)); motes(9, 0x7CB4F0, 0xF0D070); }
            case "terrakion" -> { orbit(5, .15f, .8f, .32f, .12f, 1.1f, true, rocks(0x9A8474, 0)); fountain(4, 9, .5f, 1.5f, rocks(0xA08A78, 0)); drift(clouds(0xB8A490, .4f), 2, 8, 1.8f, 3, .15f, .1f, .5f, 0, 2.2f, 0, .15f, .1f); motes(5, 0xE8C49A); }
            case "virizion" -> { orbit(12, .95f, .74f, .5f, .3f, 1.15f, true, leaves(0x62B84E, 0xA8DC74)); fall(6, 1.1f, petals(0xF48CB0, 0xFFD0E0)); fan(9, .26f, .56f, 2, out(leaves(0x58B048, 0x8CD468))); motes(6, 0xC4F0A0); }
            case "keldeo" -> { stream(1, 1.4f, .7f, 0x3AA0EC, 0xEEFBFF); fountain(3, 14, .6f, .9f, drops(0x3AA0EC, 0xF2FCFF)); orbit(3, .3f, .75f, .6f, .1f, 1.2f, false, blades(0xBFE6F8, 0)); motes(8, 0xFF8A6A, 0x7CD0FF); }
            case "tornadus" -> { wind(4, 1.5f, .9f, 0xCDEAD6, 0xFFFFFF); orbit(6, .5f, .7f, .15f, .05f, 2.7f, false, clouds(0xF4F6F8, .6f)); fall(5, 1.1f, leaves(0x8CC46A)); }
            case "thundurus" -> { sparks(8, 0x58A8FF); orbit(6, .3f, .7f, .15f, .05f, 2.7f, false, clouds(0x6A7490, .65f)); strikes(3, 0x5AA8FF); motes(6, 0x9CD0FF); }
            case "landorus" -> { orbit(6, .3f, .7f, .15f, .05f, 2.7f, false, clouds(0xE4CDA4, .6f)); orbit(5, .2f, .8f, .5f, .2f, .9f, true, rocks(0xB07A4A, 0)); grow(4, 12, sprouts(0x7CBC4A)); motes(6, 0xF0C080); }
            case "reshiram" -> { fall(9, 1.3f, plumes(0xFFFFFF, 0xDCEAF6)); rise(8, 1.7f, flames(0xFF7034, 0xFFE8B0)); fan(9, .27f, .54f, 3, flames(0x4AA8FF, 0xE4F6FF)); motes(8, 0xFFC080, 0xFFFFFF); }
            case "zekrom" -> { sparks(10, 0x4AB4FF); orbit(6, .5f, .78f, .5f, .2f, .75f, false, orbs(0x3FA0FF, 0x86D0FF)); strikes(3, 0x46B0FF); motes(8, 0x7CD0FF); }
            case "kyurem" -> { orbit(6, .13f, .8f, .5f, .24f, 1.1f, true, gems(2.1f, 0x9FC8D8, 0xD0E8F0, 0xF0C860)); drift(clouds(0xDCEEF6, .4f), 1, 9, 2.4f, 4, -.2f, .08f, .5f, 0, 2.3f, .2f, .7f, .1f); grow(4, 14, crystals(3, 0xA8D4E4, 0xDCF0F8)); motes(6, 0xD4F0FF); }
            case "meloetta" -> { rise(9, 1.35f, (i, x, y, z, way, k, age) -> note(x, y, z, k, .3f * sin(age * 2 + i), i % 2 == 0 ? 0x5CC8A0 : 0xF08A5A)); wind(1, 1, .5f, 0x9CE8CC, 0xFFFFFF); fan(7, .3f, .72f, 1.5f, (i, x, y, z, way, k, age) -> note(x, y, z, k, .2f * sin(t * 4 + i), i % 2 == 0 ? 0x5CC8A0 : 0xF08A5A)); motes(6, 0xC0F4DC, 0xFFD0B4); }
            case "genesect" -> { orbit(4, .35f, .8f, .55f, .1f, 1.3f, false, discs(0xE84A3A, 0x3A8CF0, 0xF4D03A, 0xF4F8FF)); motes(9, 0xD890FF, 0xFF6A8A);
                for (int i = 0; since < 1 && i < 5; i++) { float u = (since - .1f - .14f * i) / .2f; if (u <= 0 || u >= 1) continue; float a = yaw + i * 1.7f, k = bump(u); int c = new int[] {0xE84A3A, 0x3A8CF0, 0xF4D03A, 0xBFE8FF, 0xC060F0}[i]; lamp = FULL; Path p = (s, o) -> o.set(cos(a) * w * (.35f + 1.1f * s), h * (.65f + .5f * s), sin(a) * w * (.35f + 1.1f * s)); ribbon(clear, CORE, 6, p, s -> unit * .4f * k, s -> k * (1 - .8f * s), c, c); ribbon(light, CORE, 6, p, s -> unit * .3f * k, s -> k * (1 - s), 0xFFFFFF, c); } }
            // Kalos
            case "yveltal" -> { inward(26, .5f, dust(0xE0283C, 0xFF6A5A, 0x9A1428)); fall(10, 1.4f, plumes(0x2A1A22, 0xB8202E)); fan(9, .27f, .54f, 3, out(plumes(0xC02434, 0x241820))); }
            case "zygarde" -> { orbit(9, .22f, .8f, .5f, .25f, .95f, false, (i, x, y, z, way, k, age) -> cell(x, y, z, way, k, i % 4 == 0 ? 0xE8443A : 0x5CD84A)); motes(9, 0x8CF07A, 0xC8FFB0);
                // The cells join into a honeycomb.
                for (int i = 0; since < 1 && i < 7; i++) { float open = smooth((since - .04f * i) * 4) * smooth((.98f - since) * 4.5f), a = i * TAU / 6, r = i == 0 ? 0 : unit * 2.6f * (2.2f - 1.2f * open); if (open <= 0) continue; local(cos(a + PI / 6) * r, h * .82f + sin(a + PI / 6) * r, w * .3f + .15f); cell(P.x, P.y, P.z, facing(), unit * 1.75f * open, i == 0 ? 0xE8443A : i % 2 == 0 ? 0x58D046 : 0x8CEC74); } }
            case "diancie" -> { orbit(8, .25f, .85f, .5f, .22f, 1.05f, true, gems(.95f, 0xFF9AC8, 0xFFD4EA)); grow(4, 14, crystals(1.8f, 0xFFA4D0, 0xFFE0F0)); rise(7, .7f, glints(0xFFD0E8, 0xFFFFFF)); }
            case "hoopa" -> { orbit(4, .4f, .85f, .55f, .2f, 1.4f, true, hoops(.13f, 0xF0C04A)); motes(9, 0xE08CF0, 0xFFD87A);
                for (int i = 0; since < 1 && i < 3; i++) { float open = smooth((since - .05f - .1f * i) * 4) * smooth((.98f - since) * 4.5f); if (open <= 0) continue; local((i - 1) * h * .62f, h * (i == 1 ? 1.25f : .85f), w * .35f); lamp = world; ring(body, P.x, P.y, P.z, facing().rotateY(.4f * sin(t * 1.5f + i)), h * .2f * open, .11f, steel(0xF0C04A)); int c = 0x7A2C9C; badge(P.x, P.y, P.z, facing(), h * .185f * open, .02f, 26, DISC, (u, v, n, eye) -> 0xFF000000 | mix(0x2A1040, c, .5f + .5f * sin(u * TAU * 3 + t * 4 + v * 4))); } }
            case "volcanion" -> { drift(clouds(0xF0F0F2, .5f), 0, 14, 1.8f, 3.4f, .7f, .06f, .5f, 0, 2.5f, .6f, 1, .1f); rise(7, .85f, drops(0x4AA4E0, 0xF2FCFF)); fountain(2, 20, .85f, 1, (i, x, y, z, way, k, age) -> { if (i % 3 == 0) drop(x, y, z, way, k, 1.3f, 0x4AA4E0, 0xF2FCFF); else smoke(x, y, z, k * 3, i, 0xF4F4F6, .5f); }); motes(6, 0xFF8A4A); }
            // Alola
            case "typenull" -> { orbit(6, .17f, .8f, .5f, .22f, 1.05f, true, (i, x, y, z, way, k, age) -> { lamp = world; place(x, y, z, way, k); plain(body, pillow(.85f, .55f + .3f * hash(i, 5), .14f, .3f), 20, 8, true, false, steel(i % 3 == 0 ? 0xB08A5A : 0x8A8E98)); sphere(x, y, z, k * .2f, steel(0xD8DCE4)); }); motes(9, 0xE05A5A, 0xA8B4C8); burst(9, .5f, .9f, (i, x, y, z, way, k, age) -> { lamp = world; place(x, y, z, way, k); plain(body, pillow(.6f, .5f, .12f, .3f), 18, 8, true, false, steel(0x9A9EA8)); }); }
            case "silvally" -> { orbit(6, .3f, .82f, .52f, .18f, 1.2f, false, discs(TYPES[1], TYPES[2], TYPES[3], TYPES[4], TYPES[10], TYPES[14])); fan(9, .27f, .56f, 1.4f, discs(TYPES[1], TYPES[3], TYPES[4], TYPES[5], TYPES[2], TYPES[14], TYPES[13], TYPES[17], TYPES[10])); motes(9, 0xDCE4F0, 0xFFFFFF); }
            case "tapukoko" -> { sparks(9, 0xFFD43A); fall(6, 1.2f, plumes(0xF0803A, 0xFFD84A)); fan(7, .32f, .6f, 2.4f, out(plumes(0xF07A34, 0xFFE060))); motes(8, 0xFFE27A); }
            case "tapulele" -> { rise(10, 1, (i, x, y, z, way, k, age) -> { float flap = .9f * sin(t * 9 + i * 2), a = i * 2 + sin(age * 1.3f); for (int s = -1; s <= 1; s += 2) petal(x, y, z, new Quaternionf().rotationY(a + s * PI / 2).rotateX(-.35f - flap * .7f), k * 1.05f, i % 2 == 0 ? 0xF47AB4 : 0xD890F0, 0xFFF0F8); }); motes(16, 0xFFA8D4, 0xFFE8F6, 0xE0B0FF); grow(3, 9, flowers()); }
            case "tapubulu" -> { grow(5, 12, sprouts(0x5AA03C)); grow(3, 8, flowers()); fall(7, 1.2f, leaves(0x6CB048, 0xC84A3A)); motes(7, 0xF4D070, 0xB8E888); vines(2, 0x7A5A34, 0x6CB048); }
            case "tapufini" -> { drift(clouds(0xE4F0F8, .42f), 0, 13, 2.8f, 4.6f, .12f, .06f, .6f, 0, 2.7f, 0, .5f, .1f); stream(1, -1, .6f, 0x4A9CE4, 0xF0FAFF); rise(8, .95f, bubbles(0xC0B4F4, 0x9CDCFF)); }
            case "cosmog" -> { drift(clouds(0x6A5AC8, .5f), 0, 9, 2.4f, 4, .15f, .05f, .7f, 0, 2.2f, .1f, .8f, .1f); rise(9, .75f, glints(0xBFE8FF, 0xFFC0F0, 0xFFE88A)); orbit(3, .5f, .95f, .55f, .2f, .6f, false, orbs(0x8AD8FF, 0xFFB0E4, 0xFFE07A)); burst(14, .9f, .7f, glints(0xFFFFFF, 0xBFE8FF)); }
            case "cosmoem" -> { motes(8, 0xFFE4A0, 0xA8C8FF);
                // Three small worlds on their own tilted paths.
                for (int i = 0; i < 3; i++) { float r = Math.max(w, h) * (.62f + .1f * i), speed = 1 + .25f * i, off = i * 2.1f; int c = new int[] {0x6AB4FF, 0xFFD25A, 0xC07AF0}[i]; Quaternionf q = new Quaternionf().rotationXYZ(PI / 2 + .55f * sin(off + 1), 0, .4f * i); Path p = (s, o) -> { float a = (t - (1 - s) * .8f) * speed + off; q.transform(o.set(cos(a) * r, sin(a) * r, 0)); o.y += h * .55f; }; lamp = FULL; ribbon(clear, BAND, 20, p, s -> unit * .4f * s, s -> .7f * s * s, c, c); p.at(1, L); orb(L.x, L.y, L.z, unit * (.55f + .2f * moment), c, 0xFFFFFF); } }
            case "solgaleo" -> { sun(h * .11f, 0xFFA82E, 0xFFF2B8, 12); motes(18, 0xFFC04A, 0xFFE8A0); rise(6, .8f, glints(0xFFD870, 0xFFFFFF)); }
            case "necrozma" -> { orbit(7, .18f, .8f, .52f, .25f, 1.1f, true, gems(1.7f, 0x3A3A4A, 0x5A5A70, 0xF4F6FF)); motes(8, 0xFFFFFF, 0xFFE88A);
                // White light goes in, a rainbow comes out.
                for (int i = 0; since < 1 && i < 7; i++) { float k = smooth((since - .08f - .03f * i) * 5) * smooth((.96f - since) * 5), a = (i - 3) * .13f + .45f; if (k <= 0) continue; int c = RAINBOW[i]; lamp = FULL; Path p = (s, o) -> o.set(local(cos(a) * h * .85f * s * k, h * .62f + sin(a) * h * .85f * s * k, w * .2f)); ribbon(clear, CORE, 8, p, s -> unit * (.3f + .9f * s), s -> .85f * k * (1 - s * .9f), c, c); } }
            case "magearna" -> { orbit(6, .22f, .82f, .5f, .22f, 1.15f, false, (i, x, y, z, way, k, age) -> gear(x, y, z, way.rotateZ(t * (i % 2 == 0 ? 1.1f : -1.1f)), k, i % 2 == 0 ? 0xE8C46A : 0xD8DCE8)); fall(5, 1.1f, petals(0xF49AB8, 0xFFE4EC)); motes(6, 0xFFE09A, 0xFFC0D4);
                for (int i = 0; since < 1 && i < 3; i++) { float open = smooth((since - .06f * i) * 4) * smooth((.98f - since) * 4.5f); if (open <= 0) continue; local((i - 1) * h * .36f, h * (i == 1 ? 1 : .84f), w * .35f + .1f); gear(P.x, P.y, P.z, facing().rotateZ((i == 1 ? 1 : -1) * t * 1.2f + (i == 1 ? 0 : TAU / 16)), h * .2f * open, i == 1 ? 0xE8C46A : 0xD8DCE8); } }
            case "marshadow" -> { drift(clouds(0x1C2024, .6f), 0, 14, 2, 3.6f, .4f, .05f, .8f, 0, 2.3f, 0, .5f, .1f); rise(8, 1.6f, flames(0x3AC48A, 0xD0FFE4)); fan(5, .4f, .75f, 2.6f, flames(0x34BC84, 0xD8FFE8)); motes(8, 0x6AE8B0); }
            case "zeraora" -> { sparks(12, 0x4AB8FF); comets(1, 2.8f, .85f, 0x5AC0FF); motes(8, 0xFFE27A, 0x9CDCFF);
                // Three claws of lightning.
                for (int c = 0; since < 1 && c < 3; c++) for (int j = 0; j < 3; j++) { float u = (since - .1f - .27f * c) / .2f, off = j * h * .1f, side = c % 2 == 0 ? 1 : -1; if (u <= 0 || u >= 1) continue; lamp = FULL; Path p = (s, o) -> { float a = (s - .5f) * 2; o.set(local(side * a * h * .5f, h * (.4f + .5f * s) + off - .2f * h * a * a, -w * .75f)); }; ribbon(clear, CORE, 14, p, s -> unit * .45f * bump(s), s -> bump(s) * bump(u) * (s < u * 1.6f ? 1 : 0), 0x48B4FF, 0x9CDCFF); ribbon(light, CORE, 14, p, s -> unit * .3f * bump(s), s -> bump(s) * bump(u) * (s < u * 1.6f ? 1 : 0), 0xFFFFFF, 0xFFFFFF); } }
            case "meltan" -> { orbit(4, .4f, .9f, .5f, .2f, 1.1f, true, (i, x, y, z, way, k, age) -> nut(x, y, z, way, k, i % 2 == 0 ? 0xE4B84A : 0xC8CCD4)); motes(6, 0xFFE29A, 0xF0F4FA); fountain(3, 5, .8f, 1, (i, x, y, z, way, k, age) -> nut(x, y, z, way.rotateX(t * 5 + i), k, 0xE4B84A)); }
            case "melmetal" -> { orbit(6, .2f, .8f, .5f, .22f, 1.2f, true, (i, x, y, z, way, k, age) -> nut(x, y, z, way, k, i % 2 == 0 ? 0xE4B84A : 0xC8CCD4)); drift((i, x, y, z, way, k, age) -> sphere(x, y, z, k, steel(0xD4D8E0)), 0, 10, 2, 3.4f, .3f, .04f, .3f, 0, .7f, .2f, .8f, .1f); fan(7, .34f, .56f, 1.7f, (i, x, y, z, way, k, age) -> nut(x, y, z, way.rotateZ(t), k, 0xE4B84A)); }
            // Galar
            case "zacian" -> { orbit(3, .22f, .85f, .6f, .1f, 1.7f, false, blades(0xC8A858, 0x3A80C0)); wind(1, 1.1f, .6f, 0x8CD0F4, 0xFFF0C0); motes(9, 0x9CDCFF, 0xFFE08A);
                float up = since < 1 ? smooth(since * 3.5f) * smooth((1 - since) * 3.5f) : 0; if (up > .01f) { local(0, h * (1.1f + .12f * up), w * .3f); blade(P.x, P.y, P.z, facing().rotateY(TAU * smooth(since)), h * .3f * up, 0xC8A858, 0x3A80C0); } }
            case "zamazenta" -> { orbit(4, .2f, .85f, .5f, .1f, 1.35f, false, shields()); fan(7, .33f, .58f, 1.8f, shields()); motes(9, 0xF08A6A, 0xFFE08A); }
            case "eternatus" -> { for (int j = 0; j < 2; j++) { int arm = j; lamp = world; tube(body, (s, o) -> { float q = t * .8f - (1 - s) * 3; wander(q, arm, 2, 1, .74f, o); o.y += unit * 1.3f * sin(s * 30); }, s -> unit * .4f * (float) Math.pow(sin(PI * clamp(s * .98f + .01f)), .6), 8, 80, -1, (u, v, n, eye) -> matte(mix(0x4A1A6A, 0xF03A6A, .5f + .5f * sin(v * 24 - t * 5)), .6f, 26, .7f, 1, n, eye)); } drift(clouds(0x3A1838, .5f), 0, 12, 2.6f, 4.4f, .3f, .04f, .6f, 0, 2.4f, 0, .5f, .1f); inward(18, .55f, dust(0xFF4A7A, 0xC04AF0)); }
            case "kubfu" -> { wind(1, 1.4f, .7f, 0xF4F4F0, 0xFFFFFF); orbit(3, .35f, .9f, .5f, .15f, .95f, false, (i, x, y, z, way, k, age) -> star(x, y, z, way.rotateZ(t), k, 0xF4D45A)); burst(9, .7f, 2, clouds(0xECE8E0, .55f)); motes(5, 0xFFF0C0); }
            case "urshifu" -> { ink(2); motes(8, 0xF0E8DC, 0xE8C04A); burst(12, .75f, .7f, (i, x, y, z, way, k, age) -> drop(x, y, z, way, k, 1.6f, 0x16161C, 0x5A5A68)); }
            case "zarude" -> { vines(3, 0x4A6A34, 0x6CA848); fall(9, 1.4f, leaves(0x5A9A40, 0x8CC05A)); fan(9, .27f, .58f, 2.2f, out(leaves(0x4A8A38, 0x7CB850))); motes(5, 0xD0F0A0); }
            case "regieleki" -> { sparks(14, 0xFFD82A); comets(2, 2.4f, .85f, 0xFFD42A, 0x5CD8F0); motes(9, 0xFFF08A, 0x7CE4FF); strikes(3, 0xFFD42A); }
            case "regidrago" -> { orbit(6, .16f, .8f, .5f, .24f, 1.1f, true, gems(1.4f, 0xC83A44, 0xF08A6A)); comets(2, 1.1f, .85f, 0xF0484A, 0x6A8CF4); motes(7, 0xFF8A7A);
                // Two rows of fangs close behind it.
                for (int i = 0; since < 1 && i < 14; i++) { float open = smooth(since * 4) * smooth((.98f - since) * 4.5f), s = (i % 7 - 3) / 3f, top = i < 7 ? 1 : -1, gap = h * (.36f - .2f * smooth((since - .35f) * 6)); if (open <= 0) continue; local(s * h * .42f, h * .72f + top * (gap + h * .1f * (1 - s * s)), w * .35f + .1f); gem(P.x, P.y, P.z, facing().rotateZ(top > 0 ? PI : 0), unit * 1.05f * open, 1.9f, 0xF4E4D8); } }
            case "glastrier" -> { grow(5, 16, crystals(3, 0xBCDCF0, 0xF0F8FF)); drift(clouds(0xE8F2FA, .42f), 1, 9, 1.8f, 3.2f, -.15f, .12f, .4f, 0, 2.2f, .3f, .8f, .1f); fall(8, 1.2f, flakes(0xE4F4FF)); }
            case "spectrier" -> { rise(10, 1.8f, flames(0x8A5AE8, 0xE0D0FF)); drift(clouds(0x2A2440, .5f), 2, 11, 2, 3.6f, .3f, .06f, .7f, 0, 2.3f, 0, .5f, .1f); fan(7, .32f, .56f, 3, flames(0x7A4AE0, 0xD8C8FF)); motes(8, 0xB49CFF); }
            case "calyrex" -> { grow(6, 16, flowers()); motes(9, 0x9CF0D0, 0xF0FFE0); orbit(4, .25f, .85f, .7f, .08f, 1, false, gems(1.1f, 0x4AC49A, 0x4A8CE0)); fan(9, .26f, .72f, 1.7f, out(leaves(0x4AA868, 0x9CDC8A))); }
            // Hisui and Paldea
            case "enamorus" -> { orbit(6, .3f, .7f, .15f, .05f, 2.7f, false, clouds(0xF8C4D8, .6f)); fall(9, 1.3f, petals(0xF484AC, 0xFFD4E2)); orbit(3, .3f, .85f, .65f, .12f, .9f, false, (i, x, y, z, way, k, age) -> heart(x, y, z, way, k, 0xF46A94)); grow(3, 10, flowers()); }
            case "wochien" -> { orbit(6, .13f, .8f, .5f, .2f, 1.3f, false, tablets()); fall(9, 1.3f, leaves(0x6A5A34, 0x8A7A44, 0x4A4A2C)); motes(7, 0x9CD86A, 0xB48AE0); fan(7, .3f, .62f, 1.6f, tablets()); }
            case "chienpao" -> { orbit(5, .28f, .82f, .5f, .2f, 1.2f, true, (i, x, y, z, way, k, age) -> { if (i % 2 == 0) blade(x, y, z, way, k, 0xDCE8F0, 0); else gem(x, y, z, way, k, 1.6f, 0xCFEFFF); }); fall(9, 1.2f, flakes(0xF0FAFF)); fan(7, .3f, .58f, 1.8f, blades(0xE4F0F8, 0x8A6A4A)); motes(5, 0xE04A4A, 0xE4F6FF); }
            case "tinglu" -> { orbit(5, .12f, .8f, .4f, .14f, 1.25f, true, rocks(0x6A5648, 0)); orbit(3, .2f, .84f, .62f, .1f, 1.3f, true, hoops(.2f, 0xB08A4A, 0x7A9A7A)); grow(0, 12, (i, x, y, z, way, grown, r) -> { float k = unit * (1.1f + .9f * hash(i, 71)); rock(x, (grown - .55f) * k * 1.2f, z, way, k, i + 3.1f, 0x7A6454, 0, 0); }); motes(6, 0xE8A04A, 0xE05A4A); }
            case "chiyu" -> { orbit(6, .3f, .85f, .55f, .2f, .9f, false, (i, x, y, z, way, k, age) -> { crescent(x, y, z, way.rotateZ(t * .6f + i), k, i % 2 == 0 ? 0x4AB47A : 0xD8F0DC); }); comets(2, 1.6f, 1, 0xFF6A24, 0xFFB03A); rise(6, 1.4f, flames(0xFF5A1C, 0xFFD070)); motes(8, 0xFF9A4A); }
            case "koraidon" -> { fall(8, 1.4f, plumes(0xE0483A, 0x3A6AD0)); comets(1, 1.4f, 1, 0xFFA03A); fan(9, .28f, .56f, 2.7f, out(plumes(0xE8503A, 0xFFC04A, 0x3F78DC))); motes(12, 0xFFB04A, 0xFF6A4A); }
            case "miraidon" -> { orbit(7, .28f, .82f, .5f, .22f, .95f, false, (i, x, y, z, way, k, age) -> cell(x, y, z, way, k, i % 2 == 0 ? 0xA45CF4 : 0x5CE0F0)); sparks(8, 0xA878FF); comets(2, 1.9f, .75f, 0xB06CFF, 0x5CE4F4); motes(7, 0xD0A8FF, 0xA0F4FF); }
            case "okidogi" -> { chain(0x8A3CB4); drift(bubbles(0xB45CE0), 0, 9, 1.8f, 3.2f, .4f, .04f, .4f, 0, .85f, 0, .6f, .1f); burst(10, .7f, 1.5f, rocks(0x5A4A58, 0xC03CE8)); motes(5, 0xC87AF0); }
            case "munkidori" -> { chain(0x8A3CB4); orbit(4, -.5f, .7f, .7f, .15f, .9f, false, orbs(0x5A8CF4, 0xF07AC0)); motes(9, 0x9CB4FF, 0xF0A8E0); burst(9, .8f, .9f, orbs(0x7A6CF4, 0xF07AC0)); }
            case "fezandipiti" -> { chain(0x8A3CB4); fall(7, 1.2f, plumes(0x2E2A34, 0xF07AB0, 0x7AC46A)); fan(7, .32f, .62f, 2.4f, out(plumes(0xF07AB0, 0x34303C, 0x8AD07A))); motes(6, 0xFFB4DC); }
            case "ogerpon" -> { orbit(4, .3f, .85f, .55f, .12f, 1.25f, false, (i, x, y, z, way, k, age) -> { int c = MASKS[i % 4]; badge(x, y, z, way, k, .3f, 26, SHIELD, shiny(c)); gem(x, y, z, way, k * .42f, .9f, mix(c, 0xFFFFFF, .5f)); }); fall(8, 1.2f, leaves(0x5CB048, 0x9CD468)); fan(9, .28f, .68f, 2, out(leaves(0x4CA440, 0x8CCC5C))); motes(7, MASKS); }
            case "pecharunt" -> { orbit(4, .35f, .9f, .5f, .2f, .95f, false, (i, x, y, z, way, k, age) -> sphere(x, y, z, k, shiny(i % 2 == 0 ? 0x9A4AC8 : 0xF0A0C0))); chain(0x7A34A8); fall(6, 1.1f, petals(0xF4A0C0, 0xD078E0)); drift(clouds(0x4A2A64, .45f), 2, 7, 2, 3.4f, .3f, .05f, .6f, 0, 2, 0, .5f, .1f); }
            case "terapagos" -> { orbit(9, .22f, .95f, .5f, .22f, 1, false, (i, x, y, z, way, k, age) -> cell(x, y, z, way, k, TYPES[(i * 2 + 1) % 18])); fan(9, .3f, .85f, 1.6f, (i, x, y, z, way, k, age) -> cell(x, y, z, way, k, TYPES[i * 2 % 18])); rise(8, .75f, glints(0xFFFFFF, 0xA8E4FF, 0xFFD0F0)); }
            default -> { return false; }
        }
        return true;
    }

    private static final int[] MASKS = {0x4FB04A, 0xE8583A, 0x4A90E0, 0xA89C90};

    private static void helix(float s, float half, Vector3f o) {
        float p = s * TAU * .8f + t * .35f, q = s * 26 + t * 1.2f + half, r = w * .78f + .1f + cos(q) * unit * 1.15f;
        o.set(cos(p) * r, h * (.35f + .4f * s) + sin(q) * unit * 1.15f, sin(p) * r);
    }
    /** Pieces of the three golems it made. */
    private static Thing golems() {
        return (i, x, y, z, way, k, age) -> { switch (i % 3) { case 0 -> rock(x, y, z, way, k, i + 1.7f, 0xB08458, 0, 0); case 1 -> gem(x, y, z, way, k, 1.2f, 0xA0E0FF); default -> sphere(x, y, z, k * .7f, steel(0xC8D0DC)); } };
    }
    private static Thing shields() { return (i, x, y, z, way, k, age) -> { badge(x, y, z, way, k, .2f, 28, SHIELD, steel(0xE8C060)); badge(x, y, z, way, k * .74f, .36f, 28, SHIELD, shiny(0xC0384A)); }; }
    private static Thing tablets() { return (i, x, y, z, way, k, age) -> { lamp = world; place(x, y, z, way, k); plain(body, pillow(.4f, 1.05f, .1f, .25f), 20, 8, true, false, (u, v, n, eye) -> matte(mix(0x9A7A4A, 0x6A4E2C, .5f + .5f * sin(u * 40)), .1f, 12, .2f, 1, n, eye)); }; }
    /** Vines wind around it and carry leaves. */
    private static void vines(int n, int rgb, int leaf) {
        for (int k = 0; k < n; k++) {
            int arm = k;
            Path path = (s, o) -> { float a = arm * TAU / n + s * 3.6f + t * .1f, r = w * (.66f + .06f * sin(s * 9 + t * .8f)) + .08f; o.set(cos(a) * r, h * (.04f + (.68f + .18f * moment) * s + .03f * sin(s * 12 + t)), sin(a) * r); };
            lamp = world;
            tube(body, path, s -> unit * .24f * (1.06f - s), 8, 40, -1, (u, v, m, eye) -> matte(rgb, .15f, 12, .3f, 1, m, eye));
            for (int j = 1; j < 8; j++) { path.at(j / 8f, L); leaf(L.x, L.y, L.z, new Quaternionf().rotationYXZ(j * 2.4f + arm + .2f * sin(t + j), -.5f, .2f * sin(t * 1.3f + j)), unit * (1.15f - .06f * j), leaf); }
        }
    }
    /** Strokes of black ink. */
    private static void ink(int n) {
        for (int k = 0; k < n; k++) {
            int arm = k;
            lamp = world;
            ribbon(clear, BAND, 44, (s, o) -> wander(t * 1.1f - (1 - s) * 1.5f, arm, n, 1.2f, .68f, o), s -> unit * 1.05f * (float) Math.pow(sin(PI * clamp((float) Math.sqrt(s) * .98f + .01f)), .8) * (1 + .15f * sin(s * 40)), s -> .95f * smooth(s * 3) * smooth((1 - s) * 9), 0x3A3A42, 0x101014);
        }
    }
    /** The poisonous chain that binds three of them. */
    private static void chain(int rgb) {
        int n = 26;
        for (int i = 0; i < n; i++) {
            float a = i * .15f + t * .3f, r = w * .7f + .1f, y = h * (.5f + .13f * sin(a * 1.5f)), x = cos(a) * r, z = sin(a) * r;
            lamp = world;
            ring(body, x, y, z, new Quaternionf().rotationY(-a + PI / 2).rotateX(i % 2 * PI / 2), Math.min(unit * .62f, r * .1f), .24f, steel(mix(rgb, 0xE8B0FF, .25f + .25f * sin(i * .6f - t * 4))));
        }
    }
}