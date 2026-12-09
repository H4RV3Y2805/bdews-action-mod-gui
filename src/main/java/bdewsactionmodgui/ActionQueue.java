package bdewsactionmodgui;

import com.wurmonline.client.renderer.gui.HeadsUpDisplay;

/**
 * How many actions the player can queue, worked out the same way the game client does
 * (MindLogicCalculator): max(2, Mind Logic / 10) + 1, so 3 at the start and up to 11
 * at 100 Mind Logic.
 */
public final class ActionQueue {

    public static final int MIN_ROWS = 3;
    public static final int MAX_ROWS = 11;

    private ActionQueue() {
    }

    /** The current queue size; MIN_ROWS until the player's skills have arrived. */
    public static int size(HeadsUpDisplay hud) {
        try {
            float mindLogic = hud.getWorld().getPlayer().getSkillSet().getSkillValue("mind logic");
            int n = (int) (Math.max(2.0f, mindLogic / 10.0f) + 1.0f);
            return Math.max(MIN_ROWS, Math.min(MAX_ROWS, n));
        } catch (RuntimeException e) {
            // World or player not set up yet.
            return MIN_ROWS;
        }
    }
}
