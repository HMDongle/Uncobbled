package holdmydongle.uncobbled;

import generations.gg.generations.core.generationscore.common.client.GenerationsTextureLoader;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CobblemonInstance;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CompiledModel;
import gg.generations.rarecandy.pokeutils.BlendType;
import gg.generations.rarecandy.renderer.animation.Transform;
import gg.generations.rarecandy.renderer.components.MeshObject;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.function.Function;

/** Draws a model as ordinary entity geometry, so shader packs can light it and give it a shadow. */
public final class EntityMesh {
    private static final int FULL_BRIGHT = 0xF000F0;
    private static float[] bones = new float[0], points = new float[0], normals = new float[0];
    private static int boneCount;
    private static final boolean BULK = net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("sodium");

    private EntityMesh() {}

    /** Receives the posed points of every visible part. The arrays are reused, so copy anything worth keeping. */
    interface Points { void accept(float[] points, int count); }

    public static void draw(CompiledModel model, CobblemonInstance instance, class_4597 source, int light, int overlay, int color) {
        draw(model, instance, instance.transformationMatrix(), null, source::getBuffer, light, overlay, color);
    }

    /** facing turns normals after posing. Without it they follow the root matrix, evened out in case that one is squashed. */
    static void draw(CompiledModel model, CobblemonInstance instance, Matrix4f root, Matrix3f facing, Function<class_1921, class_4588> buffers, int light, int overlay, int color) {
        loadBones(instance, root);
        var parts = new ArrayList<Part>();
        int count = 0, corners = 0;
        for (MeshObject object : model.renderObject.objects) {
            // RareCandy's shouldRender returns true when the part must be hidden.
            if (object == null || !object.isReady() || object.shouldRender(instance)) continue;
            var material = object.getMaterial(instance.variant());
            if (material == null || !(object.model instanceof Holders.CpuMesh holder)) continue;
            MeshData mesh = holder.uncobbled$mesh();
            class_2960 texture = GenerationsTextureLoader.INSTANCE.getLocation(material.images().getDiffuse());
            if (mesh == null || texture == null) continue;

            Transform uv = instance.currentAnimation == null ? null : instance.getTransform(material.getMaterialName());
            if (uv == null || uv.isUnit()) uv = object.getTransform(instance.variant());
            float su = 1, sv = 1, ou = 0, ov = 0;
            if (uv != null) {
                if (uv.scale() != null) { su = uv.scale().x; sv = uv.scale().y; }
                if (uv.offset() != null) { ou = uv.offset().x; ov = uv.offset().y; }
            }
            boolean clear = material.blendType() == BlendType.Regular || color >>> 24 < 255;
            parts.add(new Part(mesh, count, corners, true, su, sv, ou, ov, material.values().getUseLight() ? light : FULL_BRIGHT,
                clear ? class_1921.method_23580(texture) : class_1921.method_23578(texture)));
            corners += mesh.face.length;
            class_2960 glow = Skins.glow(material.images().getEmission());
            if (glow != null) {
                parts.add(new Part(mesh, count, corners, false, su, sv, ou, ov, FULL_BRIGHT, class_1921.method_42600(glow)));
                corners += mesh.face.length;
            }
            count += mesh.count;
        }
        if (parts.isEmpty()) return;
        // All parts go in one batch: handing work to other cores costs time, so it should happen once per Pokemon.
        room(count);
        Split.run(count, 2048, (from, to) -> {
            for (Part p : parts) if (p.pose) skin(p.mesh, p.start, Math.max(from - p.start, 0), Math.min(to - p.start, p.mesh.count));
        });
        if (facing != null) turn(count, facing);
        if (BULK && BulkWriter.write(parts, points, normals, buffers, corners, overlay, color)) return;
        for (Part p : parts) emit(p, buffers.apply(p.layer), overlay, color);
    }

    /** One material of a model. start is its place in the posed points, corner its place among all faces. */
    record Part(MeshData mesh, int start, int corner, boolean pose, float su, float sv, float ou, float ov, int light, class_1921 layer) {}
    static void points(CompiledModel model, CobblemonInstance instance, Points out) {
        loadBones(instance, new Matrix4f());
        for (MeshObject object : model.renderObject.objects) {
            if (object == null || !object.isReady() || object.shouldRender(instance) || !(object.model instanceof Holders.CpuMesh holder)) continue;
            MeshData mesh = holder.uncobbled$mesh();
            if (mesh == null || object.getMaterial(instance.variant()) == null) continue;
            room(mesh.count);
            skin(mesh, 0, 0, mesh.count);
            out.accept(points, mesh.count);
        }
    }

    private static void turn(int count, Matrix3f facing) {
        var n = new Vector3f();
        for (int i = 0; i < count * 3; i += 3) {
            facing.transform(n.set(normals[i], normals[i + 1], normals[i + 2])).normalize();
            normals[i] = n.x; normals[i + 1] = n.y; normals[i + 2] = n.z;
        }
    }
    /** The middle of some points of a mesh and the way they face, with the bones that were loaded last. */
    static void spot(MeshData mesh, int[] some, float[] out) {
        java.util.Arrays.fill(out, 0);
        for (int i : some) {
            float total = 0, x = mesh.position[i * 3], y = mesh.position[i * 3 + 1], z = mesh.position[i * 3 + 2], p = mesh.normal[i * 3], q = mesh.normal[i * 3 + 1], r = mesh.normal[i * 3 + 2];
            for (int k = 0; k < 4; k++) total += mesh.weight[i * 4 + k];
            for (int k = 0; k < 4; k++) {
                float w = total <= 0 ? k == 0 ? 1 : 0 : mesh.weight[i * 4 + k] / total;
                if (w == 0) continue;
                int at = (total <= 0 ? boneCount : Math.min(mesh.bone[i * 4 + k], boneCount)) * 12;
                for (int c = 0; c < 3; c++, at += 4) {
                    out[c] += w * (bones[at] * x + bones[at + 1] * y + bones[at + 2] * z + bones[at + 3]) / some.length;
                    out[c + 3] += w * (bones[at] * p + bones[at + 1] * q + bones[at + 2] * r);
                }
            }
        }
        float length = (float) Math.sqrt(out[3] * out[3] + out[4] * out[4] + out[5] * out[5]);
        if (length > 1e-8f) for (int c = 3; c < 6; c++) out[c] /= length;
    }

    static void loadBones(CobblemonInstance instance, Matrix4f root) {
        Matrix4f[] pose = instance.getTransforms();
        Matrix4f m = new Matrix4f();
        int count = pose == null ? 0 : pose.length;
        if (bones.length < (count + 1) * 12) bones = new float[(count + 1) * 12];
        // The last slot is the unposed model, used for any bone without a matrix.
        for (int i = 0; i <= count; i++) {
            if (i < count && pose[i] != null) root.mul(pose[i], m); else m.set(root);
            int at = i * 12;
            bones[at] = m.m00(); bones[at + 1] = m.m10(); bones[at + 2] = m.m20(); bones[at + 3] = m.m30();
            bones[at + 4] = m.m01(); bones[at + 5] = m.m11(); bones[at + 6] = m.m21(); bones[at + 7] = m.m31();
            bones[at + 8] = m.m02(); bones[at + 9] = m.m12(); bones[at + 10] = m.m22(); bones[at + 11] = m.m32();
        }
        boneCount = count;
    }

    private static void room(int count) {
        if (points.length < count * 3) { points = new float[count * 3]; normals = new float[count * 3]; }
    }

    private static void skin(MeshData mesh, int start, int from, int to) {
        float[] bones = EntityMesh.bones, points = EntityMesh.points, normals = EntityMesh.normals, b = new float[12];
        for (int i = from; i < to; i++) {
            java.util.Arrays.fill(b, 0);
            float total = 0;
            for (int k = 0; k < 4; k++) {
                float w = mesh.weight[i * 4 + k];
                if (w == 0) continue;
                int at = Math.min(mesh.bone[i * 4 + k], boneCount) * 12;
                for (int c = 0; c < 12; c++) b[c] += bones[at + c] * w;
                total += w;
            }
            if (total <= 0) { System.arraycopy(bones, boneCount * 12, b, 0, 12); total = 1; }
            int s = i * 3, o = (start + i) * 3;
            float x = mesh.position[s], y = mesh.position[s + 1], z = mesh.position[s + 2];
            float p = mesh.normal[s], q = mesh.normal[s + 1], r = mesh.normal[s + 2];
            for (int c = 0; c < 3; c++) {
                int at = c * 4;
                points[o + c] = (b[at] * x + b[at + 1] * y + b[at + 2] * z + b[at + 3]) / total;
                normals[o + c] = b[at] * p + b[at + 1] * q + b[at + 2] * r;
            }
            float length = (float) Math.sqrt(normals[o] * normals[o] + normals[o + 1] * normals[o + 1] + normals[o + 2] * normals[o + 2]);
            if (length > 1e-8f) for (int c = 0; c < 3; c++) normals[o + c] /= length; else normals[o + 1] = 1;
        }
    }

    static void emit(Part p, class_4588 out, int overlay, int color) {
        float[] uv = p.mesh.uv;
        for (int i : p.mesh.face) {
            int o = (p.start + i) * 3;
            out.method_23919(points[o], points[o + 1], points[o + 2], color, uv[i * 2] * p.su + p.ou, uv[i * 2 + 1] * p.sv + p.ov, overlay, p.light,
                normals[o], normals[o + 1], normals[o + 2]);
        }
    }
}
