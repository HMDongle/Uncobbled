package holdmydongle.uncobbled.mixin;

import holdmydongle.uncobbled.Holders;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "generations.gg.generations.core.generationscore.common.client.GenerationsTextureLoader$SimpleTextureIndependentData", remap = false)
abstract class TextureDataMixin implements Holders.TextureBytes {
    @Shadow @Final private byte[] texture;

    @Override public byte[] uncobbled$bytes() { return texture; }
}
