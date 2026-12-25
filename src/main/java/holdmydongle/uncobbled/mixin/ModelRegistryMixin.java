package holdmydongle.uncobbled.mixin;

import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CompiledModel;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.ModelRegistry;
import holdmydongle.uncobbled.Models;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

/** The original drops every model after five unseen seconds and loads it from disk again. */
@Mixin(value = ModelRegistry.class, remap = false)
abstract class ModelRegistryMixin {
    @Shadow @Final private static List<class_2960> modelsToLoad;
    @Shadow @Final private static Map<class_2960, CompiledModel> CACHE;
    @Shadow @Final private static Map<class_2960, Double> TIMES;

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void keepRecent(CallbackInfo info) {
        info.cancel();
        Models.tick(modelsToLoad, CACHE, TIMES);
    }

    @Inject(method = "clear", at = @At("HEAD"))
    private static void reloaded(CallbackInfo info) { Models.forget(modelsToLoad); }
}
