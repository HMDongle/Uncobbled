package holdmydongle.uncobbled.mixin;

import net.minecraft.class_287;
import net.minecraft.class_293;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Shader packs switch buffers to a format of their own, so the actual one has to be looked up. */
@Mixin(value = class_287.class, remap = false)
public interface BufferAccessor {
    @Accessor("field_1565") class_293 uncobbled$format();
}
