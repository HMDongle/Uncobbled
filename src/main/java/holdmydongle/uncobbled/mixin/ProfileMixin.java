package holdmydongle.uncobbled.mixin;

import com.cobblemon.mod.common.client.gui.PokemonGuiUtilsKt;
import com.cobblemon.mod.common.client.gui.ProfileTransformType;
import com.cobblemon.mod.common.client.render.models.blockbench.PosableState;
import com.cobblemon.mod.common.entity.PoseType;
import holdmydongle.uncobbled.MenuDraw;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** PC, party, summary and Pokedex pictures. The old picture filled x -1 to 1 and y 0 to 2. */
@Mixin(value = PokemonGuiUtilsKt.class, remap = false)
abstract class ProfileMixin {
    private static final String DRAW = "drawProfilePokemon(Lnet/minecraft/class_2960;Lnet/minecraft/class_4587;Lorg/joml/Quaternionf;Lcom/cobblemon/mod/common/entity/PoseType;Lcom/cobblemon/mod/common/client/render/models/blockbench/PosableState;FFLcom/cobblemon/mod/common/client/gui/ProfileTransformType;ZZFFFFFFI)V";

    @Inject(method = DRAW, at = @At(value = "INVOKE", target = "Lcom/cobblemon/mod/common/client/render/models/blockbench/repository/VaryingModelRepository;getSprite(Lnet/minecraft/class_2960;Lcom/cobblemon/mod/common/client/render/models/blockbench/PosableState;Lcom/cobblemon/mod/common/client/render/SpriteType;)Lnet/minecraft/class_2960;"))
    private static void begin(class_2960 species, class_4587 matrices, Quaternionf rotation, PoseType pose, PosableState state, float ticks, float scale, ProfileTransformType type,
                              boolean a, boolean b, float c, float d, float e, float f, float g, float h, int light, CallbackInfo info) {
        MenuDraw.begin(matrices.method_23760().method_23761(), 0, 1, .95f, null);
    }

    @Inject(method = DRAW, at = @At("RETURN"))
    private static void end(CallbackInfo info) { MenuDraw.end(); }
}