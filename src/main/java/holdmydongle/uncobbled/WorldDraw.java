package holdmydongle.uncobbled;

import net.minecraft.class_4597;

import java.util.ArrayDeque;

/** Remembers which buffers the entity being drawn should use. Iris supplies its own for the shadow pass. */
public final class WorldDraw {
    private static final ArrayDeque<class_4597> SOURCES = new ArrayDeque<>();
    private static int draw;
    private static boolean world;

    private WorldDraw() {}

    public static void begin(class_4597 source) { SOURCES.push(source); draw++; }
    public static void end() { SOURCES.poll(); }
    public static class_4597 source() { return SOURCES.peek(); }
    /** Between these two calls the smooth pack's own drawing step still follows. Anywhere else its drawings are lost. */
    public static void world(boolean value) { world = value; }
    public static boolean world() { return world; }
    public static int id() { return draw; }
}
