package holdmydongle.uncobbled;

import com.cobblemon.mod.common.client.render.ModelAssetVariation;
import com.cobblemon.mod.common.client.render.VaryingRenderableResolver;
import com.cobblemon.mod.common.client.render.models.blockbench.PosableState;
import net.minecraft.class_2960;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

/**
 * Chooses the smooth model whenever it shows the same form as Callisto's block model. Costumes and forms that only
 * Callisto has keep Callisto's model.
 */
public final class Forms {
    public record Pick(class_2960 model, class_2960 poser, boolean smooth) {}

    private static final Pick KEEP = new Pick(null, null, false);
    private static final Set<String> SKIN = Set.of("shiny", "exalted", "luminous");
    /** Callisto's own looks have models of their own, even where the name is that of a themed recolour (Shadow Lugia). */
    static boolean ours(class_2960 model) { return model != null && model.method_12832().startsWith("callisto_"); }

    static final Set<String> EFFECTS = Set.of("vintage", "pastel", "shadow", "sketch", "galaxy", "cartoon", "paradox");
    private static final Set<String> HARMLESS = Set.of("alpha_eyes", "legacy", "male", "female", "natural-trim", "power-construct");
    private static final Pattern SUFFIX = Pattern.compile("(.+)-(cloak|rider|form|forme|mode|trim|fusion|cape|color|sea|plate|memory|style|drive|segment-form)");

    /** Names that the general renaming rule below does not cover. */
    private static final Map<String, Map<String, List<String>>> NAMES = Map.ofEntries(
        Map.entry("calyrex", Map.of("ice-rider", List.of("icerider"), "shadow-rider", List.of("shadowrider"), "ice", List.of("icerider"), "shadow", List.of("shadowrider"))),
        Map.entry("cherrim", Map.of("sunshine-form", List.of("sunny"))),
        Map.entry("furfrou", Map.of("debutante-trim", List.of("deputante"))),
        Map.entry("wishiwashi", Map.of("school-form", List.of("schooling"))),
        Map.entry("eiscue", Map.of("noice_face", List.of("no_ice"))),
        Map.entry("meloetta", Map.of("pirouette-forme", List.of("piroette"))),
        Map.entry("oricorio", Map.of("pom_pom-style", List.of("pom-pom"), "pom_pom", List.of("pom-pom"))),
        Map.entry("urshifu", Map.of("rapid_strike-style", List.of("rapid"), "rapid-strike", List.of("rapid", "rapid_strike-style"), "single_strike-style", List.of("single"))),
        Map.entry("zygarde", Map.of("complete-percent", List.of("complete", "50%"))),
        Map.entry("unown", Map.of("character-!", List.of("exclamation"), "character-?", List.of("questionmark"))));

    /** The first name is assumed when a Pokemon carries none of the group. */
    private static final Map<String, List<String>> DEFAULTS = Map.ofEntries(
        Map.entry("burmy", List.of("plant", "sandy", "trash")), Map.entry("wormadam", List.of("plant", "sandy", "trash")),
        Map.entry("gastrodon", List.of("west", "east")), Map.entry("shellos", List.of("west", "east")),
        Map.entry("lycanroc", List.of("midday", "dusk", "midnight")), Map.entry("basculin", List.of("redstriped", "bluestriped", "whitestriped")),
        Map.entry("dudunsparce", List.of("two", "three")), Map.entry("maushold", List.of("maushold-family-three", "maushold-family-four")),
        Map.entry("gourgeist", List.of("pumpkin-size-average", "pumpkin-size-small", "pumpkin-size-large", "pumpkin-size-super")),
        Map.entry("pumpkaboo", List.of("pumpkin-size-average", "pumpkin-size-small", "pumpkin-size-large", "pumpkin-size-super")),
        Map.entry("oricorio", List.of("baile", "pom-pom", "pa'u", "sensu")), Map.entry("sawsbuck", List.of("spring", "summer", "autumn", "winter")),
        Map.entry("tatsugiri", List.of("tatsugiri-texture-curly", "tatsugiri-texture-droopy", "tatsugiri-texture-stretchy")),
        Map.entry("toxtricity", List.of("amped", "lowkey")), Map.entry("urshifu", List.of("single", "rapid")),
        Map.entry("zygarde", List.of("50%", "10%", "complete")),
        Map.entry("unown", List.of("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z", "exclamation", "questionmark")));

    /** The same for species with long lists: what all the names have in common, then the one to assume. */
    private static final Map<String, List<String>> ASSUME = Map.of(
        "alcremie", List.of("cream-", "cream-vanilla"), "deerling", List.of("spring|summer|autumn|winter", "spring"), "minior", List.of("-core", "red-core"),
        "flabebe", List.of("flower-", "flower-red"), "floette", List.of("flower-", "flower-red"), "florges", List.of("flower-", "flower-red"),
        "squawkabilly", List.of("squawkabilly-color-", "squawkabilly-color-green"), "vivillon", List.of("vivillon-wings-", "vivillon-wings-meadow"));

    private static final Map<VaryingRenderableResolver, Map<Set<String>, Pick>> PICKS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<VaryingRenderableResolver, Map<Set<String>, Set<String>>> NAMED = Collections.synchronizedMap(new WeakHashMap<>());

    private Forms() {}

    /** The aspects plus the names the smooth models use for them. */
    public static Set<String> named(VaryingRenderableResolver resolver, Set<String> aspects) {
        var made = NAMED.computeIfAbsent(resolver, r -> Collections.synchronizedMap(new HashMap<>()));
        Set<String> known = made.get(aspects);
        if (known == null) made.put(Set.copyOf(aspects), known = expand(resolver.getName().method_12832(), aspects, true));
        return known;
    }

    static Set<String> expand(String species, Set<String> aspects, boolean defaults) {
        var out = new HashSet<>(aspects);
        var special = NAMES.getOrDefault(species, Map.of());
        for (String a : aspects) {
            out.addAll(special.getOrDefault(a, List.of()));
            var m = SUFFIX.matcher(a);
            if (m.matches()) {
                String stem = m.group(1).replaceAll("-segment$", "");
                out.add(stem);
                out.add(stem.replace("_", ""));
            }
            if (a.startsWith("character-")) out.add(a.substring(10));
            if (a.endsWith("-cap")) out.add(a.substring(0, a.length() - 4) + "cap");
            if (a.endsWith("-core")) out.add(a.substring(0, a.length() - 5) + "_core");
            if (a.endsWith("-percent")) out.add(a.substring(0, a.length() - 8) + "%");
        }
        // These colours are always given to shiny Pokemon, so shiny is the right stand-in when there is no matched colour.
        if (aspects.contains("exalted") || aspects.contains("luminous")) out.add("shiny");
        if (defaults) {
            var group = DEFAULTS.get(species);
            if (group != null && Collections.disjoint(group, out)) {
                out.add(group.get(0));
                if (species.equals("urshifu")) out.add("single_strike-style");
            }
            var assume = ASSUME.get(species);
            if (assume != null && aspects.stream().noneMatch(Pattern.compile(assume.get(0)).asPredicate())) out.add(assume.get(1));
        }
        return out;
    }

    public static boolean isSmooth(class_2960 model) { return model != null && model.method_12832().endsWith(".pk"); }

    /** What Cobblemon would show if the smooth models were not there. */
    public static Pick original(VaryingRenderableResolver resolver, PosableState state) {
        class_2960 model = null, poser = null;
        var all = resolver.getVariations();
        for (int i = all.size() - 1; i >= 0 && (model == null || poser == null); i--) {
            ModelAssetVariation v = all.get(i);
            boolean ours = isSmooth(v.getModel()) || v.getPoser() != null && v.getPoser().method_12836().equals("generations_core");
            if (ours || v.getModel() == null && v.getPoser() == null || !v.fits(state)) continue;
            if (model == null) model = v.getModel();
            if (poser == null) poser = v.getPoser();
        }
        return model == null || poser == null ? KEEP : new Pick(model, poser, false);
    }

    public static Pick pick(VaryingRenderableResolver resolver, Set<String> aspects) {
        var made = PICKS.computeIfAbsent(resolver, r -> Collections.synchronizedMap(new HashMap<>()));
        Pick known = made.get(aspects);
        if (known == null) made.put(Set.copyOf(aspects), known = find(resolver, aspects));
        return known;
    }

    private static Pick find(VaryingRenderableResolver resolver, Set<String> aspects) {
        String species = resolver.getName().method_12832();
        Set<String> names = named(resolver, aspects);
        ModelAssetVariation current = null, best = null;
        int score = Integer.MIN_VALUE;
        for (ModelAssetVariation v : resolver.getVariations()) {
            if (v.getModel() == null) continue;
            Set<String> needs = v.getAspects();
            // A scripted condition can change at any moment, so leave those to Cobblemon.
            if (v.getCondition() != null) return KEEP;
            if (aspects.containsAll(needs)) current = v;
            if (!isSmooth(v.getModel()) || v.getPoser() == null || !names.containsAll(needs) || !Collections.disjoint(needs, EFFECTS) && !ours(v.getModel())) continue;
            int points = needs.size();
            for (String a : needs) if (a.equals("gmax") || a.startsWith("mega") || a.equals("primal")) points += 5;
            boolean galar = v.getModel().method_12832().contains("galarian");
            if (galar != aspects.contains("galarian")) points -= 1;
            if (points >= score) { best = v; score = points; }
        }
        if (best == null) return KEEP;
        if (current != null && !isSmooth(current.getModel()) && !covers(species, best.getAspects(), current.getAspects())) return KEEP;
        return new Pick(best.getModel(), best.getPoser(), true);
    }

    /** True when the smooth model already shows everything that Callisto's block model was made for. */
    private static boolean covers(String species, Set<String> smooth, Set<String> wanted) {
        for (String a : wanted) {
            if (SKIN.contains(a) || HARMLESS.contains(a) || smooth.contains(a) || a.endsWith("-plate") || a.endsWith("-memory")) continue;
            if (Collections.disjoint(expand(species, Set.of(a), false), smooth)) return false;
        }
        return true;
    }
}
