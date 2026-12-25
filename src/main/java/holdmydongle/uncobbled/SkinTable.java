package holdmydongle.uncobbled;

import com.google.gson.Gson;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Matched Luminous and Exalted colours, stored as one small file per species and read the first time it is needed. */
final class SkinTable {
    /**
     * model and variant name the textures this entry was matched on and must be painted over ("*" keeps the current ones).
     * looks lists when it applies: the in-game variant, then the aspects needed. m maps a material to its colour areas,
     * s holds the Callisto ramps as [source][frame][27 colour values, glow]. l is the older formula, kept for approved skins.
     */
    static final class Skin {
        String model, variant;
        String[][] looks;
        Map<String, float[][]> m;
        int[][][] s;
        float fps;
        float[][] l;
        boolean bodyOnly;

        int frames() {
            int n = 1;
            if (s != null) for (int[][] source : s) n = Math.max(n, source.length);
            return n;
        }

        Pixels.Result paint(Pixels image, String material, int frame) {
            if (l != null) return bodyOnly && material.toLowerCase(Locale.ROOT).contains("eye") ? null : image.legacy(l, bodyOnly);
            float[][] rows = m.get(material);
            if (rows == null) return null;
            var regions = new Pixels.Region[rows.length];
            for (int i = 0; i < rows.length; i++) {
                float[] r = rows[i];
                regions[i] = new Pixels.Region(r[0], r[1], r[2], r[3], r[4], (int) r[5]);
            }
            var sources = new Pixels.Source[s.length];
            for (int i = 0; i < s.length; i++) {
                int[] ramp = s[i][frame % s[i].length];
                sources[i] = new Pixels.Source(ramp, ramp[27] / 255f);
            }
            return image.repaint(regions, sources);
        }
    }

    private static final Map<String, Skin[]> CACHE = new HashMap<>();
    private static final Skin[] NONE = {};

    private SkinTable() {}

    /** The aspects of every look, without the variant name each one starts with. */
    static java.util.List<Set<String>> looks(String species) {
        var out = new java.util.ArrayList<Set<String>>();
        for (Skin skin : CACHE.computeIfAbsent(species, SkinTable::load)) for (String[] look : skin.looks)
            out.add(new java.util.HashSet<>(java.util.Arrays.asList(look).subList(1, look.length)));
        return out;
    }

    /** The two strongest colours of a skin, for the light around it. Glowing ones count most. */
    static int[] lively(String species, Set<String> aspects) {
        Skin best = null;
        int score = -1;
        for (Skin skin : CACHE.computeIfAbsent(species, SkinTable::load)) for (String[] look : skin.looks) {
            if (skin.s == null || look.length <= score || !aspects.containsAll(java.util.Arrays.asList(look).subList(1, look.length))) continue;
            best = skin; score = look.length;
        }
        if (best == null) return null;
        int first = 0, second = 0;
        float top = -1, next = -1;
        for (int round = 0; round < 2; round++) for (int[][] source : best.s) {
            int r = source[0][15], g = source[0][16], b = source[0][17], high = Math.max(r, Math.max(g, b)), low = Math.min(r, Math.min(g, b));
            float lively = (high - low) * (.35f + .65f * high / 255f) * (1 + source[0][27] / 510f) + high * .12f;
            // Light needs to be bright, whatever the shade on the body.
            float lift = 255f / Math.max(60, high);
            int rgb = Math.min(255, Math.round(r * lift)) << 16 | Math.min(255, Math.round(g * lift)) << 8 | Math.min(255, Math.round(b * lift));
            if (round == 0) { if (lively > top) { top = lively; first = rgb; } continue; }
            int apart = Math.abs((rgb >> 16 & 255) - (first >> 16 & 255)) + Math.abs((rgb >> 8 & 255) - (first >> 8 & 255)) + Math.abs((rgb & 255) - (first & 255));
            if (apart > 110 && lively > next) { next = lively; second = rgb; }
        }
        return new int[] {first, next < 0 ? Aura.mix(first, 0xFFFFFF, .55f) : second};
    }

    static Skin find(String species, String model, String variant, Set<String> aspects) {
        // Models of Callisto's own looks bring all their colours along.
        if (model.startsWith("callisto_")) return null;
        Skin best = null;
        int score = -1;
        for (Skin skin : CACHE.computeIfAbsent(species, SkinTable::load)) {
            if (!skin.model.equals("*") && !skin.model.equals(model)) continue;
            for (String[] look : skin.looks) {
                // The most specific look wins, and one made for this exact variant beats any that is not.
                int points = look.length + (look[0].equals(variant) || look[0].equals("*") ? 1000 : 0);
                if (points <= score) continue;
                boolean fits = true;
                for (int i = 1; i < look.length && fits; i++) fits = aspects.contains(look[i]);
                if (fits) { best = skin; score = points; }
            }
        }
        return best;
    }

    private static Skin[] load(String species) {
        var input = SkinTable.class.getResourceAsStream("/uncobbled/skins/" + species.replace(':', '_') + ".json");
        if (input == null) return NONE;
        try (var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, Skin[].class);
        } catch (Exception error) {
            Skins.LOG.error("Could not read the Callisto colours for {}", species, error);
            return NONE;
        }
    }
}
