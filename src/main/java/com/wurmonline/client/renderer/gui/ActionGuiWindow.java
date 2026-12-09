package com.wurmonline.client.renderer.gui;

import bdewsactionmodgui.ActionModBridge;
import bdewsactionmodgui.ActionQueue;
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
 *   1 [ 144        ] [selected v] [Run]
 *   2 [ 145        ] [selected v] [Run]
 *   ...                                  one row per action you can queue (Mind Logic)
 *   [Run all]
 *   status line
 */
public class ActionGuiWindow extends WWindow implements ButtonListener {

    /** Name of the entry in the game's main menu. */
    private static final String MENU_NAME = "Action IDs";
    private static final int ID_BOX_WIDTH = 70;      // starting width; the boxes stretch with the window
    private static final int PAD = 6;                // margin around the content
    private static final int GAP = 4;                // space between rows
    /** Window frame around the content: title bar, bottom bar and the top margin. */
    private static final int FRAME_H = PAD + 45;

    /** One action: ID box, target dropdown and its own Run button. */
    private final class Row {
        final int index;   // 0-based; row 1 is index 0
        final WurmInputField idBox;
        final WurmDropDown targetBox;
        final WButton runButton;
        final WurmBorderPanel panel;

        Row(int index) {
            this.index = index;
            idBox = new WurmInputField("ActionGuiIdBox" + (index + 1), new InputFieldListener() {
                @Override
                public void handleInput(String input) {   // Enter pressed
                    runRow(Row.this.index);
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
            idBox.setText(settings.actionIds[index]);

            int t = Math.max(0, Arrays.asList(ActionModBridge.TARGETS).indexOf(settings.targets[index]));
            targetBox = new WurmDropDown("ActionGuiTarget" + (index + 1), t, ActionModBridge.TARGETS);

            runButton = new WButton("Run", ActionGuiWindow.this);
            runButton.setHoverString("Run this row. Console/key bind: run" + (index + 1));

            WurmLabel number = new WurmLabel(String.format("%2d ", index + 1));
            panel = row("ActionGuiRow" + (index + 1), number, idBox, hbox("ActionGuiRowBtns" + (index + 1), targetBox, runButton));
            // Rows nested in the vertical panels get stretched several times their height when
            // the layout cascades; pin the height so they stay one line tall.
            panel.sizeFlags |= FIXED_HEIGHT;
        }

        String text() {
            return idBox.getText() == null ? "" : idBox.getText().trim();
        }

        String target() {
            return ActionModBridge.TARGETS[targetBox.getValue()];
        }

        void setEnabled(boolean on) {
            idBox.enabled = on;
            runButton.setEnabled(on);
        }
    }

    private final ActionModBridge bridge;
    private final GuiSettings settings;

    private final RadioButtonGroup showGroup = new RadioButtonGroup();
    private final WurmRadioButton showOn;
    private final WurmRadioButton showOff;
    private final Row[] rows = new Row[ActionQueue.MAX_ROWS];
    private final WurmArrayPanel<FlexComponent> rowsPanel;
    private final WurmArrayPanel<FlexComponent> main;
    private final WButton runAllButton;
    private final WurmLabel statusLabel;

    /** What the radio buttons last showed, to spot user clicks and outside changes. */
    private boolean shownIds;
    /** How many rows are shown: the number of actions the player can queue. */
    private int rowCount;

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

        // --- One row per queued action; only the first rowCount are shown ---
        for (int i = 0; i < rows.length; i++) {
            rows[i] = new Row(i);
        }
        rowsPanel = new WurmArrayPanel<>("ActionGuiRows", WurmArrayPanel.DIR_VERTICAL, true);

        runAllButton = new WButton("Run all", this);
        runAllButton.setHoverString("Run every row as one queue. Console/key bind: runall");
        statusLabel = new WurmLabel(" ");

        // autoWidth: rows stretch (and shrink) with the window.
        main = new WurmArrayPanel<>("ActionGuiMain", WurmArrayPanel.DIR_VERTICAL, true);
        main.addComponent(hbox("ActionGuiShowRow", new WurmLabel("Show action IDs:  "), showOn, showOff));
        main.addComponent(gap(GAP * 2));
        main.addComponent(rowsPanel);
        main.addComponent(gap(GAP));
        main.addComponent(runAllButton);
        main.addComponent(gap(GAP));
        main.addComponent(statusLabel);
        showRows(ActionQueue.MIN_ROWS);

        // A margin around everything, like the game's own option windows.
        WurmBorderPanel padded = new WurmBorderPanel("ActionGuiPadded");
        padded.setComponent(gap(PAD), WurmBorderPanel.NORTH);
        padded.setComponent(hgap(PAD), WurmBorderPanel.WEST);
        padded.setComponent(hgap(PAD), WurmBorderPanel.EAST);
        padded.setComponent(main, WurmBorderPanel.CENTER);
        setComponent(padded);

        // Room for the content plus margins and the window's side bars, title bar and bottom bar.
        setInitialSize(Math.max(260, main.calcWidth() + 2 * PAD + 10), main.calcHeight() + FRAME_H, false);

        if (!bridge.isAvailable()) {
            showOn.enabled = false;
            showOff.enabled = false;
            for (Row r : rows) r.setEnabled(false);
            runAllButton.setEnabled(false);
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

    /** Shows the first n rows (with a small gap between them) and hides the rest. */
    private void showRows(int n) {
        rowCount = n;
        rowsPanel.removeAllComponents();
        for (int i = 0; i < n; i++) {
            if (i > 0) rowsPanel.addComponent(gap(2));
            rowsPanel.addComponent(rows[i].panel);
        }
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

        // One row per action the player can queue; this grows as Mind Logic does
        // (and only becomes right once the server has sent the player's skills).
        int wanted = ActionQueue.size(hud);
        if (wanted != rowCount) {
            showRows(wanted);
        }
        // The panels don't grow or shrink the window themselves, so keep its height fitted to
        // the content (rows come and go, and a saved size may be too tall). Width stays free.
        int fitHeight = main.calcHeight() + FRAME_H;
        if (!minimized && height != fitHeight) {
            setLocation(x, y, width, fitHeight);
        }

        if (!bridge.isAvailable()) return;

        // The radio buttons have no listener, so spot user clicks by comparing with what we last showed.
        boolean showIds = showGroup.getCheckedRadioButton() == showOn;
        if (showIds != shownIds) {
            bridge.setShowingIds(showIds);
            statusLabel.setLabel(showIds ? "Action IDs shown in menus" : "Action IDs hidden");
        }
        // The dropdowns have no listener either.
        boolean changed = false;
        for (Row r : rows) {
            if (!r.target().equals(settings.targets[r.index])) {
                settings.targets[r.index] = r.target();
                changed = true;
            }
        }
        if (changed) settings.save();
        // Also picks up "act_show on/off" typed in the console.
        refreshFromMod();
    }

    @Override
    public void buttonPressed(WButton button) {
        // Required by ButtonListener; everything happens on click (release) instead.
    }

    @Override
    public void buttonClicked(WButton button) {
        if (button == runAllButton) {
            runAll();
            return;
        }
        for (int i = 0; i < rowCount; i++) {
            if (button == rows[i].runButton) {
                runRow(i);
                return;
            }
        }
    }

    // ---------------------------------------------------------------- running actions

    /**
     * Runs one row (0-based). Used by its Run button, Enter in its ID box, and the
     * "run1".."run11" console commands, so it can go on a key.
     */
    public void runRow(int index) {
        if (!bridge.isAvailable()) return;
        if (index < 0 || index >= rowCount) {
            statusLabel.setLabel("No row " + (index + 1) + ": you can queue " + rowCount + " actions");
            return;
        }
        Row r = rows[index];
        if (r.text().isEmpty()) {
            statusLabel.setLabel("Row " + (index + 1) + " has no action ID");
            return;
        }
        String command = buildCommand(r);
        if (command != null) send(command);
    }

    /**
     * Runs every shown row that has an ID, as one "act a|b|c" command so they queue up.
     * Used by the Run all button and the "runall" console command.
     */
    public void runAll() {
        if (!bridge.isAvailable()) return;
        StringBuilder all = new StringBuilder();
        for (int i = 0; i < rowCount; i++) {
            if (rows[i].text().isEmpty()) continue;
            String command = buildCommand(rows[i]);
            if (command == null) return;   // the error is already on the status line
            if (all.length() > 0) all.append('|');
            all.append(command);
        }
        if (all.length() == 0) {
            statusLabel.setLabel("Type an action ID in a row first");
            return;
        }
        send(all.toString());
    }

    /**
     * Turns a row into what follows "act", adding the row's target to any bare ID.
     * A row accepts "144", "144 tile", or several joined with | like the act command.
     * Returns null (and says why on the status line) if the row can't be read.
     */
    private String buildCommand(Row r) {
        StringBuilder command = new StringBuilder();
        for (String part : r.text().split("\\|")) {
            String[] words = part.trim().split("\\s+");
            String rowName = "Row " + (r.index + 1) + ": ";
            if (words.length > 2 || words[0].isEmpty()) {
                statusLabel.setLabel(rowName + "use id [target], e.g. 144 or 144 tile");
                return null;
            }
            try {
                Short.parseShort(words[0]);
            } catch (NumberFormatException e) {
                statusLabel.setLabel(rowName + "not an action ID: " + words[0]);
                return null;
            }
            if (command.length() > 0) command.append('|');
            command.append(words[0]).append(' ').append(words.length == 2 ? words[1] : r.target());
        }
        // Remember what was run.
        if (!r.text().equals(settings.actionIds[r.index])) {
            settings.actionIds[r.index] = r.text();
            settings.save();
        }
        return command.toString();
    }

    private void send(String command) {
        String error = bridge.runAct(command);
        statusLabel.setLabel(error != null ? error : "Ran: act " + command);
    }

    /** Makes the radio buttons match the Action mod's current setting. */
    private void refreshFromMod() {
        shownIds = bridge.isShowingIds();
        showGroup.click(shownIds ? showOn : showOff);
    }
}
