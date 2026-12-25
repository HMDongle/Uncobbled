package holdmydongle.uncobbled.mixin;

import gg.generations.rarecandy.renderer.rendering.RareCandy;
import holdmydongle.uncobbled.Models;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Queue;

/** Finished models are handed over a few at a time instead of all in one frame. */
@Mixin(value = RareCandy.class, remap = false)
abstract class RareCandyMixin {
    @Inject(method = "update", at = @At("HEAD"))
    private void begin(double seconds, CallbackInfo info) { Models.beginUploads(); }

    @Redirect(method = "update", at = @At(value = "INVOKE", target = "Ljava/util/Queue;poll()Ljava/lang/Object;"))
    private Object next(Queue<?> tasks) { return Models.mayUpload() ? tasks.poll() : null; }
}
