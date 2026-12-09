# bdew's Action Mod GUI

A small in-game window for **[bdew's Action mod](https://github.com/bdew-wurm/action)** for Wurm Unlimited.
Turn the action ID numbers in menus on or off with a click, set up a queue of actions by ID, and
run one of them or the whole queue with a button or a key, without typing `act_show` / `act`
console commands.

![The Action IDs window in game](docs/screenshot.png)

> This is an unofficial add-on. It is not made by or affiliated with bdew. It needs bdew's
> Action mod installed and does not change that mod in any way.

## Features

- **Show action IDs: On / Off**. The same as `act_show on` / `act_show off`: menu entries get
  their ID number added, e.g. `Dig (144)`.
- **One row per action you can queue.** The window works out your queue size the same way the
  game does, from Mind Logic: 3 actions to start with, one more for every 10 Mind Logic above 20
  (up to 11 at 100). New rows appear by themselves as the skill goes up.
- **Each row: ID box + target + Run**. Type an action ID, pick what it acts on, then click the
  row's **Run** or press Enter. The same as `act <id> <target>`.
- **Run all** sends every row that has an ID as one queue, the same as
  `act 145 selected|145 selected|156 selected`. Empty rows are skipped.
  - Targets in the dropdown: `selected` (what's in the select bar), `tile` (the tile you're on),
    `tool` (your active tool), `body`, `area` (the 3x3 tiles around you), `hover` (whatever the
    mouse is over: for use with a key bind, see below).
  - You can also type a target after the ID, which overrides the dropdown, e.g. `144 tile_n`,
    `144 @tb3`. A row can also hold several actions joined with `|`, e.g. `144 tile|145`.
    See the [Action mod's README](https://github.com/bdew-wurm/action) for every target.
- Every row's ID and target are remembered between logins.
- **Put the buttons on keys**: the console commands `run1`, `run2`, ... and `runall` do the same
  as clicking those buttons.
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

### Running actions with a key

Each button has a console command, so you can bind keys to them in the console:

| Command | Same as |
|---|---|
| `run1` ... `run11` | that row's **Run** button |
| `runall` | **Run all** |

For example:

```
bind F6 "run1"
bind Numpad5 "runall"
```

The keys work even when the window is closed. Change the IDs in the window and the same keys run
the new actions, with no need to rebind. With the `hover` target, an action goes to whatever your
mouse is over in the world. A row that isn't shown (because your queue is shorter) can't be run.

(To bind one fixed action instead, you can bind the Action mod's own command directly, e.g.
`bind F7 "act 144 tile|145 tile"`.)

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
