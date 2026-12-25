package holdmydongle.uncobbled.mixin;

import com.cobblemon.mod.common.client.render.VaryingRenderableResolver;
import generations.gg.generations.core.generationscore.common.client.model.RareCandyBoneKt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Set;

@Mixin(value = RareCandyBoneKt.class, remap = false)
public interface VariantAccessor {
    @Invoker("getResolvedVariant") static String uncobbled$variant(VaryingRenderableResolver resolver, Set<String> aspects) { throw new AssertionError(); }
}
