package holdmydongle.uncobbled.mixin;

import com.cobblemon.mod.common.client.render.item.PokemonItemRenderer;
import com.cobblemon.mod.common.client.render.models.blockbench.repository.VaryingModelRepository;
import com.cobblemon.mod.common.item.PokemonItem;
import holdmydongle.uncobbled.MenuDraw;
import holdmydongle.uncobbled.Pictures;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_5253;
import net.minecraft.class_811;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Figures and plushies in inventories, hands, item frames and on the ground. */
@Mixin(value = PokemonItemRenderer.class, remap = false)
abstract class PokemonItemMixin {
    /** Slots show a ready-made picture. Only when there is none does the model itself get drawn. */
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void picture(class_1799 stack, class_811 mode, class_4587 matrices, class_4597 source, int light, int overlay, CallbackInfo info) {
        if (mode != class_811.field_4317 || !(stack.method_7909() instanceof PokemonItem item)) return;
        var shown = item.getSpeciesAndAspects(stack);
        if (shown == null) return;
        var resolver = VaryingModelRepository.INSTANCE.getVariations().get(shown.getFirst().getResourceIdentifier());
        class_2960 picture = resolver == null ? null : Pictures.show(resolver, shown.getSecond());
        if (picture == null) return;
        info.cancel();
        var tint = item.tint(stack);
        if (!Pictures.isBlank(picture)) Pictures.slot(picture, matrices, source, class_5253.class_5254.method_59554(tint.w, tint.x, tint.y, tint.z), 0xF000F0);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/class_4587;method_22907(Lorg/joml/Quaternionf;)V"))
    private void begin(class_1799 stack, class_811 mode, class_4587 matrices, class_4597 source, int light, int overlay, CallbackInfo info) {
        MenuDraw.begin(matrices.method_23760().method_23761(), 0, -.8f, .95f, source);
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void end(class_1799 stack, class_811 mode, class_4587 matrices, class_4597 source, int light, int overlay, CallbackInfo info) { MenuDraw.end(); }
}