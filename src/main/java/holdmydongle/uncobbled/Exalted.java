package holdmydongle.uncobbled;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import net.minecraft.class_310;
import net.minecraft.class_4066;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Finds the Exalted Pokemon nearby and what their light should look like. Aura draws it. */
public final class Exalted {
    private static final int REACH = 48, MOST = 10;
    /** For the few that have no Exalted skin of their own. */
    private static final Map<String, int[]> PLAIN = Map.ofEntries(
        Map.entry("water", new int[] {0x3FA9F5, 0x9BE8FF}), Map.entry("fire", new int[] {0xFF7A1F, 0xFFC23D}), Map.entry("grass", new int[] {0x6FD34B, 0xC8F27A}),
        Map.entry("electric", new int[] {0xFFE033, 0x57C7FF}), Map.entry("ice", new int[] {0x8FE3FF, 0xFFFFFF}), Map.entry("fighting", new int[] {0xE2492F, 0xFFB15C}),
        Map.entry("poison", new int[] {0xB45CF0, 0x7CE04A}), Map.entry("ground", new int[] {0xFFA04A, 0xF2D28E}), Map.entry("flying", new int[] {0xA8CCFF, 0xFFFFFF}),
        Map.entry("psychic", new int[] {0xFF5FA8, 0xC27BFF}), Map.entry("bug", new int[] {0xB7E33A, 0xFFF59B}), Map.entry("rock", new int[] {0xE0C27A, 0xFFF0C8}),
        Map.entry("ghost", new int[] {0x8A6BFF, 0x4DE3E8}), Map.entry("dragon", new int[] {0x7A5CFF, 0x44D7FF}), Map.entry("dark", new int[] {0xC04A78, 0x8A5CC8}),
        Map.entry("steel", new int[] {0xBFD6EA, 0xFFFFFF}), Map.entry("fairy", new int[] {0xFF9EDB, 0xFFF3A6}));

    /** Width and height of the model as it was last drawn, by entity id. The game's own box is far smaller for legendaries. */
    private static final Map<Integer, float[]> SEEN = new HashMap<>();
    private static final Map<String, int[]> COLORS = new HashMap<>();
    private static PokemonEntity drawing;
    private static List<PokemonEntity> near = List.of();

    private Exalted() {}

    /** Sizes measured on one set of models do not fit the other. */
    static void forget() { SEEN.clear(); }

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

    static float width(PokemonEntity e) {
        float[] seen = SEEN.get(e.method_5628());
        return Math.max(.6f, Math.min(4, seen == null ? e.method_17681() : Math.max(seen[0], e.method_17681())));
    }
    static float height(PokemonEntity e) {
        float[] seen = SEEN.get(e.method_5628());
        return Math.max(.6f, Math.min(8, seen == null ? e.method_17682() : seen[1]));
    }

    private static boolean shows(PokemonEntity e) {
        return e.getAspects().contains("exalted") && !e.method_5767() && e.getBeamMode() == 0 && e.field_6012 > 10;
    }

    /** Plays only the sound of Cobblemon's shiny sparkle. False if this Pokemon has no effects of its own. */
    public static boolean chime(PokemonEntity e, boolean wild) {
        if (!Settings.get().exaltedParticles || !e.getAspects().contains("exalted")) return false;
        var sound = net.minecraft.class_3414.method_47908(net.minecraft.class_2960.method_60655("cobblemon", wild ? "particle.wild_shiny_ambient_chime" : "particle.shiny_ambient_chime"));
        e.method_37908().method_8486(e.method_23317(), e.method_23318(), e.method_23321(), sound, net.minecraft.class_3419.field_15254, 1, .8f + .4f * (float) Math.random(), false);
        return true;
    }

    /** The nearest few, looked up once a tick. */
    public static void tick(class_310 client) {
        near = List.of();
        if (client.field_1687 == null || client.field_1724 == null || !Settings.get().exaltedParticles) return;
        List<PokemonEntity> found = null;
        for (var entity : client.field_1687.method_18112()) {
            if (!(entity instanceof PokemonEntity e) || !shows(e) || e.method_5858(client.field_1724) > REACH * REACH) continue;
            if (found == null) found = new ArrayList<>();
            found.add(e);
        }
        if (found == null) { SEEN.clear(); return; }
        if (SEEN.size() > 200) SEEN.clear();
        if (found.size() > MOST) {
            found.sort(Comparator.comparingDouble(e -> e.method_5858(client.field_1724)));
            found = new ArrayList<>(found.subList(0, MOST));
        }
        near = found;
        remember();
    }

    /** Where each one was during the last ticks, so that what it leaves behind can trail. */
    private static final int KEPT = 100;
    private static final Map<Integer, double[]> PAST = new HashMap<>();
    private static int now;

    private static void remember() {
        now++;
        PAST.keySet().removeIf(id -> near.stream().noneMatch(e -> e.method_5628() == id));
        for (var e : near) {
            double[] p = PAST.get(e.method_5628());
            boolean fresh = p == null;
            if (fresh) PAST.put(e.method_5628(), p = new double[KEPT * 3]);
            for (int i = fresh ? 0 : now % KEPT; i < (fresh ? KEPT : now % KEPT + 1); i++) { p[i * 3] = e.method_23317(); p[i * 3 + 1] = e.method_23318(); p[i * 3 + 2] = e.method_23321(); }
        }
    }

    /** How far away from its present place it was this many seconds ago. */
    static void behind(PokemonEntity e, float seconds, Vector3f out) {
        double[] p = PAST.get(e.method_5628());
        out.set(0);
        if (p == null) return;
        float back = Math.min(KEPT - 3, seconds * 20);
        int i = Math.floorMod(now - (int) back, KEPT) * 3, j = Math.floorMod(now - (int) back - 1, KEPT) * 3, k = now % KEPT * 3;
        float u = back - (int) back;
        out.set((float) (p[i] + (p[j] - p[i]) * u - p[k]), (float) (p[i + 1] + (p[j + 1] - p[i + 1]) * u - p[k + 1]), (float) (p[i + 2] + (p[j + 2] - p[i + 2]) * u - p[k + 2]));
        // It was moved from somewhere else entirely.
        if (out.lengthSquared() > 144) out.set(0);
    }

    static List<PokemonEntity> near(class_310 client) { return near; }

    static float strength(class_310 client, PokemonEntity e) {
        class_4066 option = client.field_1690.method_42475().method_41753();
        float amount = Settings.get().exaltedAmount * (option == class_4066.field_18197 ? 1 : option == class_4066.field_18198 ? .75f : .45f);
        // Riding in first person would otherwise fill the screen.
        return client.field_1724.method_5854() == e && client.field_1690.method_31044().method_31034() ? amount * .2f : amount;
    }

    static String element(PokemonEntity e) { return e.getExposedForm().getPrimaryType().getName().toLowerCase(java.util.Locale.ROOT); }

    /** The two liveliest colours of its own Exalted skin. */
    static int[] colors(PokemonEntity e) {
        String species = e.getExposedSpecies().getResourceIdentifier().toString();
        return COLORS.computeIfAbsent(species + e.getAspects(), key -> {
            int[] made = SkinTable.lively(species, e.getAspects());
            return made == null ? PLAIN.getOrDefault(element(e), new int[] {0xFFE9A8, 0xFFFFFF}) : made;
        });
    }
}