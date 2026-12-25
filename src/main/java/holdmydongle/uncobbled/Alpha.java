package holdmydongle.uncobbled;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CobblemonInstance;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CompiledModel;
import gg.generations.rarecandy.renderer.components.MeshObject;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import org.joml.Vector3f;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import static holdmydongle.uncobbled.Aura.*;

/** The red eyes of Alpha Pokemon. Skins paints the eyes themselves, this adds the flames that rise from them, the soft light around them and the wisp they leave behind. */
public final class Alpha {
    private static final Pattern EYE = Pattern.compile("Eye|(?:^|[^a-z])[lr]?eye|eyes|Iris|(?:^|_)iris|[pP]upil"), OTHER = Pattern.compile("(?i)lid|brow|lash|skin|^eff|_eff");
    private static final int DEEP = 0xFF1208, WARM = 0xFF5A38, FIRE = 0xE8180A, HEART = 0xFF8A3C, KEPT = 48, REACH = 56;
    private static final float LASTS = .62f;

    /** Some of the points of one eye, and half its size in the model's own measure. */
    private record Eye(MeshData mesh, int[] points, float size) {}
    /** One eye in the world: where it was during the last moments, newest at now. */
    private static final class Trace {
        final double[] at = new double[KEPT * 3];
        final float[] when = new float[KEPT];
        int now = -1, count;
        float size, facing;
    }
    private static final class Seen { PokemonEntity who; Trace[] eyes; int frame; }

    private static final Map<CompiledModel, Map<String, List<Eye>>> EYES = new WeakHashMap<>();
    private static final Map<Integer, Seen> SEEN = new HashMap<>();
    /** For models whose eyes are part of the body: x y z of each and half its size. */
    private static Map<String, float[][]> marked;
    private static final Vector3f trail = new Vector3f();
    private static PokemonEntity drawing;
    /** The present frame, the last one with eyes on show, and the one whose eyes are drawn now. */
    private static int frame, shown, from;
    private static float clock;
    private static long last;

    private Alpha() {}

    static boolean is(Set<String> aspects) { return aspects != null && aspects.contains("alpha_eyes") && Settings.get().alphaEyes; }

    static boolean eye(String material) { return material != null && EYE.matcher(material).find() && !OTHER.matcher(material).find(); }

    static void newFrame() {
        frame++;
        long now = System.nanoTime();
        // Counting up from the start keeps the numbers small enough to stay exact.
        clock += Math.min(.25f, (now - last) / 1e9f);
        if (clock > 4000) { clock = 0; SEEN.clear(); }
        last = now;
        SEEN.values().removeIf(s -> frame - s.frame > 3);
    }

    public static void drawing(PokemonEntity e) {
        drawing = e != null && is(e.getAspects()) && !e.method_5767() && e.getBeamMode() == 0 ? e : null;
    }

    static void release(CompiledModel model) { EYES.remove(model); }

    /** Called while a smooth model is drawn in the world: takes note of where its eyes are right now. */
    public static void measure(CompiledModel model, CobblemonInstance instance) {
        var e = drawing;
        if (e == null || Shaders.shadows()) return;
        var client = class_310.method_1551();
        if (e.method_5858(client.field_1724) > REACH * REACH) return;
        var eyes = EYES.computeIfAbsent(model, m -> new HashMap<>()).computeIfAbsent(instance.variant(), v -> find(model, instance));
        if (eyes.isEmpty()) return;
        var seen = SEEN.computeIfAbsent(e.method_5628(), id -> new Seen());
        // Some renderers draw everything twice.
        if (seen.frame == frame) return;
        if (seen.eyes == null || seen.eyes.length != eyes.size()) {
            seen.eyes = new Trace[eyes.size()];
            for (int i = 0; i < seen.eyes.length; i++) seen.eyes[i] = new Trace();
        }
        seen.who = e;
        seen.frame = frame;
        var root = instance.transformationMatrix();
        EntityMesh.loadBones(instance, root);
        float scale = root.getColumn(1, new Vector3f()).length();
        class_243 camera = client.field_1773.method_19418().method_19326();
        float[] out = new float[6];
        for (int i = 0; i < seen.eyes.length; i++) {
            Eye eye = eyes.get(i);
            EntityMesh.spot(eye.mesh, eye.points, out);
            Trace t = seen.eyes[i];
            t.size = eye.size * scale;
            float away = (float) Math.sqrt(out[0] * out[0] + out[1] * out[1] + out[2] * out[2]);
            t.facing = -(out[0] * out[3] + out[1] * out[4] + out[2] * out[5]) / Math.max(1e-4f, away);
            double x = out[0] + camera.field_1352, y = out[1] + camera.field_1351, z = out[2] + camera.field_1350;
            if (t.now >= 0) {
                int o = t.now * 3;
                double dx = x - t.at[o], dy = y - t.at[o + 1], dz = z - t.at[o + 2];
                // It was moved from somewhere else entirely.
                if (dx * dx + dy * dy + dz * dz > 9) { t.now = -1; t.count = 0; }
            }
            // Many frames a second would fill the memory with points that are nearly the same.
            boolean step = t.now < 0 || t.count < 2 || clock - t.when[Math.floorMod(t.now - 1, KEPT)] > LASTS / (KEPT - 6);
            if (step) { t.now = (t.now + 1) % KEPT; t.count = Math.min(KEPT, t.count + 1); }
            t.at[t.now * 3] = x; t.at[t.now * 3 + 1] = y; t.at[t.now * 3 + 2] = z;
            t.when[t.now] = clock;
        }
    }

    /** Whether there are eyes that still need their light in this frame. Where particles only come before the Pokemon, those of the last frame are used. */
    static boolean ready() {
        if (shown == frame || SEEN.isEmpty()) return false;
        from = frame;
        if (any()) return true;
        from = frame - 1;
        return shown < frame - 2 && any();
    }
    private static boolean any() {
        for (Seen s : SEEN.values()) if (s.frame == from) return true;
        return false;
    }

    /** Draws the light of every eye seen in this frame. The camera is at ex ey ez. */
    static void draw(double ex, double ey, double ez) {
        lamp = FULL;
        shown = frame;
        for (Seen s : SEEN.values()) {
            if (s.frame != from) continue;
            seed = s.who.method_5628();
            double mx = 0, my = 0, mz = 0;
            for (Trace e : s.eyes) { int o = e.now * 3; mx += e.at[o] / s.eyes.length; my += e.at[o + 1] / s.eyes.length; mz += e.at[o + 2] / s.eyes.length; }
            for (int i = 0; i < s.eyes.length; i++) {
                Trace e = s.eyes[i];
                int o = e.now * 3;
                // How far this eye is to the side of the face, as the player sees it.
                float side = (float) ((e.at[o] - mx) * right.x + (e.at[o + 1] - my) * right.y + (e.at[o + 2] - mz) * right.z) / Math.max(.03f, e.size * 2);
                glow(e, i, class_3532.method_15363(side, -1, 1), ex, ey, ez);
            }
        }
    }

    private static void glow(Trace e, int which, float outer, double ex, double ey, double ez) {
        int o = e.now * 3;
        ox = (float) (e.at[o] - ex); oy = (float) (e.at[o + 1] - ey); oz = (float) (e.at[o + 2] - ez);
        far = (float) Math.sqrt(ox * ox + oy * oy + oz * oz);
        float near = class_3532.method_15363((REACH - far) / 12, 0, 1), k = class_3532.method_15363(e.size, .035f, .42f);
        // Light fades as the eye turns away, and breathes a little.
        float seen = smooth(e.facing * 1.6f + .45f), breath = .9f + .1f * sin(clock * 2.3f + hash(which / 2, 5) * TAU);
        dim = near * breath;
        if (dim <= 0) return;
        // The wisp streams up and back from where the eye has been.
        float side = hash(which, 3) * TAU, lift = .16f + 1.5f * k;
        ribbon(light, BAND, 14, (u, out) -> {
            float ago = (1 - u) * LASTS;
            past(e, ago, out);
            float sway = sin(clock * 3.1f + side - ago * 9) * k * .55f * (1 - u);
            out.add(sway, lift * ago * (1 + ago), sway * .6f);
        }, u -> k * (.12f + .5f * u * u), u -> .62f * u * u * smooth((1 - u) * 9), DEEP, WARM);
        float strong = dim;
        dim = strong * (.4f + .6f * seen);
        flames(e, which, outer, k);
        if (seen <= 0) return;
        dim = strong;
        // A little towards the player, so that the head does not cut the light off.
        float pull = Math.min(.3f, k * 1.1f / Math.max(.2f, far)), x = -ox * pull, y = -oy * pull, z = -oz * pull;
        dim *= seen;
        sprite(light, GLOW, x, y, z, k * 3.1f, k * 2.5f, 0, lit(DEEP, .42f));
        sprite(light, GLOW, x, y, z, k * 1.5f, k * 1.2f, 0, lit(WARM, .28f));
    }

    /** Three tongues of fire. They sweep towards the outside of the face and stay behind when the head moves. */
    private static void flames(Trace e, int which, float outer, float k) {
        past(e, .16f, trail);
        float drag = trail.dot(right) / (k * 5), pull = Math.min(.3f, k * 1.3f / Math.max(.2f, far));
        for (int i = 0; i < 3; i++) {
            int id = which * 3 + i;
            // The first one is tall, the others lick at its sides.
            float big = (i == 0 ? 1 : .62f + .12f * hash(id, 7)) * (1 + .1f * sin(clock * 5.3f + id * 2.1f)), wide = k * 1.75f * big, high = k * 2.7f * big;
            float lean = class_3532.method_15363(outer * .38f + drag + (i == 0 ? 0 : i == 1 ? .3f : -.26f) + .09f * sin(clock * 3.7f + id * 1.9f), -1.15f, 1.15f);
            float foot = (i == 0 ? outer * .25f : i == 1 ? .42f : -.42f) * k, f = clock * (6.2f + hash(id, 9)) + id * 1.37f, u = f - (float) Math.floor(f);
            // The picture is placed by its middle, but it has to stand on the eye and turn around its foot.
            float across = foot + sin(lean) * high * .8f, over = cos(lean) * high * .8f - k * .15f;
            float x = right.x * across + up.x * over - ox * pull, y = right.y * across + up.y * over - oy * pull, z = right.z * across + up.z * over - oz * pull;
            for (int j = 0; j < 2; j++) {
                int cell = FLAME + Math.floorMod((int) Math.floor(f) + j, 4);
                float p = smooth(j == 0 ? 1 - u : u);
                sprite(clear, cell, x, y, z, wide, high, -lean, cover(FIRE, .85f * p));
                sprite(light, cell, x, y, z, wide, high, -lean, lit(FIRE, .7f * p));
                sprite(light, cell, x - right.x * sin(lean) * high * .2f - up.x * cos(lean) * high * .2f, y - right.y * sin(lean) * high * .2f - up.y * cos(lean) * high * .2f, z - right.z * sin(lean) * high * .2f - up.z * cos(lean) * high * .2f, wide * .6f, high * .72f, -lean, lit(HEART, .6f * p));
            }
        }
    }

    /** How far from its present place the eye was this many seconds ago. */
    private static void past(Trace e, float ago, Vector3f out) {
        int newest = e.now, a = newest, b = newest;
        for (int i = 1; i < e.count; i++) {
            b = Math.floorMod(newest - i, KEPT);
            if (clock - e.when[b] >= ago) break;
            a = b;
        }
        float ta = clock - e.when[a], tb = clock - e.when[b], u = tb - ta < 1e-5f ? 0 : clamp((ago - ta) / (tb - ta));
        int o = newest * 3, p = a * 3, q = b * 3;
        out.set((float) (e.at[p] + (e.at[q] - e.at[p]) * u - e.at[o]), (float) (e.at[p + 1] + (e.at[q + 1] - e.at[p + 1]) * u - e.at[o + 1]), (float) (e.at[p + 2] + (e.at[q + 2] - e.at[p + 2]) * u - e.at[o + 2]));
    }

    // ---- finding the eyes of a model

    private static List<Eye> find(CompiledModel model, CobblemonInstance instance) {
        var out = new ArrayList<Eye>();
        String path = model.getName().method_12832();
        float[][] known = marked().get(path.substring(path.lastIndexOf('/') + 1).replace(".pk", ""));
        var parts = new ArrayList<MeshData>();
        for (MeshObject object : model.renderObject.objects) {
            if (object == null || !object.isReady() || object.shouldRender(instance) || !(object.model instanceof Holders.CpuMesh holder)) continue;
            var material = object.getMaterial(instance.variant());
            MeshData mesh = holder.uncobbled$mesh();
            if (material == null || mesh == null) continue;
            parts.add(mesh);
            if (eye(material.getMaterialName())) for (int[] group : pieces(mesh)) add(out, mesh, group);
        }
        if (out.isEmpty() && known != null) for (float[] eye : known) mark(out, parts, eye);
        // An eye is often made of several layers that sit in the same place.
        out.sort((a, b) -> Float.compare(b.size, a.size));
        var apart = new ArrayList<Eye>();
        for (Eye e : out) if (apart.size() < 6 && apart.stream().noneMatch(o -> middle(o).distance(middle(e)) < o.size * 1.15f)) apart.add(e);
        if (!apart.isEmpty()) apart.removeIf(e -> e.size < apart.getFirst().size * .3f);
        return apart;
    }

    /** The few points of the body that are closest to where an eye should be. */
    private static void mark(List<Eye> out, List<MeshData> parts, float[] eye) {
        MeshData best = null;
        int at = 0;
        float least = Float.MAX_VALUE;
        for (MeshData mesh : parts) for (int i = 0; i < mesh.count; i++) {
            float x = mesh.position[i * 3] - eye[0], y = mesh.position[i * 3 + 1] - eye[1], z = mesh.position[i * 3 + 2] - eye[2], d = x * x + y * y + z * z;
            if (d < least) { least = d; best = mesh; at = i; }
        }
        if (best != null) out.add(new Eye(best, new int[] {at}, eye[3]));
    }

    private static Vector3f middle(Eye e) {
        var m = new Vector3f();
        for (int i : e.points) m.add(e.mesh.position[i * 3], e.mesh.position[i * 3 + 1], e.mesh.position[i * 3 + 2]);
        return m.div(e.points.length);
    }

    private static void add(List<Eye> out, MeshData mesh, int[] all) {
        if (all.length < 3) return;
        float[][] sorted = new float[3][all.length];
        for (int i = 0; i < all.length; i++) for (int c = 0; c < 3; c++) sorted[c][i] = mesh.position[all[i] * 3 + c];
        float[] span = new float[3];
        for (int c = 0; c < 3; c++) { Arrays.sort(sorted[c]); span[c] = sorted[c][all.length - 1] - sorted[c][0]; }
        Arrays.sort(span);
        int most = Math.min(24, all.length);
        int[] some = new int[most];
        for (int i = 0; i < most; i++) some[i] = all[(int) ((long) i * all.length / most)];
        out.add(new Eye(mesh, some, (span[1] + span[2]) / 4));
    }

    /** The separate pieces of a mesh. Corners in the same place belong together even when they are stored twice. */
    private static List<int[]> pieces(MeshData mesh) {
        int[] group = new int[mesh.count];
        var place = new HashMap<List<Float>, Integer>();
        for (int i = 0; i < group.length; i++) {
            Integer same = place.putIfAbsent(List.of(mesh.position[i * 3], mesh.position[i * 3 + 1], mesh.position[i * 3 + 2]), i);
            group[i] = same == null ? i : same;
        }
        for (int f = 0; f < mesh.face.length; f += 4) for (int c = 1; c < 4; c++) join(group, mesh.face[f], mesh.face[f + c]);
        var made = new HashMap<Integer, List<Integer>>();
        for (int i = 0; i < group.length; i++) made.computeIfAbsent(root(group, i), k -> new ArrayList<>()).add(i);
        return made.values().stream().map(l -> l.stream().mapToInt(i -> i).toArray()).toList();
    }
    private static int root(int[] g, int i) { while (g[i] != i) i = g[i] = g[g[i]]; return i; }
    private static void join(int[] g, int a, int b) { a = root(g, a); b = root(g, b); if (a != b) g[Math.max(a, b)] = Math.min(a, b); }

    private static Map<String, float[][]> marked() {
        if (marked != null) return marked;
        marked = Map.of();
        try (var in = Alpha.class.getResourceAsStream("/uncobbled/eyes.json")) {
            if (in != null) marked = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<Map<String, float[][]>>() {}.getType());
        } catch (Exception broken) {
            Skins.LOG.warn("Could not read where the eyes are", broken);
        }
        return marked;
    }
}
