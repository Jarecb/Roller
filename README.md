# Roller

Roller is a desktop 3D rolling-ball game prototype built with Java 25, jMonkeyEngine 3.6.1, and Minie physics.

## Requirements

- Java JDK 25 or newer
- Apache Maven 3.6 or newer
- A desktop environment with OpenGL support

## Build and test

From the repository root, build all Maven modules and run their tests:

```powershell
mvn clean verify
```

The Maven reactor contains the desktop game (`Game`), park/tile support (`Park`), and the placeholder asset builder (`Builder`). The `Game` module currently compiles the existing top-level `src` tree.

## Run the game

From the repository root:

```powershell
mvn -pl Game exec:exec
```

This launches Roller in a separate Java process using the `Game` module's runtime classpath. The game window should open directly to the Roller menu; the configured resolution is 1280x720. Test mode displays the engine FPS and statistics overlays, but does not open a blocking native settings dialog.

Keep the terminal open while playing. Close the game window to exit; press `Ctrl+C` in the terminal if needed.

If startup fails, check that `java -version` reports JDK 25 or newer and that the machine has a working desktop OpenGL driver. Run the command from the repository root so Maven can find the parent POM and `Game` module.

## Run or debug in IntelliJ IDEA

Open the repository as a Maven project. IntelliJ uses JDK 25 and the `Game` module for the shared `Roller` run configuration.

1. Open the project in IntelliJ.
2. Allow Maven import to finish.
3. Select **Roller** in the Run/Debug Configuration dropdown at the top-right.
4. Click the green **Run** icon or the **Debug** icon.

The configuration starts `com.jarec.roller.game.Roller`, uses the repository root as its working directory, and builds the `Game` module before launch.

### Try the custom park designer

1. Select **Settings** from the opening menu.
2. Select **Level Designer**.
3. Choose **Flat**, **Ramp**, **Sticky**, or **Corner**, then left-click a grid cell to place the tile.
4. Use **Rotate** to cycle tile orientation. Right-click a grid cell to remove its tile; **Clear** removes the layout.
5. Select **Save Park**, then **Back** to return through Settings to the opening menu.
6. Select **New Game** to load the custom park.

The layout is saved to `~/.roller_custom_park.json`. This is an early runnable designer slice: the editor is grid-based and the runtime uses simple placeholder box geometry. Sticky tiles are assigned higher physics friction than normal tiles.

## Project layout

- `src/main/java` and `src/main/resources`: Roller desktop game and its resources
- `Game`: Maven application module and Java entry point packaging
- `Park`: tile manifest model/loader and park scene support
- `Builder`: future tile asset conversion tooling
- `docs/prd.md`: product requirements and acceptance criteria
- `docs/plan.md`: phased delivery plan

## Configuration and data

- `src/main/resources/game.yml` contains display, rendering, test-mode, and default physics settings.
- `src/main/resources/levels.json` contains the sample level definitions.
- `~/.roller_settings.properties` stores fullscreen and starting-level preferences.
- `~/.roller_custom_park.json` stores the custom tile layout.

The project is under active development; score targets, hazards, park tilt controls, high scores, and the complete asset pipeline are not yet implemented.
