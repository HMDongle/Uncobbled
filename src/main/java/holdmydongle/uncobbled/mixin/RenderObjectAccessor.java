package holdmydongle.uncobbled.mixin;

import gg.generations.rarecandy.renderer.components.RenderObject;
import gg.generations.rarecandy.renderer.model.Variant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(value = RenderObject.class, remap = false)
public interface RenderObjectAccessor {
    @Accessor("variants") Map<String, Variant> uncobbled$variants();
    @Accessor("variants") void uncobbled$variants(Map<String, Variant> variants);
}
