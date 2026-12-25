package holdmydongle.uncobbled.mixin;

import com.cobblemon.mod.common.api.gui.GuiUtilsKt;
import com.cobblemon.mod.common.client.render.models.blockbench.PosableState;
import holdmydongle.uncobbled.MenuDraw;
import holdmydongle.uncobbled.Pictures;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The small round pictures of the party beside the screen and in battle. */
@Mixin(value = GuiUtilsKt.class, remap = false)
abstract class PortraitMixin {
    private static final String DRAW = "drawPosablePortrait(Lnet/minecraft/class_2960;Lnet/minecraft/class_4587;FFZLcom/cobblemon/mod/common/client/render/models/blockbench/PosableState;FFFFFFZFFFF)V";

    @Inject(method = DRAW, at = @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/client/render/models/blockbench/repository/VaryingModelRepository;getSprite(Lnet/minecraft/class_2960;Lcom/cobblemon/mod/common/client/render/models/blockbench/PosableState;Lcom/cobblemon/mod/common/client/render/SpriteType;)Lnet/minecraft/class_2960;"))
    private static void begin(class_2960 species, class_4587 matrices, float scale, float size, boolean reversed, PosableState state, float a, float b, float c, float d, float e, float f,
                              boolean quirks, float g, float h, float i, float j, CallbackInfo info) {
        MenuDraw.begin(matrices.method_23760().method_23761(), 0, 1, .68f, null);
    }

    /** Only the middle of this square can be seen through the round window. */
    @Redirect(method = DRAW, at = @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/api/gui/GuiUtilsKt;renderSprite(Lnet/minecraft/class_4587;Lnet/minecraft/class_2960;)V"))
    private static void picture(class_4587 matrices, class_2960 picture) {
        if (!picture.method_12836().equals("uncobbled")) { GuiUtilsKt.renderSprite(matrices, picture); return; }
        float size = .68f / .95f * (Pictures.isFlat(picture) ? 1.35f : 1);
        matrices.method_22903();
        matrices.method_46416(0, 1 - size, 0);
        matrices.method_22905(size, size, 1);
        GuiUtilsKt.renderSprite(matrices, picture);
        matrices.method_22909();
    }

    @Inject(method = DRAW, at = @At("RETURN"))
    private static void end(CallbackInfo info) { MenuDraw.end(); }
}