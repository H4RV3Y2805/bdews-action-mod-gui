# bdew's Action Mod GUI

A small in-game window for **[bdew's Action mod](https://github.com/bdew-wurm/action)** for Wurm Unlimited.
Turn the action ID numbers in menus on or off with a click, and run any action by typing its ID
and pressing **Run**, without typing `act_show` / `act` console commands.

> This is an unofficial add-on. It is not made by or affiliated with bdew. It needs bdew's
> Action mod installed and does not change that mod in any way.

## Features

- **Show action IDs: On / Off**. The same as `act_show on` / `act_show off`: menu entries get
  their ID number added, e.g. `Dig (144)`.
- **ID box + target + Run**. Type an action ID, pick what it acts on, then click **Run** or press
  Enter. The same as `act <id> <target>`.
  - Targets in the dropdown: `selected` (what's in the select bar), `tile` (the tile you're on),
    `tool` (your active tool), `body`, `area` (the 3x3 tiles around you), `hover` (whatever the
    mouse is over: for use with a key bind, see below).
  - You can also type a target after the ID, which overrides the dropdown, e.g. `144 tile_n`,
    `144 @tb3`. Several actions can be joined with `|`, e.g. `144 tile|145`.
    See the [Action mod's README](https://github.com/bdew-wurm/action) for every target.
- The last ID and target are remembered between logins.
- **Put Run on a key**: the console command `actgui run` does the same as clicking Run.
- Changes made with `act_show` in the console show up in the window too.
- The window can be resized and remembers its position, like the game's own windows.

## Requirements

- Wurm Unlimited (client)
- Ago's client modlauncher
- bdew's Action mod: [GitHub](https://github.com/bdew-wurm/action)

## Installation

1. Download the latest `bdews-action-mod-gui-<version>.zip` from the
   [Releases](../../releases) page.
2. Unzip it into your `WurmLauncher` folder, e.g.
   `Steam\steamapps\common\Wurm Unlimited\WurmLauncher`. You should end up with:
   ```
   WurmLauncher/mods/bdews-action-mod-gui.properties
   WurmLauncher/mods/bdews-action-mod-gui/bdews-action-mod-gui.jar
   ```
3. Start the game through the modlauncher.

**Uninstall:** delete those two items.

## Usage

Open the window from the main menu (**Action IDs**) or type `actgui` in the console.

### Running the action with a key

Bind a key to `actgui run` in the console, for example:

```
bind F6 "actgui run"
```

Pressing F6 then runs whatever ID and target are in the window, even when the window is closed.
Change the ID in the window and the same key runs the new action, with no need to rebind. With the
`hover` target, the action goes to whatever your mouse is over in the world.

(To bind one fixed action instead, you can bind the Action mod's own command directly, e.g.
`bind F7 "act 144 tile"`.)

Settings are saved in `WurmLauncher/mods/bdews-action-mod-gui/settings.properties`.

If the window says **"Action mod not found!"**, check that bdew's Action mod is installed and
enabled. A future version of that mod may also have changed in a way this GUI doesn't expect yet.

Errors from the action itself (an unknown target, no tool selected, ...) are printed by the
Action mod to the console.

## Building from source

You need a JDK (8 or newer) and your own Wurm Unlimited install. The game's jars are
proprietary, so the build uses the copies from your game folder.

1. Run the game once with Ago's client modlauncher, which creates `client-patched.jar`.
2. Tell the build where your `WurmLauncher` folder is. Create a file called `local.properties`
   in the project folder:
   ```properties
   wurmDir=C:/Program Files (x86)/Steam/steamapps/common/Wurm Unlimited/WurmLauncher
   ```
   (or pass `-PwurmDir=...`, or set the `WURM_DIR` environment variable).
3. Build:
   ```
   gradlew build        # release zip in build/distributions/
   gradlew installMod   # copy the mod straight into your game's mods folder
   ```
   On macOS/Linux use `./gradlew`.

The project imports directly into IntelliJ IDEA or any other Gradle-aware IDE.

## Credits

- **bdew**: the Action mod this GUI controls ([GitHub](https://github.com/bdew-wurm/action))
- **Ago**: the Wurm Unlimited modlauncher

## License

[MIT](LICENSE)
