package holdmydongle.uncobbled.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import holdmydongle.uncobbled.Exalted;
import holdmydongle.uncobbled.Shaders;
import holdmydongle.uncobbled.WorldDraw;
import net.minecraft.class_1297;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = class_898.class, remap = false)
abstract class EntityDispatcherMixin {
    @Inject(method = "method_3954", at = @At("HEAD"))
    private void begin(class_1297 entity, double x, double y, double z, float yaw, float delta, class_4587 matrices, class_4597 source, int light, CallbackInfo info) {
        WorldDraw.begin(source);
        Exalted.drawing(entity instanceof PokemonEntity seen ? seen : null);
        if (entity instanceof PokemonEntity pokemon && WorldDraw.world() && !Shaders.shadows()) Exalted.circle(pokemon, x, y, z, delta, matrices, source);
    }

    @Inject(method = "method_3954", at = @At("RETURN"))
    private void end(class_1297 entity, double x, double y, double z, float yaw, float delta, class_4587 matrices, class_4597 source, int light, CallbackInfo info) {
        WorldDraw.end();
        Exalted.drawing(null);
    }
}
