package bdewsactionmodgui;

import com.wurmonline.client.renderer.gui.ActionGuiWindow;
import com.wurmonline.client.renderer.gui.HeadsUpDisplay;
import org.gotti.wurmunlimited.modloader.classhooks.HookManager;
import org.gotti.wurmunlimited.modloader.interfaces.Initable;
import org.gotti.wurmunlimited.modloader.interfaces.WurmClientMod;
import org.gotti.wurmunlimited.modsupport.console.ConsoleListener;
import org.gotti.wurmunlimited.modsupport.console.ModConsole;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Client mod entry point: adds a small window for bdew's Action mod.
 *
 * Open it from the main menu ("Action IDs") or with the console command "actgui".
 *
 * Start-up order: {@link #init()} hooks the end of HeadsUpDisplay.init(int, int); once the
 * HUD exists, {@link #onHudReady} loads our saved settings, builds the window and adds it
 * to the HUD.
 */
public class ActionGuiMod implements WurmClientMod, Initable, ConsoleListener {

    private static final Logger logger = Logger.getLogger("ActionGui");
    /** Console command that opens/closes the window. */
    private static final String COMMAND = "actgui";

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

    /** Console hook: handles "actgui" and leaves every other command to the game/other mods. */
    @Override
    public boolean handleInput(String input, Boolean silent) {
        if (input == null || !COMMAND.equals(input.trim())) return false;
        if (window != null) {
            window.toggle();
        } else {
            System.out.println("[ActionGui] Window not ready yet - log in first.");
        }
        return true;
    }
}
