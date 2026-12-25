package holdmydongle.uncobbled;

import holdmydongle.uncobbled.mixin.RenderObjectAccessor;
import com.mojang.blaze3d.systems.RenderSystem;
import generations.gg.generations.core.generationscore.common.client.GenerationsTextureLoader;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CompiledModel;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.ITextureWithResourceLocation;
import gg.generations.rarecandy.renderer.components.MeshObject;
import gg.generations.rarecandy.renderer.model.Variant;
import gg.generations.rarecandy.renderer.model.material.Material;
import gg.generations.rarecandy.renderer.model.material.MaterialImages;
import gg.generations.rarecandy.renderer.model.material.MaterialValues;
import net.minecraft.class_1011;
import gg.generations.rarecandy.renderer.rendering.RareCandy;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL13C;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.Executors;

/** Paints model textures with Callisto's colours in the background and adds them to the model as extra variants. */
public final class Skins {
    static final Logger LOG = LoggerFactory.getLogger("Uncobbled");
    private static final char MARK = '\u00a7';
    static final java.util.concurrent.ThreadPoolExecutor WORKER = (java.util.concurrent.ThreadPoolExecutor) Executors.newFixedThreadPool(2, task -> {
        var thread = new Thread(task, "Uncobbled painter");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });
    private static final Map<CompiledModel, Map<String, Painted>> MODELS = new WeakHashMap<>();
    private static final Map<String, class_2960> GLOW = new HashMap<>();
    private static int next;

    private static final class Painted {
        String[] variants;
        float fps;
        final List<String> keys = new ArrayList<>();
        boolean released, failed;
    }

    /** One material's inputs. The byte arrays belong to the texture loader and are only read. */
    private record Job(Material material, byte[] diffuse, byte[] layer, byte[] mask, byte[] emission) {}
    private static final class Image {
        final String key;
        final int width, height;
        int[] argb;
        ModelTexture texture;
        Image(String key, int width, int height, int[] argb) { this.key = key; this.width = width; this.height = height; this.argb = argb; }
    }
    private record Output(String material, int frame, Image diffuse, Image emission, Image overlay) {}

    private Skins() {}

    static class_2960 glow(String emission) { return emission == null ? null : GLOW.get(emission); }

    /** Chooses the variant to draw. Falls back to the plain one until painting has finished. */
    public static String choose(CompiledModel model, String variant, class_2960 species, Set<String> aspects, boolean shaders) {
        if (variant == null) variant = "regular";
        int mark = variant.indexOf(MARK);
        String base = mark < 0 ? variant : variant.substring(0, mark);
        if (model.renderObject == null || !model.renderObject.isReady()) return base;
        SkinTable.Skin skin = null;
        if (species != null && aspects != null && special(aspects)) {
            String path = model.getName().method_12832();
            String name = path.substring(path.lastIndexOf('/') + 1).replace(".pk", "");
            skin = SkinTable.find(species.toString(), name, base, aspects);
        }
        boolean red = Alpha.is(aspects) && hasEyes(model, base);
        if (skin == null && !red && !(shaders && needsFlattening(model, base))) return base;
        // Colours were matched against the plain textures, so they are painted over those rather than the shiny ones.
        if (skin != null && !skin.variant.equals("*")) base = skin.variant;
        String key = base + MARK + (skin == null ? "" : String.join(",", skin.looks[0])) + (red ? "+alpha" : "");
        var made = MODELS.computeIfAbsent(model, m -> new HashMap<>());
        Painted painted = made.get(key);
        if (painted == null) made.put(key, painted = start(model, base, key, skin, red));
        if (painted.variants == null) return base;
        int frame = painted.fps <= 0 ? 0 : (int) Math.floorMod((long) (System.nanoTime() / 1e9 * painted.fps), (long) painted.variants.length);
        return painted.variants[frame];
    }

    /** Shader packs replace RareCandy's shader, so its layered colours must be baked into the texture first. */
    private static boolean needsFlattening(CompiledModel model, String variant) {
        return FLATTEN.computeIfAbsent(model, m -> new HashMap<>()).computeIfAbsent(variant, v -> usesLayers(model, v));
    }

    private static final Map<CompiledModel, Map<String, Boolean>> FLATTEN = new WeakHashMap<>();

    /** True when the eyes have a material of their own that can turn red. */
    static boolean hasEyes(CompiledModel model, String variant) {
        if (model.renderObject == null) return false;
        for (MeshObject object : model.renderObject.objects) {
            Variant v = object == null ? null : object.getVariant(variant);
            if (v != null && v.material() != null && !v.hide() && Alpha.eye(v.material().getMaterialName())) return true;
        }
        return false;
    }

    private static boolean usesLayers(CompiledModel model, String variant) {
        for (MeshObject object : model.renderObject.objects) {
            Variant v = object == null ? null : object.getVariant(variant);
            Material m = v == null ? null : v.material();
            if (m != null && (m.getColorMethod() != 0 || emission(m) != null)) return true;
        }
        return false;
    }

    /** True while some of this model's colours are still on their way. */
    static boolean painting(CompiledModel model) {
        var made = MODELS.get(model);
        if (made != null) for (Painted p : made.values()) if (p.variants == null && !p.failed) return true;
        return false;
    }

    static boolean special(Set<String> aspects) { return aspects.contains("luminous") || aspects.contains("exalted"); }

    public static void release(CompiledModel model) {
        FLATTEN.remove(model);
        MenuDraw.release(model);
        Alpha.release(model);
        var made = MODELS.remove(model);
        if (made != null) for (Painted painted : made.values()) {
            painted.released = true;
            painted.keys.forEach(Skins::drop);
        }
    }

    private static void drop(String key) {
        class_2960 overlay = GLOW.remove(key);
        if (overlay != null) class_310.method_1551().method_1531().method_4615(overlay);
        GenerationsTextureLoader.INSTANCE.remove(key);
    }

    /** Model textures keep their file in memory. Shared ones such as "bright" come from the mod's resources. */
    private static byte[] bytes(String key) {
        var location = key == null ? null : GenerationsTextureLoader.INSTANCE.getLocation(key);
        if (location == null) return null;
        var client = class_310.method_1551();
        if (client.method_1531().method_34590(location, null) instanceof Holders.TextureBytes t) return t.uncobbled$bytes();
        var file = client.method_1478().method_14486(location);
        if (file.isEmpty()) return null;
        try (var input = file.get().method_14482()) {
            return input.readAllBytes();
        } catch (java.io.IOException error) {
            return null;
        }
    }

    private static byte[] emission(Material m) {
        String key = m.images().getEmission();
        return "dark".equals(key) ? null : bytes(key);
    }

    private static Painted start(CompiledModel model, String base, String key, SkinTable.Skin skin, boolean red) {
        var painted = new Painted();
        var jobs = new LinkedHashMap<String, Job>();
        for (MeshObject object : model.renderObject.objects) {
            Variant v = object == null ? null : object.getVariant(base);
            if (v == null || v.material() == null || v.hide()) continue;
            Material m = v.material();
            var images = m.images();
            byte[] diffuse = bytes(images.getDiffuse());
            if (diffuse != null) jobs.putIfAbsent(m.getMaterialName(), new Job(m, diffuse, bytes(images.getLayer()), bytes(images.getMask()), emission(m)));
        }
        int id = next++;
        WORKER.execute(() -> {
            try {
                var outputs = new ArrayList<Output>();
                int frames = skin == null ? 1 : skin.frames();
                int part = 0;
                for (Job job : jobs.values()) paint(job, skin, red && Alpha.eye(job.material.getMaterialName()), frames, "painted/" + id + "_" + part++, outputs);
                for (Output o : outputs) for (Image image : new Image[] {o.diffuse, o.emission, o.overlay}) {
                    if (image == null) continue;
                    image.texture = new ModelTexture(fill(image), null, false);
                    image.argb = null;
                    RareCandy.runLater(() -> { if (painted.released) image.texture.discard(); else image.texture.upload("painted"); });
                }
                RareCandy.runLater(() -> finish(model, base, key, painted, outputs, frames, skin == null ? 0 : skin.fps));
            } catch (Throwable error) {
                painted.failed = true;
                LOG.error("Could not paint {} for {}", key, model.getName(), error);
            }
        });
        return painted;
    }

    private static void paint(Job job, SkinTable.Skin skin, boolean red, int frames, String name, List<Output> out) throws Exception {
        Material m = job.material;
        MaterialValues v = m.values();
        Pixels image = read(job.diffuse);
        if (m.getColorMethod() != 0) {
            image = Pixels.compose(m.getColorMethod(), image, read(job.layer), read(job.mask),
                new Vector3f[] {white(v.getBaseColor1()), white(v.getBaseColor2()), white(v.getBaseColor3()), white(v.getBaseColor4()), white(v.getBaseColor5())},
                new Vector3f[] {white(v.getEmiColor1()), white(v.getEmiColor2()), white(v.getEmiColor3()), white(v.getEmiColor4()), white(v.getEmiColor5())},
                new float[] {v.getEmiIntensity1(), v.getEmiIntensity2(), v.getEmiIntensity3(), v.getEmiIntensity4(), v.getEmiIntensity5()});
        }
        Pixels own = read(job.emission);
        for (int f = 0; f < frames; f++) {
            Pixels.Result painted = skin == null ? null : skin.paint(image, m.getMaterialName(), f);
            Pixels.Result r = red ? image.red() : image.withEmission(painted, own);
            String key = name + "_" + f;
            int w = image.width, h = image.height;
            out.add(new Output(m.getMaterialName(), f, new Image(key, w, h, r.colour()),
                r.glows() ? new Image(key + "_glow", w, h, r.emission()) : null,
                r.glows() ? new Image(key + "_overlay", w, h, r.overlay()) : null));
        }
    }

    private static Vector3f white(Vector3f v) { return v == null ? new Vector3f(1) : v; }

    private static Pixels read(byte[] png) throws Exception {
        if (png == null) return null;
        try (class_1011 image = class_1011.method_4309(new ByteArrayInputStream(png))) {
            int w = image.method_4307(), h = image.method_4323();
            int[] argb = new int[w * h];
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) argb[y * w + x] = swap(image.method_4315(x, y));
            return new Pixels(w, h, argb);
        }
    }

    /** Minecraft stores ABGR. The swap is its own inverse. */
    private static int swap(int c) { return c & 0xFF00FF00 | (c & 255) << 16 | c >> 16 & 255; }

    private static void finish(CompiledModel model, String base, String key, Painted painted, List<Output> outputs, int frames, float fps) {
        if (painted.released || model.renderObject == null) {
            for (Output o : outputs) for (Image image : new Image[] {o.diffuse, o.emission, o.overlay}) if (image != null && image.texture.getLocation() != null) class_310.method_1551().method_1531().method_4615(image.texture.getLocation());
            return;
        }
        for (Output o : outputs) {
            register(painted, o.diffuse);
            if (o.emission != null) {
                register(painted, o.emission);
                GLOW.put(o.emission.key, o.overlay.texture.getLocation());
            }
        }
        var materials = new HashMap<Output, Material>();
        var names = new String[frames];
        for (int f = 0; f < frames; f++) {
            names[f] = key + MARK + f;
            for (MeshObject object : model.renderObject.objects) {
                Variant v = object == null ? null : object.getVariant(base);
                if (v == null) continue;
                Output o = v.material() == null || v.hide() ? null : find(outputs, v.material().getMaterialName(), f);
                add(object, names[f], o == null ? v : new Variant(materials.computeIfAbsent(o, x -> copy(v.material(), x)), false, v.offset()));
            }
        }
        painted.fps = fps;
        painted.variants = names;
    }

    private static Output find(List<Output> outputs, String material, int frame) {
        for (Output o : outputs) if (o.frame == frame && o.material.equals(material)) return o;
        return null;
    }

    private static Material copy(Material old, Output o) {
        var images = new MaterialImages();
        images.setDiffuse(o.diffuse.key);
        images.setLayer("dark");
        images.setMask("dark");
        images.setEmission(o.emission == null ? "dark" : o.emission.key);
        var values = new MaterialValues().complete();
        values.setUseLight(old.values().getUseLight());
        // The name stays the same because blinking eyes and moving textures are looked up by it.
        return new Material(old.getMaterialName(), images, values, old.disableDepth(), old.cullType(), old.blendType(), old.getPipeline(), 0, old.getEffect());
    }

    private static void add(MeshObject object, String name, Variant variant) {
        var access = (RenderObjectAccessor) object;
        try {
            access.uncobbled$variants().put(name, variant);
        } catch (UnsupportedOperationException fixedMap) {
            var copy = new HashMap<>(access.uncobbled$variants());
            copy.put(name, variant);
            access.uncobbled$variants(copy);
        }
    }

    private static void register(Painted painted, Image image) {
        GenerationsTextureLoader.INSTANCE.register(image.key, image.texture);
        painted.keys.add(image.key);
    }

    private static class_1011 fill(Image image) {
        var pixels = new class_1011(image.width, image.height, false);
        for (int y = 0; y < image.height; y++) for (int x = 0; x < image.width; x++) pixels.method_4305(x, y, swap(image.argb[y * image.width + x]));
        return pixels;
    }
}
