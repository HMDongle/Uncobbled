package holdmydongle.uncobbled.mixin;

import com.cobblemon.mod.common.client.render.ModelLayer;
import com.cobblemon.mod.common.client.render.SpriteType;
import com.cobblemon.mod.common.client.render.VaryingRenderableResolver;
import com.cobblemon.mod.common.client.render.models.blockbench.PosableState;
import holdmydongle.uncobbled.Forms;
import holdmydongle.uncobbled.MenuDraw;
import holdmydongle.uncobbled.Pictures;
import holdmydongle.uncobbled.Settings;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = VaryingRenderableResolver.class, remap = false)
abstract class ResolverMixin {
    @Unique private Forms.Pick uncobbled$pick(PosableState state) {
        var resolver = (VaryingRenderableResolver) (Object) this;
        return Settings.get().newModels ? Forms.pick(resolver, state.getCurrentAspects()) : Forms.original(resolver, state);
    }

    @Inject(method = "getResolvedModel", at = @At("HEAD"), cancellable = true)
    private void model(PosableState state, CallbackInfoReturnable<class_2960> info) {
        var pick = uncobbled$pick(state);
        if (pick.model() != null) info.setReturnValue(pick.model());
    }

    @Inject(method = "getResolvedPoser", at = @At("HEAD"), cancellable = true)
    private void poser(PosableState state, CallbackInfoReturnable<class_2960> info) {
        var pick = uncobbled$pick(state);
        if (pick.poser() != null) info.setReturnValue(pick.poser());
    }

    /** Callisto's extra layers are drawn for its block models and do not line up with the smooth ones. */
    @Inject(method = "getResolvedLayers", at = @At("HEAD"), cancellable = true)
    private void layers(PosableState state, CallbackInfoReturnable<Iterable<ModelLayer>> info) {
        if (uncobbled$pick(state).smooth()) info.setReturnValue(List.of());
    }

    /** Slots and lists get a ready-made picture. Large views show the moving model as soon as it has loaded. */
    @Inject(method = "getSprite", at = @At("RETURN"), cancellable = true)
    private void picture(PosableState state, SpriteType type, CallbackInfoReturnable<class_2960> info) {
        var resolver = (VaryingRenderableResolver) (Object) this;
        if (uncobbled$pick(state).smooth()) {
            boolean moving = Pictures.making() || MenuDraw.large() && Pictures.live(resolver, state.getCurrentAspects());
            info.setReturnValue(moving ? null : Pictures.show(resolver, state.getCurrentAspects()));
            return;
        }
        class_2960 picture = info.getReturnValue();
        if (picture != null && picture.method_12836().equals("generations_core")) info.setReturnValue(null);
    }
}