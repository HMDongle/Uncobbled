package holdmydongle.uncobbled;

import net.fabricmc.loader.api.FabricLoader;

/** Iris is optional, so its API is only touched from the nested class. */
public final class Shaders {
    private static final boolean IRIS = FabricLoader.getInstance().isModLoaded("iris");

    private Shaders() {}

    public static boolean active() { return IRIS && Api.active(); }

    /** True while the shader pack draws its shadow map. */
    public static boolean shadows() { return IRIS && Api.shadows(); }

    private static final class Api {
        static boolean shadows() { return net.irisshaders.iris.api.v0.IrisApi.getInstance().isRenderingShadowPass(); }
        static boolean active() { return net.irisshaders.iris.api.v0.IrisApi.getInstance().isShaderPackInUse(); }
    }
}
