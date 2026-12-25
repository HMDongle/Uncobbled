package holdmydongle.uncobbled;

import gg.generations.rarecandy.renderer.loading.Attribute;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

/** CPU copy of a mesh, kept so shader packs can receive it as ordinary entity geometry. */
public final class MeshData {
    public final int count;
    public final float[] position, uv, normal, weight;
    public final int[] bone;
    /** Four corners per face. Two triangles that share an edge become one face, which halves the points to draw. */
    public final int[] face;

    public MeshData(ByteBuffer vertices, ByteBuffer indices, int indexCount, int indexType, List<Attribute> layout) {
        ByteBuffer v = vertices.duplicate().order(ByteOrder.nativeOrder());
        ByteBuffer e = indices.duplicate().order(ByteOrder.nativeOrder());
        int stride = 0;
        int[] at = new int[layout.size()];
        for (int i = 0; i < at.length; i++) {
            at[i] = stride;
            stride += layout.get(i).amount() * size(layout.get(i).glType());
        }
        int base = v.position();
        count = v.remaining() / stride;
        position = new float[count * 3];
        uv = new float[count * 2];
        normal = new float[count * 3];
        bone = new int[count * 4];
        weight = new float[count * 4];
        for (int i = 0; i < count; i++) {
            int p = base + i * stride;
            for (int c = 0; c < 3; c++) position[i * 3 + c] = v.getFloat(p + at[0] + c * 4);
            for (int c = 0; c < 2; c++) uv[i * 2 + c] = v.getFloat(p + at[1] + c * 4);
            for (int c = 0; c < 3; c++) normal[i * 3 + c] = v.getFloat(p + at[2] + c * 4);
            if (at.length > 4) {
                int type = layout.get(3).glType();
                for (int c = 0; c < 4; c++) {
                    bone[i * 4 + c] = integer(v, p + at[3] + c * size(type), type);
                    weight[i * 4 + c] = v.getFloat(p + at[4] + c * 4);
                }
            } else weight[i * 4] = 1;
        }
        int[] index = new int[indexCount];
        for (int i = 0; i < indexCount; i++) index[i] = integer(e, e.position() + i * size(indexType), indexType);
        face = faces(index);
    }

    private static int[] faces(int[] index) {
        int triangles = index.length / 3, made = 0;
        var edges = new java.util.HashMap<Long, Integer>(triangles * 4);
        for (int t = 0; t < triangles; t++) for (int c = 0; c < 3; c++) edges.put(edge(index[t * 3 + c], index[t * 3 + (c + 1) % 3]), t * 3 + c);
        boolean[] used = new boolean[triangles];
        int[] out = new int[triangles * 4];
        for (int t = 0; t < triangles; t++) {
            if (used[t]) continue;
            used[t] = true;
            int a = index[t * 3], b = index[t * 3 + 1], c = index[t * 3 + 2], d = c;
            for (int turn = 0; turn < 3; turn++) {
                // The neighbour walks the shared edge the other way round.
                Integer other = edges.get(edge(a, c));
                if (other != null && !used[other / 3]) {
                    used[other / 3] = true;
                    d = index[other / 3 * 3 + (other % 3 + 2) % 3];
                    break;
                }
                int first = a; a = b; b = c; c = first; d = c;
            }
            out[made++] = a; out[made++] = b; out[made++] = c; out[made++] = d;
        }
        return java.util.Arrays.copyOf(out, made);
    }

    private static long edge(int from, int to) { return (long) from << 32 | to; }

    private static int size(int type) {
        return switch (type) { case 5120, 5121 -> 1; case 5122, 5123 -> 2; default -> 4; };
    }

    private static int integer(ByteBuffer b, int at, int type) {
        return switch (type) {
            case 5120, 5121 -> b.get(at) & 255;
            case 5122, 5123 -> b.getShort(at) & 65535;
            case 5126 -> (int) b.getFloat(at);
            default -> b.getInt(at);
        };
    }
}
