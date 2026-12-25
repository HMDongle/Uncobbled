package holdmydongle.uncobbled.mixin;

import com.cobblemon.mod.common.client.entity.PokemonClientDelegate;
import holdmydongle.uncobbled.Exalted;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Exalted Pokemon have effects of their own, so Cobblemon's repeating shiny sparkle stays away. Its chime still plays. */
@Mixin(value = PokemonClientDelegate.class, remap = false)
abstract class SparkleMixin {
    @Inject(method = "playShinyEffect", at = @At("HEAD"), cancellable = true)
    private void own(String particle, CallbackInfo info) {
        if (particle.contains("sparkle") && Exalted.chime(((PokemonClientDelegate) (Object) this).getCurrentEntity(), particle.contains("wild"))) info.cancel();
    }
}