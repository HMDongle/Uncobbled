package holdmydongle.uncobbled.mixin;

import com.cobblemon.mod.common.client.render.VaryingRenderableResolver;
import com.cobblemon.mod.common.client.render.models.blockbench.repository.RenderContext;
import holdmydongle.uncobbled.Alpha;
import holdmydongle.uncobbled.EntityMesh;
import holdmydongle.uncobbled.Exalted;
import holdmydongle.uncobbled.Forms;
import holdmydongle.uncobbled.Holders;
import holdmydongle.uncobbled.MenuDraw;
import holdmydongle.uncobbled.Shaders;
import holdmydongle.uncobbled.Skins;
import holdmydongle.uncobbled.WorldDraw;
import generations.gg.generations.core.generationscore.common.client.model.RareCandyBone;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CobblemonInstance;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.CompiledModel;
import gg.generations.rarecandy.renderer.rendering.ObjectInstance;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Set;

@Mixin(value = RareCandyBone.class, remap = false)
abstract class RareCandyBoneMixin {
    /** Variants are listed under the smooth pack's own form names. */
    @ModifyArg(method = "getVariant", at = @At(value = "INVOKE", target = "Lgenerations/gg/generations/core/generationscore/common/client/model/RareCandyBoneKt;access$getResolvedVariant(Lcom/cobblemon/mod/common/client/render/VaryingRenderableResolver;Ljava/util/Set;)Ljava/lang/String;"), index = 1)
    private Set<String> variant(VaryingRenderableResolver resolver, Set<String> aspects) {
        return Forms.named(resolver, aspects);
    }

    @Redirect(method = "renderModel", at = @At(value = "INVOKE", target = "Lgenerations/gg/generations/core/generationscore/common/client/render/rarecandy/CompiledModel;render(Lgg/generations/rarecandy/renderer/rendering/ObjectInstance;Lnet/minecraft/class_4597;)V"))
    private void draw(CompiledModel model, ObjectInstance instance, class_4597 fallback,
                      RenderContext context, class_4588 consumer, class_4587 matrices, int light, int overlay, int color) {
        var keys = RenderContext.Companion;
        class_4597 source = WorldDraw.source();
        boolean framed = MenuDraw.framed();
        // The smooth pack only paints during the world, so everything else has to be drawn right here.
        boolean direct = framed || !WorldDraw.world() || Shaders.active();
        instance.setVariant(Skins.choose(model, instance.variant(), context.request(keys.getSPECIES()), context.request(keys.getASPECTS()), direct));
        if (!framed && WorldDraw.world() && instance instanceof CobblemonInstance shown && model.renderObject != null && model.renderObject.isReady()) { Exalted.measure(model, shown); Alpha.measure(model, shown); }
        if (!direct || !(instance instanceof CobblemonInstance pokemon)) {
            model.render(instance, fallback);
        } else if (model.renderObject != null && model.renderObject.isReady()) {
            if (framed) MenuDraw.draw(model, pokemon, fallback, light, overlay, color);
            else if (source != null) {
                if (((Holders.Blended) pokemon).uncobbled$claim(WorldDraw.id())) EntityMesh.draw(model, pokemon, source, light, overlay, color);
            } else if (!WorldDraw.world() || !Shaders.shadows()) EntityMesh.draw(model, pokemon, fallback, light, overlay, color);
        }
    }
}
