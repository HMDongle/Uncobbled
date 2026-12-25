package holdmydongle.uncobbled;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.client.render.models.blockbench.repository.VaryingModelRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Only for building the mod: makes the pictures that ship with it. Nothing in the game calls this. */
public final class PictureSet {
    private static final List<Set<String>> SKINS = List.of(Set.of(), Set.of("shiny"), Set.of("luminous"), Set.of("exalted"), Set.of("shiny", "luminous"), Set.of("shiny", "exalted"));
    private static final List<Set<String>> GENDERS = List.of(Set.of(), Set.of("male"), Set.of("female"));

    private PictureSet() {}

    /** Queues every picture that is not in the folder yet and returns how many there are in total. */
    public static int start(Path folder) {
        Pictures.folder = folder;
        Models.brief = true;
        Skins.WORKER.setMaximumPoolSize(8);
        Skins.WORKER.setCorePoolSize(8);
        var seen = new HashSet<String>();
        for (var entry : new ArrayList<>(VaryingModelRepository.INSTANCE.getVariations().entrySet())) {
            var resolver = entry.getValue();
            if (PokemonSpecies.getByIdentifier(resolver.getName()) == null) continue;
            var forms = new LinkedHashSet<Set<String>>();
            forms.add(Set.of());
            for (var variation : resolver.getVariations()) forms.add(without(variation.getAspects()));
            for (var look : SkinTable.looks(resolver.getName().toString())) forms.add(without(look));
            // The server never uses the themed recolours, and any other picture is made when it is first needed.
            forms.removeIf(form -> !java.util.Collections.disjoint(form, Forms.EFFECTS) && resolver.getVariations().stream().noneMatch(v -> Forms.ours(v.getModel()) && form.equals(v.getAspects())));
            for (var form : forms) for (var gender : GENDERS) for (var skin : SKINS) {
                if (!gender.isEmpty() && (form.contains("male") || form.contains("female"))) continue;
                var aspects = new HashSet<>(form);
                aspects.addAll(gender);
                aspects.addAll(skin);
                var want = Pictures.want(resolver, aspects);
                if (want != null && seen.add(want.key()) && !Files.exists(folder.resolve(Pictures.file(want.key())))) Pictures.QUEUE.put(want.key(), want);
            }
        }
        return seen.size();
    }

    public static int left() { return Pictures.QUEUE.size(); }

    private static Set<String> without(Set<String> aspects) {
        var out = new HashSet<>(aspects);
        out.removeAll(Set.of("shiny", "luminous", "exalted", "alpha_eyes"));
        return out;
    }
}
