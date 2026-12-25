package holdmydongle.uncobbled;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1799;
import net.minecraft.class_1921;
import net.minecraft.class_2338;
import net.minecraft.class_2388;
import net.minecraft.class_2390;
import net.minecraft.class_2392;
import net.minecraft.class_2394;
import net.minecraft.class_2396;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4066;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.class_5743;
import net.minecraft.class_7923;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Gives Exalted Pokemon a turning circle, a constant aura and a signature moment. Recipes are in uncobbled/effects.json. */
public final class Exalted {
    /** One stream of particles. n is particles per tick. from and to are ticks inside the signature moment. */
    private static final class Step {
        String shape, p;
        float n = 1, r = 1, h = 1, v = .05f, size = 1;
        int k = 3, from, to, life;
        float spread = .15f;
    }
    private static final class Theme {
        String[] colors;
        Step[] idle = {}, special = {};
        int every = 140;
    }
    private static final class Book { Map<String, Theme> themes; Map<String, String> species; }
    /** config/uncobbled.json, so players can turn things down. */
    private static final class Settings { boolean exaltedCircle = true, exaltedParticles = true; float exaltedAmount = 1; }

    private static final int REACH = 48, MOST = 10;
    private static final Random RANDOM = new Random();
    private static final Book BOOK = load();
    private static final Settings SETTINGS = settings();
    private static final class_2960 OUTER = class_2960.method_60655("uncobbled", "textures/exalted_outer.png");
    private static final class_2960 INNER = class_2960.method_60655("uncobbled", "textures/exalted_inner.png");
    private static final Map<String, class_2394> PARTICLES = new HashMap<>();
    private static final Set<String> BROKEN = new HashSet<>();

    /** Width and height of the model as it was last drawn, by entity id. The game's own box is far smaller for legendaries. */
    private static final Map<Integer, float[]> SEEN = new HashMap<>();
    private static PokemonEntity drawing;

    private Exalted() {}

    public static void drawing(PokemonEntity e) { drawing = e != null && shows(e) ? e : null; }

    /** Called while a smooth model is drawn in the world. The root matrix holds its real size. */
    public static void measure(generations.gg.generations.core.generationscore.common.client.render.rarecandy.CompiledModel model,
                               generations.gg.generations.core.generationscore.common.client.render.rarecandy.CobblemonInstance instance) {
        var e = drawing;
        if (e == null) return;
        Vector3f span = MenuDraw.span(model, instance);
        if (span == null) return;
        var m = instance.transformationMatrix();
        float x = span.x * m.getColumn(0, new Vector3f()).length(), y = span.y * m.getColumn(1, new Vector3f()).length(), z = span.z * m.getColumn(2, new Vector3f()).length();
        SEEN.put(e.method_5628(), new float[] {(float) Math.sqrt(x * z) * .8f, y});
    }

    private static float width(PokemonEntity e) {
        float[] seen = SEEN.get(e.method_5628());
        return Math.max(.6f, Math.min(4, seen == null ? e.method_17681() : Math.max(seen[0], e.method_17681())));
    }
    private static float height(PokemonEntity e) {
        float[] seen = SEEN.get(e.method_5628());
        return Math.max(.6f, Math.min(8, seen == null ? e.method_17682() : seen[1]));
    }

    private static Book load() {
        try (var in = new InputStreamReader(Exalted.class.getResourceAsStream("/uncobbled/effects.json"), StandardCharsets.UTF_8)) {
            return new Gson().fromJson(in, Book.class);
        } catch (Exception error) {
            Skins.LOG.error("Could not read the Exalted effects", error);
            var none = new Book();
            none.themes = Map.of();
            none.species = Map.of();
            return none;
        }
    }

    private static Settings settings() {
        var file = FabricLoader.getInstance().getConfigDir().resolve("uncobbled.json");
        try {
            if (Files.exists(file)) {
                var read = new Gson().fromJson(Files.readString(file), Settings.class);
                return read == null ? new Settings() : read;
            }
            var fresh = new Settings();
            Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(fresh));
            return fresh;
        } catch (Exception error) {
            Skins.LOG.warn("Could not read {}, using the normal settings", file, error);
            return new Settings();
        }
    }

    private static boolean shows(PokemonEntity e) {
        return e.getAspects().contains("exalted") && !e.method_5767() && e.getBeamMode() == 0 && e.field_6012 > 10;
    }

    /** Signature species first, then its two types. */
    private static Theme[] themes(PokemonEntity e) {
        String own = BOOK.species.get(e.getExposedSpecies().getResourceIdentifier().method_12832());
        var form = e.getExposedForm();
        Theme first = BOOK.themes.get(own != null ? own : form.getPrimaryType().getName().toLowerCase());
        Theme second = own != null || form.getSecondaryType() == null ? null : BOOK.themes.get(form.getSecondaryType().getName().toLowerCase());
        if (first == null) first = BOOK.themes.get("normal");
        return new Theme[] {first, second == null ? first : second};
    }

    private static int moment(PokemonEntity e, Theme theme) { return Math.floorMod(e.field_6012 + e.method_5628() * 37, theme.every); }

    private static int length(Theme theme) {
        int n = 1;
        for (Step s : theme.special) n = Math.max(n, s.to);
        return n;
    }

    public static void tick(class_310 client) {
        if (client.field_1687 == null || client.field_1724 == null || client.method_1493() || !SETTINGS.exaltedParticles) return;
        class_4066 option = client.field_1690.method_42475().method_41753();
        float amount = SETTINGS.exaltedAmount * (option == class_4066.field_18197 ? 1 : option == class_4066.field_18198 ? .5f : .12f);
        if (amount <= 0) return;
        List<PokemonEntity> near = null;
        for (var entity : client.field_1687.method_18112()) {
            if (!(entity instanceof PokemonEntity e) || !shows(e) || e.method_5858(client.field_1724) > REACH * REACH) continue;
            if (near == null) near = new ArrayList<>();
            near.add(e);
        }
        if (near == null) { SEEN.clear(); return; }
        if (SEEN.size() > 200) SEEN.clear();
        if (near.size() > MOST) near.sort(Comparator.comparingDouble(e -> e.method_5858(client.field_1724)));
        // A crowd shares the same total, so ten Exalted Pokemon cost little more than four.
        float share = amount * Math.min(1, 4f / Math.min(near.size(), MOST));
        for (int i = 0; i < Math.min(near.size(), MOST); i++) {
            var e = near.get(i);
            // Riding in first person would otherwise fill the screen.
            float mine = client.field_1724.method_5854() == e && client.field_1690.method_31044().method_31034() ? share * .25f : share;
            Theme[] t = themes(e);
            for (Step s : t[0].idle) run(client, e, t[0], s, mine * (t[1] == t[0] ? 1 : .65f), 0);
            if (t[1] != t[0]) for (Step s : t[1].idle) run(client, e, t[1], s, mine * .45f, 0);
            int now = moment(e, t[0]);
            for (Step s : t[0].special) if (now >= s.from && now < s.to) run(client, e, t[0], s, mine, (now - s.from + 1f) / (s.to - s.from));
        }
    }

    private static int count(float n) { int whole = (int) n; return whole + (RANDOM.nextFloat() < n - whole ? 1 : 0); }
    private static double spread(double size) { return (RANDOM.nextDouble() - .5) * 2 * size; }

    private static void run(class_310 client, PokemonEntity e, Theme theme, Step s, float amount, float u) {
        class_2394 kind = particle(theme, s.p);
        if (kind == null) return;
        double w = width(e), h = height(e);
        double x = e.method_23317(), y = e.method_23318(), z = e.method_23321(), time = e.field_6012 + e.method_5628() * 13;
        // Big Pokemon get more particles so the effect stays as dense as on small ones.
        int n = count(s.n * amount * (float) Math.min(2, .7 + w * .3));
        double grow = Math.sqrt(Math.max(1, w));
        for (int i = 0; i < n; i++) {
            double a = RANDOM.nextDouble() * Math.PI * 2, px, py, pz, vx = 0, vy = s.v, vz = 0;
            switch (s.shape) {
                case "orbit", "helix" -> {
                    int arm = RANDOM.nextInt(s.k);
                    double part = RANDOM.nextDouble(), turn = (time + part) * (s.shape.equals("orbit") ? .11 : .32) + arm * Math.PI * 2 / s.k;
                    double at = s.shape.equals("orbit") ? .5 + .42 * Math.sin((time + part) * .045 + arm * 2.1) : u;
                    double radius = w * .75 * s.r * (s.shape.equals("orbit") ? 1 : 1.15 - .5 * u);
                    px = Math.cos(turn) * radius; pz = Math.sin(turn) * radius; py = h * s.h * at + .1;
                }
                case "ring" -> {
                    double radius = w * .5 + s.r * w * 1.1 * u;
                    px = Math.cos(a) * radius; pz = Math.sin(a) * radius; py = .12;
                    vx = Math.cos(a) * s.v * grow; vz = Math.sin(a) * s.v * grow; vy = s.h * .08;
                }
                case "jets" -> {
                    // Spots stay put for the whole moment, then move for the next one.
                    int arm = RANDOM.nextInt(s.k);
                    double turn = arm * Math.PI * 2 / s.k + Math.floor((time - 1) / theme.every) * 1.7;
                    px = Math.cos(turn) * w * s.r + spread(s.spread * grow); pz = Math.sin(turn) * w * s.r + spread(s.spread * grow); py = .1;
                    double push = s.v * grow * (.55 + .45 * Math.sin(Math.PI * u)) * (.65 + RANDOM.nextDouble() * .5);
                    vx = spread(.035 * grow); vz = spread(.035 * grow); vy = push;
                }
                case "rise" -> {
                    double radius = Math.sqrt(RANDOM.nextDouble()) * w * .9 * s.r;
                    px = Math.cos(a) * radius; pz = Math.sin(a) * radius; py = .1; vy = s.v * (.5 + RANDOM.nextDouble());
                }
                case "sky" -> {
                    double radius = Math.sqrt(RANDOM.nextDouble()) * w * 1.1 * s.r;
                    px = Math.cos(a) * radius; pz = Math.sin(a) * radius; py = h * (1.15 + .35 * s.h) + .6; vy = -s.v;
                }
                case "burst" -> {
                    double up = RANDOM.nextDouble() * 2 - 1, flat = Math.sqrt(1 - up * up), radius = w * .5;
                    px = Math.cos(a) * flat * radius; pz = Math.sin(a) * flat * radius; py = h * .5 + up * h * .45;
                    vx = Math.cos(a) * flat * s.v * grow; vz = Math.sin(a) * flat * s.v * grow; vy = up * s.v * grow;
                }
                case "gather" -> {
                    double radius = w * 1.7 * s.r, life = Math.max(4, s.life);
                    px = Math.cos(a) * radius; pz = Math.sin(a) * radius; py = RANDOM.nextDouble() * h * 1.2;
                    vx = -px / life; vz = -pz / life; vy = (h * .5 - py) / life;
                }
                case "fountain" -> {
                    px = spread(w * .15); pz = spread(w * .15); py = h * .95;
                    vx = Math.cos(a) * s.v * .45 * grow; vz = Math.sin(a) * s.v * .45 * grow; vy = s.v * grow;
                }
                case "halo" -> {
                    double turn = a + time * .05;
                    px = Math.cos(turn) * w * .42 * s.r; pz = Math.sin(turn) * w * .42 * s.r; py = h * 1.12 + .15;
                }
                case "bolt" -> { bolt(client, kind, s, x, y, z, w, h); continue; }
                default -> {   // aura
                    double radius = w * (.45 + RANDOM.nextDouble() * .25) * s.r;
                    px = Math.cos(a) * radius; pz = Math.sin(a) * radius; py = RANDOM.nextDouble() * h * s.h;
                    vx = spread(.01); vz = spread(.01);
                }
            }
            spawn(client, kind, s, x + px, y + py, z + pz, vx, vy, vz);
        }
    }

    private static void bolt(class_310 client, class_2394 kind, Step s, double x, double y, double z, double w, double h) {
        double a = RANDOM.nextDouble() * Math.PI * 2, r = w * (.6 + RANDOM.nextDouble() * .8) * s.r;
        double px = Math.cos(a) * r, pz = Math.sin(a) * r, top = h * 1.5 * s.h + .8, bend = .18 * Math.sqrt(w);
        int steps = 7;
        double ax = px + spread(bend * 2), az = pz + spread(bend * 2), ay = top;
        for (int i = 1; i <= steps; i++) {
            double bx = px + spread(bend) * (i < steps ? 1 : 0), bz = pz + spread(bend) * (i < steps ? 1 : 0), by = top * (1 - (double) i / steps);
            int dots = Math.max(2, (int) (Math.sqrt((ax - bx) * (ax - bx) + (ay - by) * (ay - by) + (az - bz) * (az - bz)) / .11));
            for (int d = 0; d < dots; d++) {
                double t = (double) d / dots;
                spawn(client, kind, s, x + ax + (bx - ax) * t, y + ay + (by - ay) * t + .05, z + az + (bz - az) * t, 0, 0, 0);
            }
            ax = bx; ay = by; az = bz;
        }
    }

    private static void spawn(class_310 client, class_2394 kind, Step s, double x, double y, double z, double vx, double vy, double vz) {
        var made = client.field_1713.method_3056(kind, x, y, z, vx, vy, vz);
        if (made == null) return;
        // Many kinds pick their own speed when created, so set the wanted one afterwards.
        made.method_34753(vx, vy, vz);
        if (s.size != 1) made.method_3087(s.size);
        if (s.life > 0) made.method_3077(s.life + RANDOM.nextInt(Math.max(1, s.life / 3)));
    }

    private static Vector3f color(Theme theme, String index) {
        int c = Integer.parseInt(theme.colors[Integer.parseInt(index) % theme.colors.length], 16);
        return new Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f);
    }

    /** "flame", "dust:colour:size", "fade:colour:colour:size", "block:stone", "item:gold_nugget" */
    @SuppressWarnings("unchecked")
    private static class_2394 particle(Theme theme, String text) {
        String key = text.startsWith("dust") || text.startsWith("fade") ? text + String.join(",", theme.colors) : text;
        var known = PARTICLES.get(key);
        if (known != null || BROKEN.contains(key)) return known;
        try {
            String[] q = text.split(":");
            class_2394 made = switch (q[0]) {
                case "dust" -> new class_2390(color(theme, q[1]), Float.parseFloat(q[2]));
                case "fade" -> new class_5743(color(theme, q[1]), color(theme, q[2]), Float.parseFloat(q[3]));
                case "block" -> new class_2388((class_2396<class_2388>) type("block"), class_7923.field_41175.method_10223(class_2960.method_60656(q[1])).method_9564());
                case "item" -> new class_2392((class_2396<class_2392>) type("item"), new class_1799(class_7923.field_41178.method_10223(class_2960.method_60656(q[1]))));
                default -> (class_2394) type(q[0]);
            };
            PARTICLES.put(key, made);
            return made;
        } catch (Exception error) {
            BROKEN.add(key);
            Skins.LOG.warn("Unknown particle in the Exalted effects: {}", text);
            return null;
        }
    }

    private static class_2396<?> type(String name) {
        var type = class_7923.field_41180.method_10223(class_2960.method_60656(name));
        if (type == null) throw new IllegalArgumentException(name);
        return type;
    }

    /** Two thin rings on the ground that turn against each other and flare up during the signature moment. */
    public static void circle(PokemonEntity e, double x, double y, double z, float delta, class_4587 matrices, class_4597 source) {
        if (!SETTINGS.exaltedCircle || !shows(e)) return;
        Theme[] t = themes(e);
        float age = e.field_6012 + delta, w = width(e);
        int now = moment(e, t[0]), length = length(t[0]);
        float flare = now < length ? (float) Math.sin(Math.PI * (now + delta) / (length + 1)) : 0;
        float half = (w * .8f + .45f) * (1 + .18f * flare), fade = Math.min(1, (age - 10) / 20);
        float glow = fade * (.62f + .1f * (float) Math.sin(age * .08) + .28f * flare);
        matrices.method_22903();
        matrices.method_22904(x, y + .035, z);
        Matrix4f at = matrices.method_23760().method_23761();
        quad(source.getBuffer(class_1921.method_42600(OUTER)), new Matrix4f(at).rotateY(age * .012f), half, 0, tint(t[0], 0, glow));
        quad(source.getBuffer(class_1921.method_42600(INNER)), new Matrix4f(at).rotateY(-age * (.02f + .02f * flare)), half * .78f, .012f, tint(t[1], t[1] == t[0] ? 1 : 0, glow));
        matrices.method_22909();
    }

    private static int tint(Theme theme, int index, float glow) {
        return (int) (Math.max(0, Math.min(1, glow)) * 255) << 24 | Integer.parseInt(theme.colors[index % theme.colors.length], 16);
    }

    private static void quad(class_4588 out, Matrix4f m, float half, float up, int color) {
        var p = new Vector3f();
        for (int i = 0; i < 4; i++) {
            float u = i == 1 || i == 2 ? 1 : 0, v = i >= 2 ? 1 : 0;
            m.transformPosition(p.set((u * 2 - 1) * half, up, (v * 2 - 1) * half));
            out.method_23919(p.x, p.y, p.z, color, u, v, class_4608.field_21444, 0xF000F0, 0, 1, 0);
        }
    }
}
