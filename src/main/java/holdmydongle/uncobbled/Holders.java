package holdmydongle.uncobbled;

public final class Holders {
    private Holders() {}
    public interface Blended {
        PoseBlender uncobbled$blender();
        /** @return true the first time it is called for a given entity draw, so extra texture layers do not redraw the model */
        boolean uncobbled$claim(int draw);
    }
    public interface CpuMesh { MeshData uncobbled$mesh(); }
    public interface TextureBytes { byte[] uncobbled$bytes(); }
}
