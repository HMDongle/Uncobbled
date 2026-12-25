package holdmydongle.uncobbled.mixin;

import com.cobblemon.mod.common.client.render.models.blockbench.PosableModel;
import com.cobblemon.mod.common.client.render.models.blockbench.PosableState;
import holdmydongle.uncobbled.Holders;
import generations.gg.generations.core.generationscore.common.client.render.CobblemonInstanceProvider;
import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PosableModel.class, remap = false)
abstract class PosableModelMixin {
    @Inject(method = "applyAnimations", at = @At("HEAD"))
    private void beginBlend(class_1297 entity, PosableState state, float a, float b, float c, float d, float e, CallbackInfo info) {
        if (state instanceof CobblemonInstanceProvider provider && provider.getInstance() instanceof Holders.Blended blended) blended.uncobbled$blender().begin();
    }
}
