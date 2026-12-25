package holdmydongle.uncobbled;

import com.cobblemon.mod.common.client.gui.PokemonGuiUtilsKt;
import com.cobblemon.mod.common.client.gui.ProfileTransformType;
import com.cobblemon.mod.common.client.render.VaryingRenderableResolver;
import com.cobblemon.mod.common.client.render.models.blockbench.FloatingState;
import com.cobblemon.mod.common.entity.PoseType;
import com.mojang.blaze3d.systems.RenderSystem;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CompiledModel;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.ModelRegistry;
import holdmydongle.uncobbled.mixin.VariantAccessor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1011;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_6367;
import net.minecraft.class_8251;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL21C;
import org.lwjgl.system.MemoryUtil;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Small pictures of the smooth models for slots and lists. Nearly all come with the mod, so a full PC box or chest appears
 * at once without loading a single model. One that is missing is made from the model and saved for next time.
 */
public final class Pictures {
    static final int SIZE = 128;
    private static final int DRAWN = SIZE * 2, KEEP = 900;
    private static final long LOADING = 6_000_000L;

    /** What to draw, and the name its picture is stored under. */
    record Want(class_2960 species, Set<String> aspects, class_2960 model, String variant, String key) {}

    private static final class Picture {
        ModelTexture texture;
        boolean asked, failed, flat;
        long used, since;
    }

    private static final Map<VaryingRenderableResolver, Map<Set<String>, Want>> WANTS = new WeakHashMap<>();
    private static final Map<String, Picture> PICTURES = new HashMap<>();
    private static final Map<class_2960, Picture> SHOWN = new HashMap<>();
    static final Map<String, Want> QUEUE = new LinkedHashMap<>();
    private static final Want NONE = new Want(null, null, null, null, null);
    private static final ExecutorService SAVER = Executors.newSingleThreadExecutor(task -> {
        var thread = new Thread(task, "Uncobbled pictures");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });
    static Path folder = FabricLoader.getInstance().getGameDir().resolve(".cache/uncobbled/pictures-1");
    static int made, missed;

    private static ModelTexture blank;
    private static class_6367 canvas;
    private static ByteBuffer pixels;
    private static long spent;
    private static boolean making;

    private Pictures() {}

    public static boolean making() { return making; }

    static void frame() { spent = 0; }

    static Want want(VaryingRenderableResolver resolver, Set<String> aspects) {
        var known = WANTS.computeIfAbsent(resolver, r -> new HashMap<>());
        Want want = known.get(aspects);
        if (want == null) known.put(Set.copyOf(aspects), want = find(resolver, Set.copyOf(aspects)));
        return want == NONE ? null : want;
    }

    private static Want find(VaryingRenderableResolver resolver, Set<String> aspects) {
        var pick = Forms.pick(resolver, aspects);
        if (!pick.smooth()) return NONE;
        String variant = VariantAccessor.uncobbled$variant(resolver, Forms.named(resolver, aspects));
        if (variant == null) variant = "regular";
        String path = pick.model().toString(), name = pick.model().method_12832(), look = "";
        if (Skins.special(aspects)) {
            var skin = SkinTable.find(resolver.getName().toString(), name.substring(name.lastIndexOf('/') + 1).replace(".pk", ""), variant, aspects);
            if (skin != null) look = resolver.getName().method_12832() + "/" + skin.variant + "/" + String.join(",", skin.looks[0]);
        }
        var file = class_2960.method_60655(pick.model().method_12836(), "bedrock/pokemon/models/" + pick.model().method_12832());
        return new Want(resolver.getName(), aspects, file, variant, path + "|" + variant + "|" + look + (Alpha.is(aspects) ? "+alpha" : ""));
    }

    /** The picture to show, an empty one while it is on its way, or null when the model itself has to be drawn. */
    public static class_2960 show(VaryingRenderableResolver resolver, Set<String> aspects) {
        Want want = Settings.get().newModels ? want(resolver, aspects) : null;
        if (want == null) return null;
        Picture picture = PICTURES.computeIfAbsent(want.key, k -> new Picture());
        picture.used = System.nanoTime();
        if (picture.texture == null && !picture.asked && spent < LOADING) {
            long began = System.nanoTime();
            picture.asked = true;
            class_1011 image = read(want.key);
            if (image != null) keep(picture, image); else { missed++; QUEUE.put(want.key, want); }
            spent += System.nanoTime() - began;
        }
        if (picture.failed) return null;
        return picture.texture == null ? blank() : picture.texture.getLocation();
    }

    /** True when the moving model can take the picture's place without a visible gap. */
    public static boolean live(VaryingRenderableResolver resolver, Set<String> aspects) {
        Want want = want(resolver, aspects);
        if (want == null) return false;
        CompiledModel model = ModelRegistry.get(want.model);
        if (model == null || model.renderObject == null || !model.renderObject.isReady()) return false;
        Skins.choose(model, want.variant, want.species, want.aspects, true);
        return !Skins.painting(model);
    }

    public static boolean isBlank(class_2960 picture) { return blank != null && picture.equals(blank.getLocation()); }

    /** Very flat Pokemon such as Kyogre look tiny in a round window unless they may run past its sides. */
    public static boolean isFlat(class_2960 picture) {
        Picture p = SHOWN.get(picture);
        return p != null && p.flat;
    }

    /** Fills an inventory slot. */
    public static void slot(class_2960 picture, class_4587 matrices, class_4597 source, int color, int light) {
        var at = matrices.method_23760().method_23761();
        var out = source.getBuffer(class_1921.method_23028(picture));
        for (int i = 0; i < 4; i++) {
            float x = i == 1 || i == 2 ? 1 : 0, y = i >= 2 ? 1 : 0;
            out.method_22918(at, x, y, .5f).method_39415(color).method_22913(x, 1 - y).method_60803(light);
        }
    }

    private static class_2960 blank() {
        if (blank == null) {
            var empty = new class_1011(1, 1, true);
            blank = new ModelTexture(empty, null, false).upload("picture");
        }
        return blank.getLocation();
    }

    static String file(String key) {
        try {
            String name = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(key.getBytes(StandardCharsets.UTF_8))).substring(0, 16);
            return name.substring(0, 2) + "/" + name + ".png";
        } catch (java.security.NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static class_1011 read(String key) {
        String file = file(key);
        try (InputStream own = Pictures.class.getResourceAsStream("/uncobbled/pictures/" + file)) {
            if (own != null) return class_1011.method_4309(own);
            Path saved = folder.resolve(file);
            if (!Files.exists(saved)) return null;
            try (InputStream in = Files.newInputStream(saved)) { return class_1011.method_4309(in); }
        } catch (Exception broken) {
            return null;
        }
    }

    private static void keep(Picture picture, class_1011 image) {
        int w = image.method_4307(), h = image.method_4323(), left = w, right = -1, top = h, bottom = -1;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (image.method_4315(x, y) >>> 24 > 100) {
            left = Math.min(left, x); right = Math.max(right, x); top = Math.min(top, y); bottom = Math.max(bottom, y);
        }
        picture.flat = bottom - top < .5f * (right - left);
        picture.texture = new ModelTexture(image, null, true).upload("picture");
        SHOWN.put(picture.texture.getLocation(), picture);
    }

    /** Makes missing pictures, a little every tick. */
    public static void tick(class_310 client) {
        if (client.field_1687 == null) return;
        trim(client);
        if (QUEUE.isEmpty()) return;
        long stop = System.nanoTime() + (Models.brief ? 40_000_000L : 6_000_000L);
        int tried = 0;
        for (Want want : new ArrayList<>(QUEUE.values()).subList(0, Math.min(QUEUE.size(), Models.brief ? 32 : 5))) {
            if (tried++ > 0 && System.nanoTime() > stop) return;
            Picture picture = PICTURES.computeIfAbsent(want.key, k -> new Picture());
            if (picture.since == 0) picture.since = System.nanoTime();
            CompiledModel model = ModelRegistry.get(want.model);
            boolean ready = model != null && model.renderObject != null && model.renderObject.isReady();
            if (Models.broken(want.model) || System.nanoTime() - picture.since > 30_000_000_000L) {
                Skins.LOG.warn("No picture could be made of {}", want.key);
                picture.failed = true;
                QUEUE.remove(want.key);
                continue;
            }
            if (!ready) continue;
            int[] colours;
            try {
                Skins.choose(model, want.variant, want.species, want.aspects, true);
                if (Skins.painting(model)) continue;
                colours = capture(client, want);
                if (java.util.Arrays.stream(colours).noneMatch(c -> c >>> 24 > 50)) throw new IllegalStateException("The model is empty");
            } catch (RuntimeException error) {
                Skins.LOG.warn("No picture could be made of {}", want.key, error);
                picture.failed = true;
                QUEUE.remove(want.key);
                continue;
            }
            QUEUE.remove(want.key);
            made++;
            if (!Models.brief) keep(picture, image(colours)); else PICTURES.remove(want.key);
            SAVER.execute(() -> save(want.key, colours));
        }
    }

    private static void trim(class_310 client) {
        if (SHOWN.size() <= KEEP) return;
        long old = System.nanoTime() - 10_000_000_000L;
        SHOWN.entrySet().removeIf(e -> {
            Picture p = e.getValue();
            if (p.used > old) return false;
            client.method_1531().method_4615(e.getKey());
            p.texture = null;
            p.asked = false;
            return true;
        });
    }

    private static class_1011 image(int[] colours) {
        var image = new class_1011(SIZE, SIZE, false);
        for (int i = 0; i < colours.length; i++) image.method_4305(i % SIZE, i / SIZE, colours[i]);
        return image;
    }

    private static void save(String key, int[] colours) {
        Path file = folder.resolve(file(key)), part = file.resolveSibling(file.getFileName() + ".part");
        try (var image = image(colours)) {
            Files.createDirectories(file.getParent());
            image.method_4314(part);
            Files.move(part, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            // While building the mod it helps to know which picture is which.
            if (Models.brief) Files.writeString(folder.resolve("list.txt"), file(key) + " " + key + "\n", java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        } catch (Exception error) {
            Skins.LOG.warn("Could not save a picture to {}", file, error);
        }
    }

    /** Draws the model on black and on white. The difference between the two is exactly how see-through each spot is. */
    private static int[] capture(class_310 client, Want want) {
        if (canvas == null) {
            canvas = new class_6367(DRAWN, DRAWN, true, class_310.field_1703);
            pixels = MemoryUtil.memAlloc(DRAWN * DRAWN * 4);
        }
        var state = new FloatingState();
        state.setCurrentAspects(want.aspects);
        float fog = RenderSystem.getShaderFogStart();
        var view = RenderSystem.getModelViewStack();
        int[] black, white;
        RenderSystem.backupProjectionMatrix();
        view.pushMatrix();
        making = true;
        try {
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(-1, 1, 2, 0, -10, 10), class_8251.field_43361);
            view.identity();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setShaderFogStart(Float.MAX_VALUE);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            black = draw(want, state, 0);
            white = draw(want, state, 1);
        } finally {
            making = false;
            MenuDraw.end();
            view.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            RenderSystem.setShaderFogStart(fog);
            client.method_1522().method_1235(true);
        }
        return shrink(black, white);
    }

    private static int[] draw(Want want, FloatingState state, float back) {
        canvas.method_1236(back, back, back, 1);
        canvas.method_1230(class_310.field_1703);
        canvas.method_1235(true);
        PokemonGuiUtilsKt.drawProfilePokemon(want.species, new class_4587(), new Quaternionf().rotationXYZ((float) Math.toRadians(13), (float) Math.toRadians(35), 0),
            PoseType.PROFILE, state, 0, 1, ProfileTransformType.PROFILE, false, false, 1, 1, 1, 1, 0, 0, 13);
        canvas.method_1235(true);
        GL11C.glPixelStorei(GL11C.GL_PACK_ALIGNMENT, 4);
        GL11C.glPixelStorei(GL11C.GL_PACK_ROW_LENGTH, 0);
        org.lwjgl.opengl.GL15C.glBindBuffer(GL21C.GL_PIXEL_PACK_BUFFER, 0);
        GL11C.glReadPixels(0, 0, DRAWN, DRAWN, GL11C.GL_RGBA, GL11C.GL_UNSIGNED_BYTE, pixels);
        int[] out = new int[DRAWN * DRAWN];
        pixels.asIntBuffer().get(out);
        return out;
    }

    private static int[] shrink(int[] black, int[] white) {
        int[] out = new int[SIZE * SIZE];
        boolean[] solid = new boolean[out.length];
        for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) {
            float r = 0, g = 0, b = 0, a = 0;
            for (int i = 0; i < 4; i++) {
                // Row 0 of the canvas is its bottom.
                int at = (DRAWN - 1 - (y * 2 + i / 2)) * DRAWN + x * 2 + i % 2, k = black[at], w = white[at];
                r += k & 255; g += k >> 8 & 255; b += k >> 16 & 255;
                a += Math.max(0, 255 - ((w & 255) - (k & 255) + (w >> 8 & 255) - (k >> 8 & 255) + (w >> 16 & 255) - (k >> 16 & 255)) / 3f);
            }
            if (a < 4) continue;
            int at = y * SIZE + x;
            out[at] = Math.round(a / 4) << 24 | part(b, a) << 16 | part(g, a) << 8 | part(r, a);
            solid[at] = true;
        }
        // Empty spots borrow the colour beside them, otherwise smaller sizes get a dark rim.
        for (int round = 0; round < 6; round++) {
            boolean[] before = solid.clone();
            for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) {
                int at = y * SIZE + x, n = 0, r = 0, g = 0, b = 0;
                if (before[at]) continue;
                for (int d = 0; d < 9; d++) {
                    int px = x + d % 3 - 1, py = y + d / 3 - 1;
                    if (px < 0 || py < 0 || px >= SIZE || py >= SIZE || !before[py * SIZE + px]) continue;
                    int c = out[py * SIZE + px];
                    r += c & 255; g += c >> 8 & 255; b += c >> 16 & 255; n++;
                }
                if (n == 0) continue;
                out[at] = b / n << 16 | g / n << 8 | r / n;
                solid[at] = true;
            }
        }
        return out;
    }

    private static int part(float sum, float alpha) { return Math.min(255, Math.round(sum * 255 / alpha)); }

    /** Resources were reloaded, so the forms may be different now. */
    public static void forget() { WANTS.clear(); }

}
