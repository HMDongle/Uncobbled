package holdmydongle.uncobbled.mixin;

import holdmydongle.uncobbled.Holders;
import holdmydongle.uncobbled.MeshData;
import gg.generations.rarecandy.renderer.loading.Attribute;
import gg.generations.rarecandy.renderer.model.GLModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;
import java.util.List;

@Mixin(value = GLModel.class, remap = false)
abstract class GLModelMixin implements Holders.CpuMesh {
    @Unique private MeshData uncobbled$mesh;

    /** The buffers are freed once they reach the graphics card, so copy them here. */
    @Inject(method = "<init>", at = @At("RETURN"))
    private void keepMesh(ByteBuffer vertices, ByteBuffer indices, List<Runnable> calls, int count, int type, List<Attribute> layout, CallbackInfo info) {
        uncobbled$mesh = new MeshData(vertices, indices, count, type, layout);
    }

    @Override public MeshData uncobbled$mesh() { return uncobbled$mesh; }
}
