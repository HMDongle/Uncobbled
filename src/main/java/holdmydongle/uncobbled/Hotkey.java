package holdmydongle.uncobbled;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

/** Switches between the new models and Cobblemon's own. The key can be changed in the controls menu. */
public final class Hotkey {
    private Hotkey() {}

    static void register() {
        var key = KeyBindingHelper.registerKeyBinding(new class_304("key.uncobbled.models", GLFW.GLFW_KEY_F10, "key.categories.uncobbled"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> { while (key.method_1436()) toggle(client); });
    }

    public static void toggle(class_310 client) {
        var settings = Settings.get();
        settings.newModels = !settings.newModels;
        settings.save();
        Exalted.forget();
        if (client.field_1724 != null) client.field_1724.method_7353(class_2561.method_43471(settings.newModels ? "uncobbled.models.new" : "uncobbled.models.default"), true);
    }
}