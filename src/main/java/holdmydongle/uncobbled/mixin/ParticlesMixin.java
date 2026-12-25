package holdmydongle.uncobbled.mixin;

import holdmydongle.uncobbled.Aura;
import net.minecraft.class_4184;
import net.minecraft.class_702;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The light around Exalted Pokemon is drawn together with the game's particles, so shader packs treat it the same way. */
@Mixin(value = class_702.class, remap = false)
abstract class ParticlesMixin {
    @Inject(method = "method_3049", at = @At("TAIL"))
    private void aura(class_765 lightmap, class_4184 camera, float delta, CallbackInfo info) { Aura.draw(lightmap, camera, delta); }
}