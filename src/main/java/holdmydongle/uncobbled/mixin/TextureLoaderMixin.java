package holdmydongle.uncobbled.mixin;

import generations.gg.generations.core.generationscore.common.client.GenerationsTextureLoader;
import holdmydongle.uncobbled.Models;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The original adds textures to the game's list from its loading threads, which can lose or mix them up. */
@Mixin(value = GenerationsTextureLoader.class, remap = false)
abstract class TextureLoaderMixin {
    @Inject(method = "register(Ljava/lang/String;Ljava/lang/String;[B)V", at = @At("HEAD"), cancellable = true)
    private void inTurn(String key, String name, byte[] file, CallbackInfo info) {
        info.cancel();
        Models.texture(key, file);
    }
}
