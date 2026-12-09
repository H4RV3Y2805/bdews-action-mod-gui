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
 * each row's action ID text and target, so they are still there next login.
 * Every row is kept, even ones hidden because the action queue is currently shorter.
 */
public final class GuiSettings {

    private static final Logger logger = Logger.getLogger("ActionGui");
    private static final Path FILE = Paths.get("mods", "bdews-action-mod-gui", "settings.properties");

    /** Text of each row's ID box (index 0 = row 1). */
    public final String[] actionIds = new String[ActionQueue.MAX_ROWS];
    /** Each row's target for a bare ID, one of ActionModBridge.TARGETS. */
    public final String[] targets = new String[ActionQueue.MAX_ROWS];

    public GuiSettings() {
        Arrays.fill(actionIds, "");
        Arrays.fill(targets, ActionModBridge.DEFAULT_TARGET);
    }

    /** Reads the file if there is one; missing or bad entries keep their defaults. */
    public void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            // 1.0.0 had a single row saved as actionId/target.
            actionIds[0] = p.getProperty("actionId", actionIds[0]);
            targets[0] = validTarget(p.getProperty("target"), targets[0]);
            for (int i = 0; i < ActionQueue.MAX_ROWS; i++) {
                actionIds[i] = p.getProperty("actionId." + (i + 1), actionIds[i]);
                targets[i] = validTarget(p.getProperty("target." + (i + 1)), targets[i]);
            }
        } catch (IOException e) {
            logger.log(Level.WARNING, "Could not read " + FILE, e);
        }
    }

    /** Writes all values to the file, creating the folder if needed. Errors are only logged. */
    public void save() {
        Properties p = new Properties();
        for (int i = 0; i < ActionQueue.MAX_ROWS; i++) {
            p.setProperty("actionId." + (i + 1), actionIds[i]);
            p.setProperty("target." + (i + 1), targets[i]);
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "bdew's Action Mod GUI settings");
            }
        } catch (IOException e) {
            logger.log(Level.WARNING, "Could not write " + FILE, e);
        }
    }

    private static String validTarget(String t, String fallback) {
        return t != null && Arrays.asList(ActionModBridge.TARGETS).contains(t) ? t : fallback;
    }
}
