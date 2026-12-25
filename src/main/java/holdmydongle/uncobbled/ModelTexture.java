package holdmydongle.uncobbled;

import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import generations.gg.generations.core.generationscore.common.client.render.rarecandy.ITextureWithResourceLocation;
import net.minecraft.class_1011;
import net.minecraft.class_1044;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3300;
import org.lwjgl.opengl.GL13C;
import org.lwjgl.opengl.GL30C;

/** A texture whose picture was already unpacked in the background, so only the copy to the graphics card is left. */
public final class ModelTexture extends class_1044 implements ITextureWithResourceLocation, Holders.TextureBytes {
    private static int next;

    private final int width, height;
    /** The original file. Kept for model textures because the matched colours are painted from it. */
    private final byte[] file;
    private final boolean smooth;
    private class_1011 image;
    private class_2960 location;

    ModelTexture(class_1011 image, byte[] file, boolean smooth) {
        this.image = image;
        this.file = file;
        this.smooth = smooth;
        width = image.method_4307();
        height = image.method_4323();
    }

    /** Must run on the drawing thread. */
    ModelTexture upload(String folder) {
        location = class_2960.method_60655("uncobbled", folder + "/" + next++);
        class_310.method_1551().method_1531().method_4616(location, this);
        return this;
    }

    @Override public void method_4625(class_3300 resources) throws java.io.IOException {
        class_1011 pixels = image != null ? image : file != null ? class_1011.method_4309(new java.io.ByteArrayInputStream(file)) : null;
        image = null;
        if (pixels == null) return;
        TextureUtil.prepareImage(method_4624(), smooth ? 3 : 0, width, height);
        pixels.method_22619(0, 0, 0, 0, 0, width, height, smooth, smooth, smooth, true);
        if (!smooth) return;
        method_23207();
        GL30C.glGenerateMipmap(GL30C.GL_TEXTURE_2D);
        GL30C.glTexParameteri(GL30C.GL_TEXTURE_2D, GL30C.GL_TEXTURE_MIN_FILTER, GL30C.GL_LINEAR_MIPMAP_LINEAR);
        GL30C.glTexParameteri(GL30C.GL_TEXTURE_2D, GL30C.GL_TEXTURE_MAG_FILTER, GL30C.GL_LINEAR);
    }

    /** Pictures choose their own filter. Drawing layers would otherwise switch it back to blocky. */
    @Override public void method_4527(boolean blur, boolean mipmap) { if (!smooth) super.method_4527(blur, mipmap); }

    void discard() {
        if (image != null) image.close();
        image = null;
    }

    @Override public byte[] uncobbled$bytes() { return file; }
    @Override public class_2960 getLocation() { return location; }
    @Override public void setLocation(class_2960 value) { location = value; }
    @Override public int width() { return width; }
    @Override public int height() { return height; }
    @Override public void close() { discard(); }
    @Override public void bind(int slot) {
        RenderSystem.activeTexture(GL13C.GL_TEXTURE0 + slot);
        RenderSystem.bindTexture(method_4624());
    }
}
