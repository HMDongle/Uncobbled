package holdmydongle.uncobbled.mixin;

import generations.gg.generations.core.generationscore.common.client.model.RareCandyActiveAnimation;
import generations.gg.generations.core.generationscore.common.client.model.RareCandyAnimation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RareCandyActiveAnimation.class, remap = false)
abstract class RareCandyActiveAnimationMixin {
    @Shadow @Final private RareCandyAnimation animation;

    /** Cobblemon expects seconds here, but the original returns animation ticks. */
    @Inject(method = "getDuration", at = @At("HEAD"), cancellable = true)
    private void inSeconds(CallbackInfoReturnable<Float> info) {
        var clip = animation.getAnimation();
        if (clip != null && clip.ticksPerSecond > 0) info.setReturnValue((float) (clip.animationDuration / clip.ticksPerSecond));
    }
}
