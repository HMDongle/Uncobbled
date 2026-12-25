package holdmydongle.uncobbled.mixin;

import gg.generations.rarecandy.renderer.components.MultiRenderObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The original calls a model ready as soon as its first part is, so it could be drawn with parts missing. */
@Mixin(value = MultiRenderObject.class, remap = false)
abstract class MultiRenderObjectMixin {
    @Unique private volatile boolean uncobbled$complete;

    /** This is the last step of loading. */
    @Inject(method = "updateDimensions", at = @At("RETURN"))
    private void complete(CallbackInfo info) { uncobbled$complete = true; }

    @Inject(method = "isReady", at = @At("HEAD"), cancellable = true)
    private void wait(CallbackInfoReturnable<Boolean> info) { if (!uncobbled$complete) info.setReturnValue(false); }
}
