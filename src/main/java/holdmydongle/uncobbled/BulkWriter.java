package holdmydongle.uncobbled;

import holdmydongle.uncobbled.mixin.BufferAccessor;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.api.vertex.serializer.VertexSerializerRegistry;
import net.minecraft.class_1921;
import net.minecraft.class_287;
import net.minecraft.class_290;
import net.minecraft.class_293;
import net.minecraft.class_4588;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.util.List;
import java.util.function.Function;

/** Hands a whole mesh to Sodium at once, which is several times faster than corner by corner. Only used when Sodium is installed. */
final class BulkWriter {
    private static final int STRIDE = 36, FACES = 768;
    /**
     * Corners per hand-over (whole faces) when the target is not a plain buffer. A glowing Pokemon is drawn twice, and Sodium
     * copies each hand-over onto LWJGL's 64 KB stack for that, so a whole part would overflow it. 9 KB leaves room for nesting.
     */
    private static final int PIECE = 256;
    private static final Memory PLAIN = new Memory(), READY = new Memory();

    private BulkWriter() {}

    private static final class Memory {
        long at, room;
        long of(long size) {
            if (room < size) { at = MemoryUtil.nmemReallocChecked(at, size); room = size; }
            return at;
        }
    }

    static boolean write(List<EntityMesh.Part> parts, float[] points, float[] normals, Function<class_1921, class_4588> buffers, int corners, int overlay, int color) {
        if (corners == 0) return true;
        var first = VertexBufferWriter.tryOf(buffers.apply(parts.getFirst().layer()));
        if (first == null) return false;
        int tint = color & 0xFF00FF00 | (color & 255) << 16 | color >> 16 & 255;
        // With shaders the buffer wants extra values per corner. Converting here, in parts, keeps that off a single core.
        class_293 format = format(first);
        var convert = format == class_290.field_1580 ? null : VertexSerializerRegistry.instance().get(class_290.field_1580, format);
        int size = format.method_1362();
        long plain = PLAIN.of((long) corners * STRIDE), ready = convert == null ? 0 : READY.of((long) corners * size);
        Split.run(corners / 4, FACES, (from, to) -> {
            for (var p : parts) {
                int a = Math.max(from * 4, p.corner()), b = Math.min(to * 4, p.corner() + p.mesh().face.length);
                if (a >= b) continue;
                fill(p, points, normals, plain + (long) a * STRIDE, a - p.corner(), b - p.corner(), tint, overlay);
                if (convert != null) convert.serialize(plain + (long) a * STRIDE, ready + (long) a * size, b - a);
            }
        });
        for (var p : parts) {
            var out = buffers.apply(p.layer());
            var writer = VertexBufferWriter.tryOf(out);
            if (writer == null) { EntityMesh.emit(p, out, overlay, color); continue; }
            boolean same = convert != null && format(writer) == format;
            long at = same ? ready + (long) p.corner() * size : plain + (long) p.corner() * STRIDE;
            int length = p.mesh().face.length, step = writer instanceof class_287 ? length : PIECE;
            for (int from = 0; from < length; from += step) {
                try (var stack = MemoryStack.stackPush()) {
                    writer.push(stack, at + (long) from * (same ? size : STRIDE), Math.min(step, length - from), same ? format : class_290.field_1580);
                }
            }
        }
        return true;
    }

    private static class_293 format(VertexBufferWriter writer) {
        return writer instanceof class_287 ? ((BufferAccessor) writer).uncobbled$format() : class_290.field_1580;
    }

    private static void fill(EntityMesh.Part p, float[] points, float[] normals, long at, int from, int to, int tint, int overlay) {
        int[] face = p.mesh().face;
        float[] uv = p.mesh().uv;
        float su = p.su(), sv = p.sv(), ou = p.ou(), ov = p.ov();
        int light = p.light(), start = p.start();
        for (int f = from; f < to; f++) {
            int i = face[f], o = (start + i) * 3;
            MemoryUtil.memPutFloat(at, points[o]);
            MemoryUtil.memPutFloat(at + 4, points[o + 1]);
            MemoryUtil.memPutFloat(at + 8, points[o + 2]);
            MemoryUtil.memPutInt(at + 12, tint);
            MemoryUtil.memPutFloat(at + 16, uv[i * 2] * su + ou);
            MemoryUtil.memPutFloat(at + 20, uv[i * 2 + 1] * sv + ov);
            MemoryUtil.memPutInt(at + 24, overlay);
            MemoryUtil.memPutInt(at + 28, light);
            MemoryUtil.memPutInt(at + 32, (int) (normals[o] * 127) & 255 | ((int) (normals[o + 1] * 127) & 255) << 8 | ((int) (normals[o + 2] * 127) & 255) << 16);
            at += STRIDE;
        }
    }
}
