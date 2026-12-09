package bdewsactionmodgui;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Talks to bdew's Action mod without modifying it.
 *
 * The Action mod keeps its state in public static members of its main class:
 * the {@code showActionNums} flag (what "act_show on/off" sets) and
 * {@code handleInput(String, String[])}, the handler behind its console commands.
 * We find that class by name and use only those two public members.
 */
public final class ActionModBridge {

    private static final Logger logger = Logger.getLogger("ActionGui");
    /** Main class of the Action mod. */
    private static final String ACTION_CLASS = "net.bdew.wurm.action.ActionMod";

    /**
     * Targets offered in the window. "hover" only makes sense from a key bind ("actgui run"),
     * since clicking Run puts the mouse over our window. The Action mod accepts more
     * (tile_n, @tb1, ...) if typed after the ID.
     */
    public static final String[] TARGETS = {"selected", "tile", "tool", "body", "area", "hover"};
    public static final String DEFAULT_TARGET = "selected";

    private Field showField;
    private Method handleInputMethod;
    /** Set after one failed lookup so we don't search (and log) again every tick. */
    private boolean lookupFailed;

    /**
     * Locates the Action mod. Safe to call repeatedly: the result is cached, and a failed
     * lookup is not retried.
     */
    public boolean isAvailable() {
        if (handleInputMethod != null) return true;
        if (lookupFailed) return false;
        try {
            Class<?> cls = findClass();
            if (cls != null) {
                Field f = cls.getField("showActionNums");
                Method m = cls.getMethod("handleInput", String.class, String[].class);
                if (Modifier.isStatic(f.getModifiers()) && Modifier.isStatic(m.getModifiers())) {
                    showField = f;
                    handleInputMethod = m;
                    logger.info("Found Action mod");
                    return true;
                }
            }
            logger.warning("Action mod not found - is it installed and enabled?");
        } catch (Throwable t) {
            logger.log(Level.WARNING, "Could not connect to the Action mod", t);
        }
        lookupFailed = true;
        return false;
    }

    /** Tries the class loaders the Action mod could have been loaded by. */
    private static Class<?> findClass() {
        List<ClassLoader> loaders = new ArrayList<>();
        loaders.add(ActionModBridge.class.getClassLoader());
        loaders.add(Thread.currentThread().getContextClassLoader());
        // The Action mod patches PlayerAction to reference its class, so the game's loader sees it.
        loaders.add(com.wurmonline.shared.constants.PlayerAction.class.getClassLoader());
        for (ClassLoader loader : loaders) {
            if (loader == null) continue;
            try {
                return Class.forName(ACTION_CLASS, true, loader);
            } catch (ClassNotFoundException ignored) {
                // try the next one
            }
        }
        return null;
    }

    /** True if menu actions currently show their ID numbers. */
    public boolean isShowingIds() {
        try {
            return isAvailable() && showField.getBoolean(null);
        } catch (IllegalAccessException e) {
            return false;
        }
    }

    /** Turns the ID numbers in menus on or off (the same flag "act_show on/off" sets). */
    public void setShowingIds(boolean show) {
        if (!isAvailable()) return;
        try {
            showField.setBoolean(null, show);
        } catch (Throwable t) {
            logger.log(Level.WARNING, "Could not change the Action mod's show-IDs setting", t);
        }
    }

    /**
     * Runs an action exactly as the console command "act &lt;command&gt;" would.
     *
     * @param command what follows "act", e.g. "144 tile" or "144 tile|145 tile"
     * @return null on success, otherwise an error message for the window
     */
    public String runAct(String command) {
        if (!isAvailable()) return "Action mod not found";
        String full = "act " + command;
        try {
            handleInputMethod.invoke(null, "act", full.split(" "));
            return null;
        } catch (Throwable t) {
            logger.log(Level.WARNING, "Action mod failed to run: " + full, t);
            return "Action failed (see log)";
        }
    }
}
