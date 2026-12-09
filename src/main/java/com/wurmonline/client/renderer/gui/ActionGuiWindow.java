package com.wurmonline.client.renderer.gui;

import bdewsactionmodgui.ActionModBridge;
import bdewsactionmodgui.GuiSettings;
import com.wurmonline.client.settings.SavePosManager;
import org.gotti.wurmunlimited.modloader.ReflectionUtil;

import java.util.Arrays;
import java.util.List;

/**
 * Small window for bdew's Action mod.
 *
 * This class lives in the client's GUI package (as livemap and skilltrack do) because the
 * client's widget classes are package-private. It is a new class: no game class is changed.
 *
 * Layout:
 *   Show action IDs:  (o) On  ( ) Off
 *   ID [ 144        ] [selected v] [Run]
 *   status line
 */
public class ActionGuiWindow extends WWindow implements ButtonListener {

    /** Name of the entry in the game's main menu. */
    private static final String MENU_NAME = "Action IDs";
    private static final int ID_BOX_WIDTH = 70;      // starting width; the box stretches with the window
    private static final int PAD = 6;                // margin around the content
    private static final int GAP = 4;                // space between rows

    private final ActionModBridge bridge;
    private final GuiSettings settings;

    private final RadioButtonGroup showGroup = new RadioButtonGroup();
    private final WurmRadioButton showOn;
    private final WurmRadioButton showOff;
    private final WurmInputField idBox;
    private final WurmDropDown targetBox;
    private final WButton runButton;
    private final WurmLabel statusLabel;

    /** What the radio buttons last showed, to spot user clicks and outside changes. */
    private boolean shownIds;

    public ActionGuiWindow(ActionModBridge bridge, GuiSettings settings) {
        super("ActionGui", true);
        this.bridge = bridge;
        this.settings = settings;
        setTitle("Action IDs");
        resizable = true;

        // --- Show IDs on/off ---
        showOn = new WurmRadioButton("On  ", showGroup);
        showOff = new WurmRadioButton("Off  ", showGroup);
        showGroup.add(showOn);
        showGroup.add(showOff);
        showOn.setHoverString("Show ID numbers next to menu actions (act_show on)");
        showOff.setHoverString("Hide the ID numbers (act_show off)");

        // --- Run an action ---
        idBox = new WurmInputField("ActionGuiIdBox", new InputFieldListener() {
            @Override
            public void handleInput(String input) {   // Enter pressed
                run();
            }

            @Override
            public void handleInputChanged(WurmInputField field, String input) {
                // Nothing happens until Enter or Run.
            }

            @Override
            public void handleEscape(WurmInputField field) {
                hud.stopTyping();
            }
        });
        idBox.prompt = "";        // no "] " console-style prompt
        idBox.simpleInput = true; // keep the text after Enter
        idBox.setSize(ID_BOX_WIDTH, idBox.height);
        idBox.setText(settings.actionId);

        int targetIndex = Math.max(0, Arrays.asList(ActionModBridge.TARGETS).indexOf(settings.target));
        targetBox = new WurmDropDown("ActionGuiTarget", targetIndex, ActionModBridge.TARGETS);

        runButton = new WButton("Run", this);
        runButton.setHoverString("Run the action, the same as: act <id> <target>");
        statusLabel = new WurmLabel(" ");

        // autoWidth: rows stretch (and shrink) with the window.
        WurmArrayPanel<FlexComponent> main = new WurmArrayPanel<>("ActionGuiMain", WurmArrayPanel.DIR_VERTICAL, true);
        main.addComponent(hbox("ActionGuiShowRow", new WurmLabel("Show action IDs:  "), showOn, showOff));
        main.addComponent(gap(GAP * 2));
        main.addComponent(row("ActionGuiRunRow", new WurmLabel("ID "), idBox, hbox("ActionGuiRunBtns", targetBox, runButton)));
        main.addComponent(gap(GAP));
        main.addComponent(statusLabel);

        // A margin around everything, like the game's own option windows.
        WurmBorderPanel padded = new WurmBorderPanel("ActionGuiPadded");
        padded.setComponent(gap(PAD), WurmBorderPanel.NORTH);
        padded.setComponent(hgap(PAD), WurmBorderPanel.WEST);
        padded.setComponent(hgap(PAD), WurmBorderPanel.EAST);
        padded.setComponent(main, WurmBorderPanel.CENTER);
        setComponent(padded);

        // Room for the content plus margins and the window's side bars, title bar and bottom bar.
        setInitialSize(Math.max(240, main.calcWidth() + 2 * PAD + 10),
                Math.max(100, main.calcHeight() + PAD + 45), false);

        if (!bridge.isAvailable()) {
            showOn.enabled = false;
            showOff.enabled = false;
            idBox.enabled = false;
            runButton.setEnabled(false);
            statusLabel.setLabel("Action mod not found!");
        }
        refreshFromMod();
    }

    // ---------------------------------------------------------------- layout helpers

    /** A row: west stays its natural width, center stretches, east is pinned right. */
    private static WurmBorderPanel row(String name, FlexComponent west, FlexComponent center, FlexComponent east) {
        WurmBorderPanel p = new WurmBorderPanel(name);
        p.setComponent(west, WurmBorderPanel.WEST);
        p.setComponent(center, WurmBorderPanel.CENTER);
        p.setComponent(east, WurmBorderPanel.EAST);
        int h = Math.max(west.height, Math.max(center.height, east.height));
        p.setSize(west.width + center.width + east.width + GAP * 2, h);
        return p;
    }

    private static WurmArrayPanel<FlexComponent> hbox(String name, FlexComponent... parts) {
        WurmArrayPanel<FlexComponent> box = new WurmArrayPanel<>(name, WurmArrayPanel.DIR_HORIZONTAL);
        box.componentWidthOffset = 2;
        box.addComponents(parts);
        return box;
    }

    /** Empty vertical space (an anonymous component that draws nothing). */
    private static FlexComponent gap(int h) {
        return new FlexComponent("ActionGuiGap", 0, 0, 1, h) {
        };
    }

    /** Empty horizontal space. */
    private static FlexComponent hgap(int w) {
        return new FlexComponent("ActionGuiHGap", 0, 0, w, 1) {
        };
    }

    // ---------------------------------------------------------------- HUD wiring

    /** Adds the window to the HUD, the main menu and the window-position manager. */
    public static void install(HeadsUpDisplay hud, ActionGuiWindow window) throws Exception {
        List<WurmComponent> components =
                ReflectionUtil.getPrivateField(hud, ReflectionUtil.getField(hud.getClass(), "components"));
        SavePosManager savePosManager =
                ReflectionUtil.getPrivateField(hud, ReflectionUtil.getField(hud.getClass(), "savePosManager"));
        components.add(window);
        hud.mainMenu.registerComponent(MENU_NAME, window);
        savePosManager.registerAndRefresh(window, "actiongui");
    }

    /** Shows the window if hidden, hides it if shown (the "actgui" command). */
    public void toggle() {
        hud.toggleComponent(this);
    }

    /** The window's X button. */
    @Override
    void closePressed() {
        hud.hideComponent(this);
    }

    // ---------------------------------------------------------------- events

    /** Called every frame by the HUD. */
    @Override
    public void gameTick() {
        super.gameTick();
        if (!bridge.isAvailable()) return;

        // The radio buttons have no listener, so spot user clicks by comparing with what we last showed.
        boolean wanted = showGroup.getCheckedRadioButton() == showOn;
        if (wanted != shownIds) {
            bridge.setShowingIds(wanted);
            statusLabel.setLabel(wanted ? "Action IDs shown in menus" : "Action IDs hidden");
        }
        // The dropdown has no listener either.
        String target = ActionModBridge.TARGETS[targetBox.getValue()];
        if (!target.equals(settings.target)) {
            settings.target = target;
            settings.save();
        }
        // Also picks up "act_show on/off" typed in the console.
        refreshFromMod();
    }

    @Override
    public void buttonPressed(WButton button) {
        // Required by ButtonListener; everything happens on click (release) instead.
    }

    @Override
    public void buttonClicked(WButton button) {
        if (button == runButton) run();
    }

    /**
     * Runs what is in the ID box, adding the chosen target to any bare ID. Used by the Run
     * button, Enter in the ID box, and the "actgui run" command (so it can go on a key).
     */
    public void run() {
        if (!bridge.isAvailable()) return;
        String input = idBox.getText() == null ? "" : idBox.getText().trim();
        if (input.isEmpty()) {
            statusLabel.setLabel("Type an action ID first");
            return;
        }
        String target = ActionModBridge.TARGETS[targetBox.getValue()];

        // Accepts "144", "144 tile", or several joined with | like the act command.
        StringBuilder command = new StringBuilder();
        for (String part : input.split("\\|")) {
            String[] words = part.trim().split("\\s+");
            if (words.length < 1 || words.length > 2 || words[0].isEmpty()) {
                statusLabel.setLabel("Use: id [target], e.g. 144 or 144 tile");
                return;
            }
            try {
                Short.parseShort(words[0]);
            } catch (NumberFormatException e) {
                statusLabel.setLabel("Not an action ID: " + words[0]);
                return;
            }
            if (command.length() > 0) command.append('|');
            command.append(words[0]).append(' ').append(words.length == 2 ? words[1] : target);
        }

        String error = bridge.runAct(command.toString());
        statusLabel.setLabel(error != null ? error : "Ran: act " + command);

        if (!input.equals(settings.actionId)) {
            settings.actionId = input;
            settings.save();
        }
    }

    /** Makes the radio buttons match the Action mod's current setting. */
    private void refreshFromMod() {
        shownIds = bridge.isShowingIds();
        showGroup.click(shownIds ? showOn : showOff);
    }
}
