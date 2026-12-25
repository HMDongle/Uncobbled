package holdmydongle.uncobbled.mixin;

import com.cobblemon.mod.common.client.render.models.blockbench.repository.RenderContext;
import holdmydongle.uncobbled.Holders;
import generations.gg.generations.core.generationscore.common.client.model.RareCandyAnimation;
import generations.gg.generations.core.generationscore.common.client.render.CobblemonInstanceProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RareCandyAnimation.class, remap = false)
abstract class RareCandyAnimationMixin {
    /** The original ignores the strength Cobblemon asks for, so every pose change snaps. */
    @Inject(method = "run", at = @At("HEAD"), cancellable = true)
    private void blend(RenderContext context, float seconds, float intensity, CallbackInfoReturnable<Boolean> info) {
        if (!(context.request(RenderContext.Companion.getPOSABLE_STATE()) instanceof CobblemonInstanceProvider provider)) return;
        var instance = provider.getInstance();
        var animation = ((RareCandyAnimation) (Object) this).getAnimation();
        if (instance == null || animation == null) return;
        double duration = animation.animationDuration / animation.ticksPerSecond;
        if (!animation.loops && seconds > duration && duration > 0) {
            info.setReturnValue(false);
            return;
        }
        if (((Holders.Blended) instance).uncobbled$blender().add(animation, seconds, intensity)) {
            instance.setAnimation(animation);
            animation.getFrameOffset(instance.currentAnimation);
        }
        info.setReturnValue(true);
    }
}
