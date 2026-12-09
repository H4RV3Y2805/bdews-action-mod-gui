package bdewsactionmodgui;

import com.wurmonline.client.renderer.gui.ActionGuiWindow;
import com.wurmonline.client.renderer.gui.HeadsUpDisplay;
import org.gotti.wurmunlimited.modloader.classhooks.HookManager;
import org.gotti.wurmunlimited.modloader.interfaces.Initable;
import org.gotti.wurmunlimited.modloader.interfaces.WurmClientMod;
import org.gotti.wurmunlimited.modsupport.console.ConsoleListener;
import org.gotti.wurmunlimited.modsupport.console.ModConsole;

import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Client mod entry point: adds a small window for bdew's Action mod.
 *
 * Open it from the main menu ("Action IDs") or with the console command "actgui".
 * "run1".."run11" and "runall" press its Run buttons, so they can be bound to keys.
 *
 * Start-up order: {@link #init()} hooks the end of HeadsUpDisplay.init(int, int); once the
 * HUD exists, {@link #onHudReady} loads our saved settings, builds the window and adds it
 * to the HUD.
 */
public class ActionGuiMod implements WurmClientMod, Initable, ConsoleListener {

    private static final Logger logger = Logger.getLogger("ActionGui");
    /** Console command that opens/closes the window. */
    private static final String COMMAND = "actgui";
    /** Console command for the Run all button; run1..run11 are the rows' Run buttons. */
    private static final String RUN_ALL = "runall";

    private final ActionModBridge bridge = new ActionModBridge();
    private final GuiSettings settings = new GuiSettings();
    /** Null until the HUD has been created (i.e. until the player is logging in). */
    private ActionGuiWindow window;

    /** Called once by Ago's modloader when the client starts. */
    @Override
    public void init() {
        // Run our setup straight after the game's own HUD initialisation.
        // The game method itself is left as it is; we only add a call after it.
        HookManager.getInstance().registerHook(
                "com.wurmonline.client.renderer.gui.HeadsUpDisplay", "init", "(II)V",
                () -> (proxy, method, args) -> {
                    Object result = method.invoke(proxy, args);
                    onHudReady((HeadsUpDisplay) proxy);
                    return result;
                });
        ModConsole.addConsoleListener(this);
        logger.info("Action GUI loaded");
    }

    /** Builds and installs the window. Any failure is logged so it can never break the HUD. */
    private void onHudReady(HeadsUpDisplay hud) {
        try {
            settings.load();
            window = new ActionGuiWindow(bridge, settings);
            ActionGuiWindow.install(hud, window);
        } catch (Throwable t) {
            logger.log(Level.WARNING, "Failed to set up the Action GUI window", t);
        }
    }

    /**
     * Console hook:
     *   actgui           opens/closes the window
     *   run1 .. run11    the Run button of that row
     *   runall           the Run all button
     * Key binds run console commands too, so {@code bind F6 "run1"} puts a row on a key.
     * Every other command is left to the game/other mods.
     */
    @Override
    public boolean handleInput(String input, Boolean silent) {
        if (input == null) return false;
        String cmd = input.trim().toLowerCase(Locale.ROOT);
        int row = 0;
        if (cmd.matches("run\\d{1,2}")) {
            row = Integer.parseInt(cmd.substring(3));
            if (row < 1 || row > ActionQueue.MAX_ROWS) return false;
        } else if (!cmd.equals(COMMAND) && !cmd.equals(RUN_ALL)) {
            return false;
        }
        if (window == null) {
            System.out.println("[ActionGui] Window not ready yet - log in first.");
        } else if (row > 0) {
            window.runRow(row - 1);
        } else if (cmd.equals(RUN_ALL)) {
            window.runAll();
        } else {
            window.toggle();
        }
        return true;
    }
}
