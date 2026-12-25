package holdmydongle.uncobbled;

import holdmydongle.uncobbled.mixin.AnimationAccessor;
import gg.generations.rarecandy.pokeutils.ModelNode;
import gg.generations.rarecandy.renderer.animation.Animation;
import gg.generations.rarecandy.renderer.animation.Skeleton;
import gg.generations.rarecandy.renderer.animation.TransformStorage;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Mixes every clip Cobblemon plays in a frame by its requested strength, instead of keeping only the last one.
 * Each Pokémon owns its matrices, so two of the same species no longer share a pose.
 */
public final class PoseBlender {
    private static final int STRIDE = 10; // position, rotation, scale
    private static final double SAFETY_FADE = 0.3;
    private static final Map<Skeleton, Rig> RIGS = new WeakHashMap<>();

    private record Rig(ModelNode[] nodes, int[] parent, int[] bone, float[] rest, int bones) {
        static Rig of(Skeleton skeleton) {
            var nodes = new ArrayList<ModelNode>();
            var parents = new ArrayList<Integer>();
            walk(skeleton.rootNode, -1, nodes, parents);
            int n = nodes.size();
            int[] bone = new int[n];
            float[] rest = new float[n * STRIDE];
            var p = new Vector3f();
            var q = new Quaternionf();
            var s = new Vector3f();
            for (int i = 0; i < n; i++) {
                bone[i] = skeleton.boneIdMap.getOrDefault(nodes.get(i).name, -1);
                Matrix4f m = nodes.get(i).transform;
                put(rest, i, m.getTranslation(p), m.getNormalizedRotation(q), m.getScale(s));
            }
            return new Rig(nodes.toArray(ModelNode[]::new), parents.stream().mapToInt(x -> x).toArray(), bone, rest, skeleton.jointMap.size());
        }

        private static void walk(ModelNode node, int parent, List<ModelNode> nodes, List<Integer> parents) {
            int me = nodes.size();
            nodes.add(node);
            parents.add(parent);
            for (var child : node.children) walk(child, me, nodes, parents);
        }
    }

    private Skeleton skeleton;
    private Rig rig;
    private float[] mix, scratch, last, from, shown;
    private boolean[] moved, scratchMoved, rooted, lastMoved;
    private float total;
    private float strongest;
    private boolean dirty;
    private Matrix4f[] matrices, world;
    private Map<String, Float> clips = new HashMap<>(), previousClips = new HashMap<>();
    private double lastTime = Double.NEGATIVE_INFINITY, fadeStart = Double.NEGATIVE_INFINITY;

    /** Called when Cobblemon starts posing this Pokémon for a frame. */
    public void begin() {
        total = 0;
        strongest = 0;
        clips.clear();
    }

    /** @return true when this clip is the strongest so far this frame */
    public boolean add(Animation animation, double seconds, float intensity) {
        Skeleton s = ((AnimationAccessor) animation).uncobbled$skeleton();
        if (s != skeleton) bind(s);
        if (!(intensity > 0.001f)) {
            // A fully faded clip only matters when nothing else is playing yet and no pose exists.
            if (total > 0 || dirty || matrices[0] != null && lastTime > 0) return false;
            intensity = 0.001f;
        }
        sample(animation, (float) seconds * animation.ticksPerSecond);
        if (total == 0) {
            System.arraycopy(scratch, 0, mix, 0, mix.length);
            System.arraycopy(scratchMoved, 0, moved, 0, moved.length);
            total = intensity;
        } else {
            total += intensity;
            blend(mix, scratch, intensity / total, mix);
            for (int i = 0; i < moved.length; i++) moved[i] |= scratchMoved[i];
        }
        clips.merge(animation.name, intensity, Float::sum);
        dirty = true;
        if (intensity >= strongest) {
            strongest = intensity;
            return true;
        }
        return false;
    }

    public Matrix4f[] matrices() {
        if (dirty) finish(System.nanoTime() / 1e9);
        return lastTime == Double.NEGATIVE_INFINITY ? null : matrices;
    }

    void finish(double now) {
        dirty = false;
        double gap = now - lastTime;
        if (gap < 0.25) {
            // Cobblemon's own transitions move strength gradually. A large jump means a hard cut, so ease it.
            float change = 0;
            for (var e : clips.entrySet()) change += Math.max(0, e.getValue() / total - previousClips.getOrDefault(e.getKey(), 0f));
            if (change > 0.45f) {
                System.arraycopy(last, 0, from, 0, last.length);
                fadeStart = now;
            }
        } else fadeStart = Double.NEGATIVE_INFINITY;
        float t = (float) ((now - fadeStart) / SAFETY_FADE);
        float[] result = mix;
        if (t < 1) {
            blend(from, mix, t * t * (3 - 2 * t), shown);
            result = shown;
        }
        boolean keepMoved = t < 1;
        System.arraycopy(result, 0, last, 0, last.length);
        for (int i = 0; i < moved.length; i++) lastMoved[i] = moved[i] || keepMoved && lastMoved[i];
        previousClips.clear();
        for (var e : clips.entrySet()) previousClips.put(e.getKey(), e.getValue() / total);
        lastTime = now;

        var q = new Quaternionf();
        for (int i = 0; i < rig.nodes.length; i++) {
            int at = i * STRIDE;
            Matrix4f m = world[i];
            if (rig.parent[i] < 0) m.identity(); else m.set(world[rig.parent[i]]);
            if (lastMoved[i]) {
                m.translate(last[at], last[at + 1], last[at + 2]);
                m.rotate(q.set(last[at + 3], last[at + 4], last[at + 5], last[at + 6]));
                m.scale(last[at + 7], last[at + 8], last[at + 9]);
            } else m.mul(rig.nodes[i].transform);
            int bone = rig.bone[i];
            if (bone >= 0 && bone < matrices.length) {
                var b = skeleton.get(rig.nodes[i].name);
                if (b != null) m.mul(b.inverseBindMatrix, matrices[bone]);
            }
        }
    }

    private void bind(Skeleton s) {
        skeleton = s;
        rig = RIGS.computeIfAbsent(s, Rig::of);
        int n = rig.nodes.length;
        mix = new float[n * STRIDE];
        scratch = new float[n * STRIDE];
        boolean sameShape = last != null && last.length == n * STRIDE;
        if (!sameShape) {
            last = new float[n * STRIDE];
            lastMoved = new boolean[n];
            lastTime = Double.NEGATIVE_INFINITY;
            previousClips.clear();
        }
        from = new float[n * STRIDE];
        shown = new float[n * STRIDE];
        fadeStart = Double.NEGATIVE_INFINITY;
        moved = new boolean[n];
        scratchMoved = new boolean[n];
        rooted = new boolean[n];
        world = new Matrix4f[n];
        for (int i = 0; i < n; i++) world[i] = new Matrix4f();
        matrices = new Matrix4f[rig.bones];
        for (int i = 0; i < rig.bones; i++) matrices[i] = new Matrix4f();
        total = 0;
        dirty = false;
    }

    private void sample(Animation animation, float ticks) {
        var tracks = animation.getAnimationNodes();
        var access = (AnimationAccessor) animation;
        var root = access.uncobbled$rootOffset();
        double length = animation.animationDuration;
        double time = length <= 0 ? 0 : animation.loops ? ticks % length : Math.min(ticks, length);
        System.arraycopy(rig.rest, 0, scratch, 0, scratch.length);
        var p = new Vector3f();
        var q = new Quaternionf();
        var s = new Vector3f();
        for (int i = 0; i < rig.nodes.length; i++) {
            int bone = rig.bone[i];
            var track = tracks != null && bone >= 0 && bone < tracks.length ? tracks[bone] : null;
            boolean done = rig.parent[i] >= 0 && rooted[rig.parent[i]];
            scratchMoved[i] = track != null;
            if (track != null) {
                if (rig.nodes[i].name.equalsIgnoreCase("origin")) p.zero(); else vector(track.positionKeys, time, p.zero());
                rotation(track.rotationKeys, time, q.identity());
                if (access.uncobbled$ignoreScaling()) s.set(1); else vector(track.scaleKeys, time, s.set(1));
                if (!done && root != null) {
                    p.add(root.position());
                    q.mul(root.rotation());
                }
                // RareCandy keeps the model's own placement when a clip leaves a bone at identity.
                if (identity(p, q, s)) scratchMoved[i] = false; else put(scratch, i, p, q, s);
                done = true;
            }
            rooted[i] = done;
        }
    }

    private static boolean identity(Vector3f p, Quaternionf q, Vector3f s) {
        float e = 1e-5f;
        return Math.abs(p.x) < e && Math.abs(p.y) < e && Math.abs(p.z) < e
            && Math.abs(s.x - 1) < e && Math.abs(s.y - 1) < e && Math.abs(s.z - 1) < e
            && Math.abs(q.x) < e && Math.abs(q.y) < e && Math.abs(q.z) < e && Math.abs(Math.abs(q.w) - 1) < e;
    }

    /** Index of the last key at or before the time. Holds the final key instead of extrapolating past it. */
    private static <T> int find(TransformStorage.TimeKey<T>[] keys, double time) {
        int low = 0, high = keys.length - 1;
        while (low < high) {
            int middle = (low + high + 1) >>> 1;
            if (keys[middle].time() <= time) low = middle; else high = middle - 1;
        }
        return low;
    }

    private static void vector(TransformStorage<Vector3f> storage, double time, Vector3f out) {
        if (storage.size() == 0) return;
        var keys = storage.values();
        int i = find(keys, time);
        out.set(keys[i].value());
        if (i + 1 < keys.length) out.lerp(keys[i + 1].value(), fraction(keys[i].time(), keys[i + 1].time(), time));
    }

    private static void rotation(TransformStorage<Quaternionf> storage, double time, Quaternionf out) {
        if (storage.size() == 0) return;
        var keys = storage.values();
        int i = find(keys, time);
        out.set(keys[i].value());
        if (i + 1 < keys.length) out.slerp(keys[i + 1].value(), fraction(keys[i].time(), keys[i + 1].time(), time));
    }

    private static float fraction(double a, double b, double time) {
        return b <= a ? 0 : (float) Math.max(0, Math.min(1, (time - a) / (b - a)));
    }

    private static void put(float[] out, int i, Vector3f p, Quaternionf q, Vector3f s) {
        int at = i * STRIDE;
        out[at] = p.x; out[at + 1] = p.y; out[at + 2] = p.z;
        out[at + 3] = q.x; out[at + 4] = q.y; out[at + 5] = q.z; out[at + 6] = q.w;
        out[at + 7] = s.x; out[at + 8] = s.y; out[at + 9] = s.z;
    }

    private static void blend(float[] a, float[] b, float f, float[] out) {
        var x = new Quaternionf();
        var y = new Quaternionf();
        for (int at = 0; at < a.length; at += STRIDE) {
            for (int c = 0; c < 3; c++) out[at + c] = a[at + c] + (b[at + c] - a[at + c]) * f;
            x.set(a[at + 3], a[at + 4], a[at + 5], a[at + 6]).normalize();
            y.set(b[at + 3], b[at + 4], b[at + 5], b[at + 6]).normalize();
            x.slerp(y, f);
            out[at + 3] = x.x; out[at + 4] = x.y; out[at + 5] = x.z; out[at + 6] = x.w;
            for (int c = 7; c < 10; c++) out[at + c] = a[at + c] + (b[at + c] - a[at + c]) * f;
        }
    }
}
