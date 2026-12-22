![ClickGUI](clickgui.jpg)

# Ruhama

A client-side mod for Minecraft **1.12.2**, Forge **14.23.5.2864**, and **Java 8**. Put `ruhama-0.7-reconstruction.jar` in your Forge instance's `mods` folder. Press **Right Shift** to open the module menu (`ClickGui`) by default.

## Modules

This build registers 28 modules. The descriptions below are based on the source code; in-game behavior and appearance have not been tested.

| Module | What it does |
|---|---|
| `Aura` | Automatically attacks players within range. |
| `AutoLog` | Disconnects the client when configured conditions are met, such as low health. |
| `AutoTotem` | Moves a totem to the hotbar and optionally to the off hand. |
| `AutoWither` | Places soul sand and skulls to build a Wither. |
| `ClickGui` | Opens the menu for toggling modules, changing settings, and assigning keybinds. |
| `CrystalAura` | Automatically places and breaks end crystals based on estimated damage. |
| `CrystalAura2` | An alternative end crystal combat module with its own settings. |
| `DispenserAura` | Blocks a dispenser's output or mines the dispenser. |
| `ElytraFly` | Changes elytra flight controls. `Flat` mode requires a local world or flight permission granted by the server. |
| `ElytraReplace` | Swaps a worn elytra for a spare from the inventory. |
| `Gui` | Shows active modules on the HUD. |
| `HoleFiller` | Fills selected holes near other players with obsidian. |
| `HoleFinderESP` | Highlights holes surrounded by obsidian or bedrock. |
| `HopperNuker` | Mines visible hoppers with a shulker box above them. |
| `HopperRadius` | Draws circles around loaded hoppers. |
| `InvSorter` | Restores a saved hotbar layout. |
| `NBTViewer` | Displays NBT data for the entity under the crosshair. |
| `ObsidianTrap` | Places obsidian around a selected nearby player. |
| `PearlViewer` | Draws ender pearl trails and can report the likely thrower. |
| `Peek` | Previews locally available maps, the first page of a book, or the contents of a shulker box. |
| `PlayerRadar` | Displays nearby players, their distance, and their health. |
| `RuhamaOntop` | Adds its name to the active module list. |
| `ShulkerAura` | Automatically opens visible shulker boxes within range. |
| `StashFinder` | Steers elytra flight while scanning loaded terrain and logs the locations of chests, shulker boxes, and signs it finds. |
| `StrengthESP` | Marks players based on the color of nearby Strength effect particles. |
| `Surround` | Places obsidian around the player in `1x1`, `2x2`, or `Smart` mode. |
| `TreeAura` | Automatically plants and fertilizes trees. |
| `Welcomer` | Displays a greeting on the HUD. |

`AntiChunkBan`, `Auto32k`, `Crasher`, `NewAuto32k`, and `ThunderHack` are unavailable in this build. Some included modules have simplified behavior compared with the original.

## Commands

Enter these client-side commands in the in-game chat. Neither requires operator permissions.

- `/invsorter` saves the current hotbar layout. Enable `InvSorter` to restore it.
- `/stashfinder <x> <z>` sets the reference coordinates (for example, `/stashfinder 1000 -500`). Enable `StashFinder` to start scanning.

## Building

Set `JAVA_HOME` to a JDK 8 installation and run `.\gradlew.bat build` from the project directory. The output is `build/libs/ruhama-0.7-reconstruction.jar`.
