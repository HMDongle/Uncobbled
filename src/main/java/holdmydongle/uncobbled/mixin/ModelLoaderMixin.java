package holdmydongle.uncobbled.mixin;

import gg.generations.rarecandy.renderer.loading.ModelLoader;
import holdmydongle.uncobbled.Models;
import org.lwjgl.assimp.AIFile;
import org.lwjgl.assimp.AIFileIO;
import org.lwjgl.assimp.AIScene;
import org.lwjgl.assimp.Assimp;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.concurrent.ExecutorService;

@Mixin(value = ModelLoader.class, remap = false)
abstract class ModelLoaderMixin {
    /** Loads with low priority so the game itself always goes first. */
    @Redirect(method = "<init>(I)V", at = @At(value = "INVOKE", target = "Ljava/util/concurrent/Executors;newFixedThreadPool(I)Ljava/util/concurrent/ExecutorService;"))
    private ExecutorService quiet(int threads) { return Models.pool(); }

    /** The 3D library keeps using these two after Java has lost sight of them. Cleaned up too early, they crash the whole game. */
    @Redirect(method = "lambda$read$25", at = @At(value = "INVOKE", target = "Lorg/lwjgl/assimp/AIFile;create()Lorg/lwjgl/assimp/AIFile;"))
    private static AIFile keepFile() { return Models.hold(AIFile.create()); }

    @Redirect(method = "read", at = @At(value = "INVOKE", target = "Lorg/lwjgl/assimp/AIFileIO;create()Lorg/lwjgl/assimp/AIFileIO;"))
    private static AIFileIO keepAccess() { return Models.hold(AIFileIO.create()); }

    /** The original never lets go of these, which kept the complete files of every model ever loaded in memory. */
    @Redirect(method = "read", at = @At(value = "INVOKE", target = "Lorg/lwjgl/assimp/Assimp;aiImportFileEx(Ljava/lang/CharSequence;ILorg/lwjgl/assimp/AIFileIO;)Lorg/lwjgl/assimp/AIScene;"))
    private static AIScene readAndRelease(CharSequence file, int flags, AIFileIO access) {
        try {
            return Assimp.aiImportFileEx(file, flags, access);
        } finally {
            access.OpenProc().free();
            access.CloseProc().free();
        }
    }
}
