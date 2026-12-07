# The Hunt: Lost Tomb of Cleopatra

A Java desktop action RPG built with Swing. Explore connected desert and pyramid
areas, fight monsters, complete NPC quests, collect keys and equipment, and
challenge the ancient guardian.

## Requirements

- A JDK with `javac` and `java` available on `PATH`.
- Visual Studio Code with the Extension Pack for Java, or Eclipse IDE for Java.

The project currently uses the standard Java runtime and Swing; it has no
Maven or Gradle build file. Eclipse project settings are provided in `.project`
and `.classpath`.

## Run the game

### Visual Studio Code

1. In VS Code, use **File > Open Workspace from File...** and open
   `TheHunt.code-workspace`. It includes only this game project, avoiding
   ambiguity with other `main.Main` classes elsewhere on the Desktop.
2. Open **Run and Debug** and select **Launch The Hunt**.
3. Press `F5` to start the game with the `main.Main` class from the `proj`
   project.

The launch profile in `.vscode/launch.json` explicitly selects the project.
Keep the project root as the working directory so the game can read
`config.txt` and its save files.

### Command line (Windows PowerShell)

Run these commands from the project root:

```powershell
New-Item -ItemType Directory -Force bin | Out-Null
javac -encoding UTF-8 -d bin (Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
java -cp "bin;res" main.Main
```

`res` must be on the runtime classpath because maps, images, and sounds are
loaded as classpath resources. Compile output is written to `bin`.

## Controls

| Key | Action |
| --- | --- |
| `W`, `A`, `S`, `D` | Move up, left, down, and right |
| `Enter` | Attack, interact with nearby NPCs and objects, and advance dialogue |
| `F` | Use the ranged attack |
| `Space` | Guard |
| `C` | Open the character and inventory screen |
| `Q` | Open or close the quest log |
| `P` | Pause or resume |
| `Esc` | Open options |
| `A` / `D` while viewing quest pages | Previous / next quest page |
| `W` / `S` while in a menu | Move the selection |
| `Enter` while in a menu | Confirm the selection |

Some actions depend on facing and standing near the target. During dialogue,
press `Enter` to finish the typewriter animation, advance through pages, and
close the conversation.

## Storyline

You arrive in a desert kingdom where an ancient route to Cleopatra's lost tomb
has been sealed. A sailor points you toward Vhong, a village elder who needs
help with slimes disturbing the desert. In return, Vhong gives you an ancient
tablet and opens the eastern passage. Its riddle hints that a tool is needed to
cut through the wood blocking the way.

Beyond the passage, Beverly asks you to hunt the venomous snakes threatening
the region. Their key will let you travel farther, but the path to the pyramid
is guarded by another trial. Ding challenges you to defeat twelve monsters
after you first speak with him. Complete his trial and find the Pyramid Key in
the northern ruins; then the sailor can take you to the pyramid. Fight through
its ancient chambers, face Anubis, guardian of the dead, and discover whether
you are worthy of Cleopatra's lost tomb.

## NPC lore

| NPC | Role and history |
| --- | --- |
| **Vhong** | The elder of the desert village and the first guide of the journey. Vhong protects the village from the creatures of the desert and remembers the old route toward Cleopatra's tomb. He trusts the hunter with the slime hunt, then gives the Ancient Tablet and opens the eastern passage. |
| **Beverly** | An adviser who understands the dangers of the eastern passage. Beverly warns travelers about its venomous snakes and studies the routes beyond the village. She asks the hunter to clear the passage, hides the Snake Key nearby, and directs them toward Ding and the northern ruins. |
| **Ding** | Keeper of the northern trial and guardian of the Pyramid Key's secret. Ding tests a hunter's resolve by demanding twelve monsters defeated after the trial begins. Only a hunter who has also proven worthy with the Snake Key may learn where the Pyramid Key is hidden. |
| **The Sailor** | A seasoned traveler who carries voyagers between the First Island, the northern shore, and the pyramid. His boat will not cross into dangerous territory until the proper key is earned. When the ancient guardian falls, he recognizes the hunter as the hero who uncovered the lost tomb. |
| **The Merchant** | A traveling supplier stationed near the ruins. The Merchant trades arrows, weapons, shields, and potions to hunters preparing for longer journeys and the dangers beyond the desert. |

## Quest walkthrough

1. **Vhong - Slime hunt:** Speak to Vhong and defeat three slimes in the
   desert. Return to him to complete the stage and reveal the Ancient Tablet.
2. **Beverly - Snake hunt:** After Vhong's stage, talk to Beverly to begin the
   snake challenge in the eastern passage. Defeat three snakes and find the
   Snake Key she hides.
3. **Ding - Final trial:** Once the snake quest is active, speak to Ding in the
   northern ruins to start his trial. The trial counter resets when it begins;
   defeat twelve monsters after that conversation. Once you have the Snake
   Key and meet the requirement, return to Ding to reveal the Pyramid Key.
4. **The pyramid:** Collect the Pyramid Key and sail to the pyramid. Explore
   its connected floors, confront Anubis, and reach the lost tomb to complete
   the story.

The quest log (`Q`) shows objectives and progress. The sailor and passages
provide travel between areas; NPC dialogue gives local directions and quest
updates.

## Gameplay systems and improvements

- **Combat and defense:** Melee and ranged attacks use collision-aware hit
  detection. Defense reduces incoming damage with
  `attack / (1 + 0.06 * defense)`; positive hits deal at least one damage.
  Correctly timed, directional guarding can block an attack. Player max health
  starts at 6, increases by 2 per level, and is capped at 30.
- **Ice magic:** Ice projectiles freeze enemies for 1.5 seconds, prevent
  knockback on a freeze hit, and display a translucent frozen effect sized to
  cover large enemies and the boss.
- **Enemies and boss fight:** Slimes, snakes, mummies, and Anubis use
  pathfinding and aggro behavior. The Anubis battle displays a boss health bar
  and name during the encounter.
- **Inventory and merchant:** Red health potions and blue mana potions stack
  by type, show their quantity in the inventory, and restore 50% of the
  corresponding maximum stat without exceeding it. Each use consumes one.
  Merchant arrow purchases add to the arrow count in player stats; they do not
  take an inventory slot. Current merchant prices:

  | Item | Price |
  | --- | ---: |
  | Arrows | 1 coin |
  | Axe | 2 coins |
  | Blue mana potion | 1 coin |
  | Red health potion | 2 coins |
  | Normal sword | 3 coins |
  | Wooden shield | 3 coins |
  | Normal bow | 5 coins |
- **Saving and loading:** Three save slots retain player stats, position,
  character, inventory and equipment, item quantities, pickups, quest
  progress, keys, arrows, quest kill counters, and whether Ding's trial has
  started. Loading initializes movement and rebuilds the current map.
- **Performance and audio:** The game loop is paced for 60 updates per second,
  tile rendering is limited to the visible area, and entity paths are reused
  briefly between path searches. Background music starts when a new game or a
  saved game enters play.
- **Quest and presentation updates:** Quest markers and the quest log reflect
  progression; dialogue introduces each challenge. Destructible terrain,
  collision handling, attack hitboxes, and interaction checks support
  exploration and combat.

## Project layout

```text
.
├── src/
│   ├── ai/                 Pathfinding nodes and pathfinding
│   ├── data/               Save data, save/load, and boss progress
│   ├── entity/             Player, shared entity behavior, NPCs, projectiles
│   ├── main/               Application entry point, game loop, UI, input,
│   │                       assets, collisions, events, audio, transitions
│   ├── monster/            Slime, snake, mummy, and Anubis enemies
│   ├── object/             Weapons, equipment, pickups, doors, boats, props
│   ├── tile/               Tile definitions and map loading/rendering
│   └── tile_interactive/   Interactive and destructible map tiles
├── res/
│   ├── map/                Text tile maps
│   ├── tiles/              Tile images
│   ├── player/, xylo/      Character sprites and animations
│   ├── npc/, monster/      NPC and enemy sprites
│   ├── objects/            Item and world-object images
│   ├── projectile/         Projectile images
│   ├── sound/              Music and sound effects
│   └── effects/, loading/  Effects and loading-screen assets
├── bin/                    Compiled classes (generated)
├── config.txt              Audio configuration
├── save_slot_1.dat         Save slot 1
├── save_slot_2.dat         Save slot 2
└── save_slot_3.dat         Save slot 3
```

## Architecture

- `main.Main` creates the Swing window, adds `GamePanel`, loads audio settings,
  and starts the game thread.
- `main.GamePanel` owns the game state, player and map entity arrays, and the
  paced update/render loop. It uses an 18-by-12 tile viewport with 48-pixel
  tiles and supports 50-by-50 tile maps.
- `main.LoadingManager` initializes the title screen, starts a new game, and
  handles map transitions. `main.AssetSetter` creates NPCs, monsters, objects,
  and interactive tiles for each map.
- `entity.Entity` contains shared movement, collision, combat, sprite, and
  dialogue behavior. `entity.Player` implements player input, equipment,
  inventory, and combat.
- `main.KeyHandler`, `main.CollisionChecker`, and `main.eventHandler` handle
  keyboard input, collisions, NPC interactions, and map events.
- `main.UI` draws the title and pause screens, dialogue, inventory, quest log,
  options, loading screen, and messages.
- `tile.TileManager` loads tile images and text maps. `ai.PathFinder` supports
  entity navigation.
- `data.SaveLoad` serializes save slots; `main.Config` reads and writes audio
  settings. `main.CutsceneManager` and `main.EndingManager` control story
  sequences.

The tile-map indices loaded by `TileManager` are:

| Index | Map resource |
| --- | --- |
| 0 | `res/map/main.txt` |
| 1 | `res/map/secondmap.txt` |
| 2 | `res/map/pyramid_first_floor.txt` |
| 3 | `res/map/shop.txt` |
| 4 | `res/map/pyramid_first_basement.txt` |
| 5 | `res/map/pyramid_second_basement.txt` |
| 6 | `res/map/passage.txt` |

## Saves and settings

The title screen provides three save slots. In game, press `Esc`, open the save
option, select a slot, and confirm with `Enter`. Save files are written in the
process working directory as `save_slot_1.dat`, `save_slot_2.dat`, and
`save_slot_3.dat`.

The current serialized save data includes player statistics, position, map,
character choice, inventory/equipment and stack amounts, tracked pickups,
quest progress, key and arrow counts, kill counters, and Ding's trial state.
Anubis's defeated flag is not separately serialized, so boss completion is not
guaranteed to persist across a restart.
Older save files created before quest and key data were added cannot restore
those values and may load with reset quest progress.

Audio settings are read from and written to `config.txt` in the process working
directory.

## Troubleshooting

- **Resources are missing:** Run from the project root and include `res` on the
  runtime classpath.
- **The window opens to a loading screen:** Wait for asset initialization. If
  it remains there, check the Java console for missing or unreadable files in
  `res`.
- **`javac` or `java` is not recognized:** Install a JDK and add its `bin`
  directory to `PATH`.
- **A save appears empty or fails to load:** Check that the selected
  `save_slot_N.dat` exists and was created by a compatible build.
