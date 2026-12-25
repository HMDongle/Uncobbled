package holdmydongle.uncobbled;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.class_2338;
import net.minecraft.class_286;
import net.minecraft.class_289;
import net.minecraft.class_290;
import net.minecraft.class_293;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_4184;
import net.minecraft.class_757;
import net.minecraft.class_761;
import net.minecraft.class_765;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;

/** Draws what surrounds Exalted Pokemon: smooth, lit shapes and soft light. Everything follows from the time, so nothing is stored. Motes decides what is shown. */
final public class Aura {
    /** Pictures on the sheets, four in a row. The last two rows are one long picture each. */
    static final int GLOW = 0, STAR = 1, BAND = 2, CORE = 3, FLAME = 4, FEATHER = 8, PETAL = 9, LEAF = 10, SNOW = 11, MOTE = 12, PLAIN = 13, PUFF = 14, SCALE = 15, BASALT = 16, MOON = 20;
    static final float ROW = 1 / 6f, TAU = (float) (Math.PI * 2);
    private static final class_2960 LIGHT = class_2960.method_60655("uncobbled", "textures/aura_light.png"), SOLID = class_2960.method_60655("uncobbled", "textures/aura_solid.png");
    /** Ticks between two signature moments, and how long one lasts. */
    static final int EVERY = 180, LONG = 64;
    static final int FULL = 0xF000F0;

    /** Corners waiting to be drawn: x y z u v, the colour and the light that falls on them. */
    static final class Sheet {
        float[] at = new float[20480];
        int[] color = new int[4096], lit = new int[4096];
        int n;
        void corner(float x, float y, float z, float u, float v, int c) {
            if (n == color.length) { color = java.util.Arrays.copyOf(color, n * 2); lit = java.util.Arrays.copyOf(lit, n * 2); at = java.util.Arrays.copyOf(at, at.length * 2); }
            int i = n * 5;
            at[i] = x; at[i + 1] = y; at[i + 2] = z; at[i + 3] = u; at[i + 4] = v;
            lit[n] = lamp; color[n++] = c;
        }
    }
    /** Solid bodies, things with cut out edges, clear things such as water, and light. Drawn in this order. */
    static final Sheet body = new Sheet(), cut = new Sheet(), clear = new Sheet(), light = new Sheet();
    /** Light for what is drawn next: that of the world, or FULL for what shines by itself. */
    static int lamp = FULL, world = FULL;
    static final Vector3f right = new Vector3f(), up = new Vector3f();
    private static final Vector3f a = new Vector3f(), b = new Vector3f(), c = new Vector3f(), d = new Vector3f();
    private static boolean done;
    private static float soft;

    // The Pokemon being drawn: its feet relative to the camera, size, time in seconds, facing, and strength of the moment.
    static float ox, oy, oz, w, h, t, yaw, moment, since, dim, far;
    static int main, second, seed;

    private Aura() {}

    /** Some renderers draw particles twice a frame. */
    public static void newFrame() { done = false; Alpha.newFrame(); }

    public static void draw(class_765 lightmap, class_4184 camera, float delta) {
        var client = class_310.method_1551();
        if (client.field_1687 == null || Shaders.shadows()) return;
        // The eyes are only known once the Pokemon were drawn, which can be after the first round of particles.
        boolean eyes = Alpha.ready();
        if (done && !eyes) return;
        var near = done ? java.util.List.<com.cobblemon.mod.common.entity.pokemon.PokemonEntity>of() : Exalted.near(client);
        done = true;
        if (near.isEmpty() && !eyes) return;
        body.n = cut.n = clear.n = light.n = 0;
        // Shader packs add their own bloom, which would turn the colours white.
        soft = Shaders.active() ? .42f : 1;
        var eye = camera.method_19326();
        right.set(camera.method_35689()).negate();
        up.set(camera.method_19336());
        for (var e : near) {
            ox = (float) (class_3532.method_16436(delta, e.field_6014, e.method_23317()) - eye.field_1352);
            oy = (float) (class_3532.method_16436(delta, e.field_6036, e.method_23318()) - eye.field_1351);
            oz = (float) (class_3532.method_16436(delta, e.field_5969, e.method_23321()) - eye.field_1350);
            w = Exalted.width(e);
            // Very flat Pokemon such as Kyogre still get something above them.
            h = Math.max(Exalted.height(e), w * .62f);
            // Giants stand taller and wider than they measure at rest.
            float giant = class_3532.method_15363((h - 2.5f) / 3, 0, 1);
            h *= 1 + .22f * giant; w *= 1 + .14f * giant;
            far = (float) Math.sqrt(ox * ox + oz * oz);
            seed = e.method_5628();
            int ticks = Math.floorMod(e.field_6012 + seed * 37, EVERY * 1000);
            t = (ticks + delta) / 20f;
            since = (ticks % EVERY + delta) / LONG;
            moment = since < 1 ? (float) Math.sin(Math.PI * since) : 0;
            yaw = class_3532.method_17821(delta, e.field_6220, e.field_6283) * TAU / 360;
            dim = Math.min(1, (e.field_6012 + delta - 10) / 20) * Exalted.strength(client, e) * class_3532.method_15363((48 - far) / 10, 0, 1);
            if (dim <= 0) continue;
            int[] own = Exalted.colors(e);
            main = own[0]; second = own[1];
            world = class_761.method_23794(client.field_1687, class_2338.method_49637(e.method_23317(), e.method_23318() + h * .5f, e.method_23321()));
            Motes.draw(e);
        }
        if (eyes) Alpha.draw(eye.field_1352, eye.field_1351, eye.field_1350);
        lamp = FULL;
        lightmap.method_3316();
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(true);
        flush(body, SOLID);
        flush(cut, SOLID);
        RenderSystem.depthMask(false);
        flush(clear, SOLID);
        // Light on a bright sky keeps its colour this way instead of turning white. Shader packs take care of that themselves.
        RenderSystem.blendFunc(GlStateManager.class_4535.ONE, Shaders.active() ? GlStateManager.class_4534.ONE : GlStateManager.class_4534.ONE_MINUS_SRC_COLOR);
        flush(light, LIGHT);
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        lightmap.method_3315();
    }

    private static void flush(Sheet s, class_2960 picture) {
        if (s.n == 0) return;
        refine(class_310.method_1551().method_1531().method_4619(picture).method_4624());
        RenderSystem.setShader(class_757::method_34546);
        RenderSystem.setShaderTexture(0, picture);
        var out = class_289.method_1348().method_60827(class_293.class_5596.field_27382, class_290.field_1584);
        for (int i = 0, k = 0; i < s.n; i++, k += 5) out.method_22912(s.at[k], s.at[k + 1], s.at[k + 2]).method_22913(s.at[k + 3], s.at[k + 4]).method_39415(s.color[i]).method_60803(s.lit[i]);
        class_286.method_43433(out.method_60800());
    }

    /** Smooth pictures instead of the game's hard pixels, near and far. Done again after the pictures were reloaded. */
    private static void refine(int texture) {
        RenderSystem.bindTexture(texture);
        if (GL11.glGetTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER) == GL11.GL_LINEAR_MIPMAP_LINEAR) return;
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 2);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, 2);
        GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
    }

    // ---- small helpers

    static float hash(int i, int k) {
        int x = i * 374761393 + k * 668265263 + seed * 69069;
        x = (x ^ x >>> 13) * 1274126177;
        return ((x ^ x >>> 16) & 0xFFFFFF) / 16777216f;
    }
    static float sin(float v) { return (float) Math.sin(v); }
    static float cos(float v) { return (float) Math.cos(v); }
    static float bump(float u) { return u <= 0 || u >= 1 ? 0 : sin((float) Math.PI * u); }
    static float clamp(float u) { return u < 0 ? 0 : Math.min(u, 1); }
    static float smooth(float u) { u = clamp(u); return u * u * (3 - 2 * u); }

    static int mix(int x, int y, float u) {
        int r = 0;
        for (int s = 0; s <= 16; s += 8) r |= Math.round((x >> s & 255) * (1 - u) + (y >> s & 255) * u) << s;
        return r;
    }
    /** Light gets weaker by getting darker, everything else by getting thinner. */
    static int lit(int rgb, float k) {
        k = clamp(k * dim) * soft;
        return 0xFF000000 | Math.round((rgb >> 16 & 255) * k) << 16 | Math.round((rgb >> 8 & 255) * k) << 8 | Math.round((rgb & 255) * k);
    }
    static int cover(int rgb, float k) { return Math.round(clamp(k * dim) * 255) << 24 | rgb & 0xFFFFFF; }

    /** A soft picture that faces the player. x y z count from the Pokemon's feet. */
    static void sprite(Sheet s, int cell, float x, float y, float z, float sx, float sy, float turn, int color) {
        float co = cos(turn), si = sin(turn), u = cell % 4 * .25f, v = cell / 4 * ROW, e = .005f;
        a.set(right).mul(co).add(up.x * si, up.y * si, up.z * si).mul(sx);
        b.set(up).mul(co).sub(right.x * si, right.y * si, right.z * si).mul(sy);
        x += ox; y += oy; z += oz;
        s.corner(x - a.x - b.x, y - a.y - b.y, z - a.z - b.z, u + e, v + ROW - e, color);
        s.corner(x + a.x - b.x, y + a.y - b.y, z + a.z - b.z, u + .25f - e, v + ROW - e, color);
        s.corner(x + a.x + b.x, y + a.y + b.y, z + a.z + b.z, u + .25f - e, v + e, color);
        s.corner(x - a.x + b.x, y - a.y + b.y, z - a.z + b.z, u + e, v + e, color);
    }

    interface Path { void at(float s, Vector3f out); }
    interface Shape { float of(float s); }

    /** A band along a path, always turned towards the player. s runs from 0 at the tail to 1 at the head. */
    static void ribbon(Sheet sheet, int cell, int steps, Path path, Shape wide, Shape strength, int tail, int head) {
        float u = cell % 4 * .25f + .12f, v0 = cell / 4 * ROW + .003f, v1 = v0 + ROW - .006f;
        float lx = 0, ly = 0, lz = 0, rx = 0, ry = 0, rz = 0;
        int old = 0;
        path.at(0, c);
        for (int i = 0; i <= steps; i++) {
            float s = (float) i / steps;
            path.at(Math.min(1, s + 1f / steps), d);
            if (i == steps) { path.at(s - 1f / steps, a); d.set(c).mul(2).sub(a); }
            float x = c.x + ox, y = c.y + oy, z = c.z + oz;
            a.set(d).sub(c).cross(x, y, z).normalize(wide.of(s));
            if (!a.isFinite()) a.set(0);
            float k = strength.of(s);
            int rgb = mix(tail, head, s), color = sheet == light ? lit(rgb, k) : cover(rgb, k);
            float px = x - a.x, py = y - a.y, pz = z - a.z, qx = x + a.x, qy = y + a.y, qz = z + a.z;
            if (i > 0) {
                sheet.corner(lx, ly, lz, u, v0, old); sheet.corner(rx, ry, rz, u, v1, old);
                sheet.corner(qx, qy, qz, u, v1, color); sheet.corner(px, py, pz, u, v0, color);
            }
            lx = px; ly = py; lz = pz; rx = qx; ry = qy; rz = qz; old = color;
            c.set(d);
        }
    }

    // ---- smooth, lit surfaces

    /** Where the light comes from. */
    static final Vector3f SUN = new Vector3f(.36f, .8f, -.48f).normalize();

    interface Surface { void at(float u, float v, Vector3f out); }
    /** The colour of a spot, given its place on the surface, the way it faces and the way to the player. */
    interface Skin { int of(float u, float v, Vector3f n, Vector3f eye); }

    private static final Vector3f put = new Vector3f(), n = new Vector3f(), e1 = new Vector3f(), e2 = new Vector3f(), eye = new Vector3f();
    private static final Quaternionf way = new Quaternionf();
    private static float px, py, pz, scale;
    private static float[] spots = new float[1024];

    /** Place, direction and size of the next surfaces. */
    static void place(float x, float y, float z, Quaternionf q, float k) { px = x + ox; py = y + oy; pz = z + oz; way.set(q); scale = k * Math.min(1, dim); }

    /**
     * Draws a surface as a net of nu by nv pieces that is shaded smoothly across.
     * ring: u runs around and meets itself. ball: only the side towards the player shows.
     */
    static void net(Sheet s, Surface f, int nu, int nv, float u0, float v0, float u1, float v1, boolean ring, boolean ball, Skin skin) {
        if (scale < .003f) return;
        int row = nu + 1, all = row * (nv + 1);
        if (spots.length < all * 4) spots = new float[all * 4];
        for (int j = 0, i = 0; j <= nv; j++) for (int k = 0; k <= nu; k++, i += 4) {
            f.at((float) k / nu, (float) j / nv, put);
            way.transform(put.mul(scale));
            spots[i] = put.x + px; spots[i + 1] = put.y + py; spots[i + 2] = put.z + pz;
        }
        for (int j = 0; j <= nv; j++) for (int k = 0; k <= nu; k++) {
            int i = (j * row + k) * 4, l = (j * row + (k > 0 ? k - 1 : ring ? nu - 1 : 0)) * 4, r = (j * row + (k < nu ? k + 1 : ring ? 1 : nu)) * 4, q = (Math.max(0, j - 1) * row + k) * 4, p = (Math.min(nv, j + 1) * row + k) * 4;
            e1.set(spots[r] - spots[l], spots[r + 1] - spots[l + 1], spots[r + 2] - spots[l + 2]);
            e2.set(spots[p] - spots[q], spots[p + 1] - spots[q + 1], spots[p + 2] - spots[q + 2]);
            e1.cross(e2, n).normalize();
            if (!n.isFinite()) n.set(0, 1, 0);
            eye.set(-spots[i], -spots[i + 1], -spots[i + 2]).normalize();
            boolean hidden = false;
            if (ball) { if (n.x * (spots[i] - px) + n.y * (spots[i + 1] - py) + n.z * (spots[i + 2] - pz) < 0) n.negate(); hidden = n.dot(eye) < -.25f; }
            else if (n.dot(eye) < 0) n.negate();
            colors(all)[i / 4] = hidden ? 0 : skin.of((float) k / nu, (float) j / nv, n, eye);
        }
        for (int j = 0; j < nv; j++) for (int k = 0; k < nu; k++) {
            int i = j * row + k;
            if ((shades[i] | shades[i + 1] | shades[i + row] | shades[i + row + 1]) >>> 24 == 0) continue;
            float ua = u0 + (u1 - u0) * k / nu, ub = u0 + (u1 - u0) * (k + 1) / nu, va = v0 + (v1 - v0) * j / nv, vb = v0 + (v1 - v0) * (j + 1) / nv;
            corner(s, i, ua, va); corner(s, i + 1, ub, va); corner(s, i + row + 1, ub, vb); corner(s, i + row, ua, vb);
        }
    }
    private static int[] shades = new int[256];
    private static int[] colors(int all) { return shades.length < all ? shades = new int[all] : shades; }
    private static void corner(Sheet s, int i, float u, float v) { s.corner(spots[i * 4], spots[i * 4 + 1], spots[i * 4 + 2], u, v, shades[i]); }

    /** Nets with one plain colour, or with one of the pictures. */
    static void plain(Sheet s, Surface f, int nu, int nv, boolean ring, boolean ball, Skin skin) { float u = PLAIN % 4 * .25f + .125f, v = PLAIN / 4 * ROW + ROW / 2; net(s, f, nu, nv, u, v, u, v, ring, ball, skin); }
    static void picture(Sheet s, int cell, Surface f, int nu, int nv, Skin skin) { float u = cell % 4 * .25f + .004f, v = cell / 4 * ROW + .003f; net(s, f, nu, nv, u, v + ROW - .006f, u + .242f, v, false, false, skin); }

    /** Pieces a round thing needs at its size on the screen. */
    static int fine(int most, float size) { return Math.max(6, Math.min(most, Math.round(most * (.35f + 9 * size / Math.max(1, far))))); }

    private static int tone(float r, float g, float b, float alpha) { return Math.round(clamp(alpha) * 255) << 24 | Math.min(255, Math.max(0, (int) r)) << 16 | Math.min(255, Math.max(0, (int) g)) << 8 | Math.min(255, Math.max(0, (int) b)); }
    static float shine(Vector3f n, Vector3f eye, float power) {
        float x = SUN.x + eye.x, y = SUN.y + eye.y, z = SUN.z + eye.z;
        return (float) Math.pow(Math.max(0, (n.x * x + n.y * y + n.z * z) / Math.sqrt(x * x + y * y + z * z)), power);
    }
    static float edge(Vector3f n, Vector3f eye) { float f = 1 - Math.abs(n.dot(eye)); return f * f * f; }

    /** An ordinary surface: soft daylight, a highlight and a little light around the edge. */
    static int matte(int rgb, float gloss, float power, float rim, float alpha, Vector3f n, Vector3f eye) {
        float day = .74f + .3f * n.dot(SUN), extra = 255 * gloss * shine(n, eye, power), at = rim * edge(n, eye);
        float r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        return tone(r * day + extra + (r * .5f + 128) * at, g * day + extra + (g * .5f + 128) * at, b * day + extra + (b * .5f + 128) * at, alpha);
    }
    /** Polished metal mirrors a bright sky and a dark ground. */
    static int metal(int rgb, Vector3f n, Vector3f eye) {
        float up = 2 * n.dot(eye) * n.y - eye.y, sky = .5f + .62f * smooth(up * 2.2f + .45f) + .18f * edge(n, eye), extra = 230 * shine(n, eye, 60);
        return tone((rgb >> 16 & 255) * sky + extra, (rgb >> 8 & 255) * sky + extra, (rgb & 255) * sky + extra, 1);
    }
    /** Water and glass: clear in the middle, bright along the edge. */
    static int water(int deep, int pale, Vector3f n, Vector3f eye) {
        float rim = (float) Math.pow(1 - Math.abs(n.dot(eye)), 1.6), spot = shine(n, eye, 70);
        int c = mix(deep, pale, clamp(rim * .9f + .25f * Math.max(0, n.y)));
        return tone((c >> 16 & 255) + 255 * spot, (c >> 8 & 255) + 255 * spot, (c & 255) + 255 * spot, .34f + .56f * rim + spot);
    }

    /** A smooth tube along a path that is given from the Pokemon's feet. */
    static void tube(Sheet s, Path path, Shape thick, int sides, int steps, int cell, Skin skin) {
        place(0, 0, 0, STILL, 1);
        scale = 1;
        Vector3f at = new Vector3f(), along = new Vector3f(), across = new Vector3f(), over = new Vector3f();
        float[] old = {-1, 0};
        Surface f = (u, v, o) -> {
            if (v != old[0]) {
                old[0] = v; old[1] = thick.of(v) * Math.min(1, dim);
                path.at(Math.max(0, v - .012f), over); path.at(Math.min(1, v + .012f), along); along.sub(over).normalize();
                path.at(v, at);
                across.set(along).cross(.13f, 1, .21f).normalize(); across.cross(along, over).normalize();
            }
            float q = u * TAU, x = cos(q) * old[1], y = sin(q) * old[1];
            o.set(at).add(across.x * x + over.x * y, across.y * x + over.y * y, across.z * x + over.z * y);
        };
        if (cell < 0) plain(s, f, sides, steps, true, false, skin);
        else { float u = cell % 4 * .25f + .002f, v = cell / 4 * ROW + .001f; net(s, f, sides, steps, u, v, u + .246f, v + ROW - .002f, true, false, skin); }
    }
    static final Quaternionf STILL = new Quaternionf();
}