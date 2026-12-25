package holdmydongle.uncobbled;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** config/uncobbled.json, so players can turn things down. */
public final class Settings {
    /** Changed with the hotkey. Off shows Cobblemon's own models. */
    public boolean newModels = true;
    public boolean exaltedParticles = true;
    public float exaltedAmount = 1;
    /** The glowing red eyes of Alpha Pokemon. */
    public boolean alphaEyes = true;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("uncobbled.json");
    private static final Settings NOW = read();

    public static Settings get() { return NOW; }

    private static Settings read() {
        try {
            if (Files.exists(FILE)) {
                var read = new Gson().fromJson(Files.readString(FILE), Settings.class);
                return read == null ? new Settings() : read;
            }
        } catch (Exception error) {
            Skins.LOG.warn("Could not read {}, using the normal settings", FILE, error);
            return new Settings();
        }
        var fresh = new Settings();
        fresh.save();
        return fresh;
    }

    public void save() {
        try {
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(this));
        } catch (Exception error) {
            Skins.LOG.warn("Could not save {}", FILE, error);
        }
    }
}