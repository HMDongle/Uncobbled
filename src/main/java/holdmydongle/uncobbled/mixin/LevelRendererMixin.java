package holdmydongle.uncobbled.mixin;

import holdmydongle.uncobbled.Aura;
import holdmydongle.uncobbled.WorldDraw;
import net.minecraft.class_4184;
import net.minecraft.class_757;
import net.minecraft.class_761;
import net.minecraft.class_765;
import net.minecraft.class_9779;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_761.class, remap = false)
abstract class LevelRendererMixin {
    @Inject(method = "method_22710", at = @At("HEAD"))
    private void begin(class_9779 time, boolean outline, class_4184 camera, class_757 game, class_765 light, Matrix4f a, Matrix4f b, CallbackInfo info) { WorldDraw.world(true); Aura.newFrame(); }

    @Inject(method = "method_22710", at = @At("RETURN"))
    private void end(class_9779 time, boolean outline, class_4184 camera, class_757 game, class_765 light, Matrix4f a, Matrix4f b, CallbackInfo info) { WorldDraw.world(false); }
}