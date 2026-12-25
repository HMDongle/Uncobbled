package holdmydongle.uncobbled;

import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CobblemonInstance;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CompiledModel;
import net.minecraft.class_4597;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Draws smooth models in menus and as items, sized to fill the space the flat picture had. */
public final class MenuDraw {
    /** base maps the picture's own space to the screen. The model fills a square around x, y with the given half size. */
    private static final class Frame {
        Matrix4f base;
        float x, y, half;
        class_4597 source;
        boolean drawn;
    }

    private record Fit(Vector3f middle, float scale, Vector3f span) {}
    private static final Map<CompiledModel, Map<String, Fit>> FITS = new WeakHashMap<>();
    private static Frame frame;

    private MenuDraw() {}

    public static void begin(Matrix4f base, float x, float y, float half, class_4597 source) {
        frame = new Frame();
        frame.base = new Matrix4f(base);
        frame.x = x; frame.y = y; frame.half = half;
        frame.source = source;
    }

    public static void end() { frame = null; }
    public static boolean framed() { return frame != null; }

    /** Big enough on screen that a moving model is worth it. Slots and lists use ready-made pictures. */
    public static boolean large() {
        if (frame == null || frame.source != null) return false;
        return frame.base.getColumn(0, new org.joml.Vector4f()).length() > 28;
    }

    public static void draw(CompiledModel model, CobblemonInstance instance, class_4597 fallback, int light, int overlay, int color) {
        Frame f = frame;
        if (f.drawn) return;   // extra texture layers would only draw the same model again
        f.drawn = true;
        Fit fit = fit(model, instance);
        if (fit == null) return;
        Matrix4f local = new Matrix4f(f.base).invert().mul(instance.transformationMatrix());
        Matrix3f turn = rows(local);
        // Some panels sit right behind the picture, so keep the whole model just in front of it and nearly flat.
        boolean flat = f.source == null;
        // Party windows are small. Very flat models such as Kyogre may run a little past the sides there.
        float size = f.half * fit.scale * (f.half < .8f && fit.span.y < .5f * Math.max(fit.span.x, fit.span.z) ? 1.35f : 1);
        Matrix4f root = new Matrix4f().translation(f.x, f.y, flat ? -.35f : local.m32()).scale(1, 1, flat ? .2f : 1).scale(size)
            .mul(new Matrix4f(turn)).translate(-fit.middle.x, -fit.middle.y, -fit.middle.z);
        // Menus squash depth, so only the direction of each axis may affect the lighting.
        Matrix3f facing = columns(f.base);
        class_4597 source = f.source == null ? fallback : f.source;
        // Points go straight to the screen here, so the base joins the root and the normals are turned the same way.
        EntityMesh.draw(model, instance, new Matrix4f(f.base).mul(root), new Matrix3f(facing).mul(rows(new Matrix4f(f.base).mul(root)).invert()), source::getBuffer, light, overlay, color);
    }

    static Vector3f span(CompiledModel model, CobblemonInstance instance) {
        Fit fit = fit(model, instance);
        return fit == null ? null : fit.span;
    }

    /** Middle of the model and the scale that makes it fit a square reaching from -1 to 1 when seen at the usual menu angle. */
    private static Fit fit(CompiledModel model, CobblemonInstance instance) {
        var made = FITS.computeIfAbsent(model, m -> new HashMap<>());
        String variant = instance.variant();
        // A picture is measured in its own pose, whatever the model was doing when it was last seen.
        Fit known = Pictures.making() ? null : made.get(variant);
        if (known != null) return known;
        var all = new ArrayList<float[]>();
        EntityMesh.points(model, instance, (points, count) -> all.add(Arrays.copyOf(points, count * 3)));
        int total = 0;
        for (float[] p : all) total += p.length / 3;
        if (total == 0) return null;
        float[][] axis = new float[3][total];
        int at = 0;
        for (float[] p : all) for (int i = 0; i < p.length; i += 3, at++) for (int c = 0; c < 3; c++) axis[c][at] = p[i + c];
        var middle = new Vector3f();
        var span = new Vector3f();
        for (int c = 0; c < 3; c++) {
            float[] sorted = axis[c].clone();
            Arrays.sort(sorted);
            span.setComponent(c, sorted[total - 1 - (int) (total * .003f)] - sorted[(int) (total * .003f)]);
            middle.setComponent(c, (sorted[(int) (total * .003f)] + sorted[total - 1 - (int) (total * .003f)]) / 2);
        }
        double yaw = Math.toRadians(35), pitch = Math.toRadians(13);
        float[] reach = new float[total];
        for (int i = 0; i < total; i++) {
            float x = axis[0][i] - middle.x, y = axis[1][i] - middle.y, z = axis[2][i] - middle.z;
            for (int side = -1; side <= 1; side += 2) {
                double across = Math.cos(yaw) * x + side * Math.sin(yaw) * z, deep = -side * Math.sin(yaw) * x + Math.cos(yaw) * z;
                reach[i] = (float) Math.max(reach[i], Math.max(Math.abs(across), Math.abs(Math.cos(pitch) * y) + Math.abs(Math.sin(pitch) * deep) * .5));
            }
        }
        Arrays.sort(reach);
        float size = reach[total - 1 - (int) (total * .005f)];
        // A picture has hard edges, so leave room for thin tips unless they reach out very far.
        if (Pictures.making()) size = Math.max(size, Math.min(reach[total - 1] * .97f, size * 1.12f));
        if (size <= 1e-5f) return null;
        var fit = new Fit(middle, 1 / size, span);
        // Before the first pose arrives the model may still be in its T-shape, so measure again next time.
        if (instance.getTransforms() != null && !Pictures.making()) made.put(variant, fit);
        return fit;
    }

    private static Matrix3f rows(Matrix4f m) {
        var r = new Matrix3f(m);
        for (int i = 0; i < 3; i++) r.setRow(i, r.getRow(i, new Vector3f()).normalize());
        return r;
    }

    private static Matrix3f columns(Matrix4f m) {
        var r = new Matrix3f(m);
        for (int i = 0; i < 3; i++) r.setColumn(i, r.getColumn(i, new Vector3f()).normalize());
        return r;
    }

    /** The model's textures are about to be deleted. */
    static void release(CompiledModel model) {
        FITS.remove(model);
    }
}