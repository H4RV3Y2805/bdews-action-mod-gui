package bdewsactionmodgui;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * This mod's own settings file (mods/bdews-action-mod-gui/settings.properties):
 * the last action ID typed and the chosen target, so they are still there next login.
 */
public final class GuiSettings {

    private static final Logger logger = Logger.getLogger("ActionGui");
    private static final Path FILE = Paths.get("mods", "bdews-action-mod-gui", "settings.properties");

    /** Text of the action ID box. */
    public String actionId = "";
    /** Target for a bare ID, one of ActionModBridge.TARGETS. */
    public String target = ActionModBridge.DEFAULT_TARGET;

    /** Reads the file if there is one; missing or bad entries keep their defaults. */
    public void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            actionId = p.getProperty("actionId", actionId);
            String t = p.getProperty("target", target);
            if (Arrays.asList(ActionModBridge.TARGETS).contains(t)) target = t;
        } catch (IOException e) {
            logger.log(Level.WARNING, "Could not read " + FILE, e);
        }
    }

    /** Writes all values to the file, creating the folder if needed. Errors are only logged. */
    public void save() {
        Properties p = new Properties();
        p.setProperty("actionId", actionId);
        p.setProperty("target", target);
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "bdew's Action Mod GUI settings");
            }
        } catch (IOException e) {
            logger.log(Level.WARNING, "Could not write " + FILE, e);
        }
    }
}
