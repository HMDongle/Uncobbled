package holdmydongle.uncobbled;

import generations.gg.generations.core.generationscore.common.client.GenerationsTextureLoader;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CompiledModel;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.MinecraftClientGameProvider;
import gg.generations.rarecandy.renderer.rendering.RareCandy;
import net.minecraft.class_1011;
import net.minecraft.class_2960;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** Loads models without holding up the game and keeps recent ones, so turning around does not load them all again. */
public final class Models {
    /** Longest time per frame spent handing finished models to the graphics card. */
    private static final long BUDGET = 2_500_000L;
    private static final int KEEP = 120;
    private static final double IDLE = 20, OLD = 300;
    /** Set while a whole set of pictures is made, when nothing needs to stay loaded. */
    static boolean brief;

    private static final ExecutorService READERS = pool();

    private static final Set<class_2960> BROKEN = new HashSet<>();
    private static long until;
    private static double checked;

    private Models() {}

    public static ExecutorService pool() {
        var count = new AtomicInteger();
        return Executors.newFixedThreadPool(Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 3)), task -> {
            var thread = new Thread(task, "Uncobbled loader " + count.incrementAndGet());
            thread.setDaemon(true);
            thread.setPriority(Thread.MIN_PRIORITY + 1);
            return thread;
        });
    }

    private static final Object[] HELD = new Object[512];
    private static int held;

    /** Keeps the last few hundred objects from being cleaned up, far longer than any file takes to read. */
    public static synchronized <T> T hold(T object) {
        HELD[held++ % HELD.length] = object;
        return object;
    }

    public static void read(Runnable model) {
        READERS.execute(() -> {
            try {
                model.run();
            } catch (Throwable error) {
                Skins.LOG.error("A model could not be loaded", error);
            }
        });
    }

    static boolean broken(class_2960 model) { return BROKEN.contains(model); }

    public static void beginUploads() { Pictures.frame(); until = System.nanoTime() + (brief ? BUDGET * 8 : BUDGET); }
    public static boolean mayUpload() { return System.nanoTime() < until; }

    /** Unpacks a model's texture on the loading thread. The copy to the graphics card waits for its turn. */
    public static void texture(String key, byte[] file) {
        try {
            var texture = new ModelTexture(class_1011.method_4309(new java.io.ByteArrayInputStream(file)), file, false);
            RareCandy.runLater(() -> {
                var loader = GenerationsTextureLoader.INSTANCE;
                // An older copy would otherwise stay in use and this one would never be freed.
                if (loader.has(key)) loader.remove(key);
                loader.register(key, texture.upload("model"));
            });
        } catch (Throwable error) {
            Skins.LOG.warn("Could not read the texture {}", key, error);
        }
    }

    public static void tick(List<class_2960> wanted, Map<class_2960, CompiledModel> loaded, Map<class_2960, Double> times) {
        double now = MinecraftClientGameProvider.getTimePassed();
        if (!wanted.isEmpty()) {
            for (var name : new ArrayList<>(wanted)) {
                if (BROKEN.contains(name)) continue;   // stays on the list, so nobody asks for it again
                try {
                    loaded.put(name, CompiledModel.of(name));
                    times.put(name, now);
                    wanted.remove(name);
                } catch (RuntimeException error) {
                    BROKEN.add(name);
                    Skins.LOG.warn("The model {} could not be loaded", name);
                }
            }
        }
        if (now - checked < .25) return;
        checked = now;
        // At most one is freed at a time, and only once it has finished loading.
        class_2960 oldest = null;
        double since = Double.MAX_VALUE;
        for (var e : times.entrySet()) if (e.getValue() < since) {
            var model = loaded.get(e.getKey());
            if (model != null && (model.renderObject == null || !model.renderObject.isReady())) continue;
            oldest = e.getKey();
            since = e.getValue();
        }
        double idle = now - since;
        if (oldest == null || !(brief ? idle > 1 : idle > OLD || loaded.size() > KEEP && idle > IDLE)) return;
        if (brief) checked = 0;
        times.remove(oldest);
        var model = loaded.remove(oldest);
        if (model != null) model.delete();
    }

    /** The original forgets glow textures and any that no material uses. */
    public static void freeTextures(CompiledModel model) {
        String start = model.getName() + "-";
        var loader = GenerationsTextureLoader.INSTANCE;
        for (String key : new ArrayList<>(loader.getREGULAR().keySet())) if (key.startsWith(start)) loader.remove(key);
    }

    /** Resources were reloaded, so a model that was missing before may exist now. */
    public static void forget(List<class_2960> wanted) {
        Pictures.forget();
        wanted.removeAll(BROKEN);
        BROKEN.clear();
    }
}
