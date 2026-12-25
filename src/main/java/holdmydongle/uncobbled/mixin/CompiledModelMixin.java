package holdmydongle.uncobbled.mixin;

import holdmydongle.uncobbled.Models;
import holdmydongle.uncobbled.Skins;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CompiledModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CompiledModel.class, remap = false)
abstract class CompiledModelMixin {
    @Inject(method = "delete", at = @At("HEAD"))
    private void releaseSkins(CallbackInfo info) { Skins.release((CompiledModel) (Object) this); }

    @Inject(method = "delete", at = @At("RETURN"))
    private void releaseTextures(CallbackInfo info) { Models.freeTextures((CompiledModel) (Object) this); }
}
