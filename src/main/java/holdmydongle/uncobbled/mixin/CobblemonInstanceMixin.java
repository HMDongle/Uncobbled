package holdmydongle.uncobbled.mixin;

import holdmydongle.uncobbled.Holders;
import holdmydongle.uncobbled.PoseBlender;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CobblemonInstance;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CobblemonInstance.class, remap = false)
abstract class CobblemonInstanceMixin implements Holders.Blended {
    @Unique private final PoseBlender uncobbled$blender = new PoseBlender();
    @Unique private int uncobbled$lastDraw = -1;

    @Override public PoseBlender uncobbled$blender() { return uncobbled$blender; }

    @Override public boolean uncobbled$claim(int draw) {
        if (draw == uncobbled$lastDraw) return false;
        uncobbled$lastDraw = draw;
        return true;
    }

    @Inject(method = "getTransforms", at = @At("HEAD"), cancellable = true)
    private void useBlendedPose(CallbackInfoReturnable<Matrix4f[]> info) {
        Matrix4f[] pose = uncobbled$blender.matrices();
        if (pose != null) info.setReturnValue(pose);
    }
}
