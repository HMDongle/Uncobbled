package holdmydongle.uncobbled.mixin;

import holdmydongle.uncobbled.Exalted;
import holdmydongle.uncobbled.Pictures;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_310.class, remap = false)
abstract class ClientTickMixin {
    @Inject(method = "method_1574", at = @At("TAIL"))
    private void effects(CallbackInfo info) {
        Exalted.tick((class_310) (Object) this);
        Pictures.tick((class_310) (Object) this);
    }
}