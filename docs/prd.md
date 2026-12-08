# Roller Product Requirements Document

## 1. Product vision

Roller is a desktop 3D skatepark game built with Java, jMonkeyEngine 3.6.1, and the Minie physics engine.

The player rolls a ball around a skatepark, hits score targets, and then reaches the end target. Trap holes and negative-score targets must be avoided. The park is tilted with the mouse, and the ball moves according to the resulting slopes and its selected material.

## 2. Authoritative acceptance criteria

These acceptance criteria are the source of truth for product scope.

| ID | Requirement |
|---|---|
| AC1 | Draw a skatepark from panels. |
| AC2 | Tilt the park using the mouse to provide slopes for the ball; use physics for movement, with speed and bounce determined by the ball's material. |
| AC3 | Display a skybox around the 3D environment. |
| AC4 | Provide a configuration page for selecting the ball material. |
| AC5 | Provide an opening/loading screen. |
| AC6 | Provide a high-score table. |
| AC7 | Make a level designer accessible from the configuration screen, where the player can select park tiles and place them on a snapping grid to build a park. |
| AC8 | Allow park tiles to have different friction values, including sticky tiles that slow down a ball rolling across them. |

## 3. Product goals

- Provide a functional mouse-controlled 3D rolling-ball experience.
- Render skatepark panels and other level geometry as a physics-enabled environment.
- Apply material-specific speed and bounce behavior to the ball.
- Include targets, trap holes, negative-score targets, and an end target.
- Provide a clear start/loading flow and ball configuration flow.
- Persist and display high scores.
- Use the existing JSON-based level, skybox, lighting, settings, and Park/tile foundations where practical.

## 4. Target experience

The player starts from an opening/loading screen, configures the ball, starts a skatepark level, and controls the park tilt with the mouse.

Tilting the park creates slopes that move the ball. The ball:

- Gains or loses momentum based on slope and its selected material.
- Bounces according to material properties.
- Scores by hitting positive score targets.
- Loses score or fails attempts by entering trap holes or hitting negative score targets.
- Finishes the level after positive targets have been collected and the end target is reached.

## 5. Functional requirements

### FR-1: Opening/loading screen

- FR-1.1: The application shall display an opening/loading screen before gameplay.
- FR-1.2: The screen shall provide entry into New Game.
- FR-1.3: The screen shall provide access to ball configuration.
- FR-1.4: The screen shall provide access to stored high scores.
- FR-1.5: The screen shall not activate level physics before the player starts or loads a game.

Existing implementation may use the Loading, New Game, Settings, and GUI foundations. Load Game and Help are not complete gameplay requirements unless separately implemented.

### FR-2: Skatepark construction

- FR-2.1: The skatepark shall be assembled from panels.
- FR-2.2: The panel layout shall support ramps, flat panels, corners, and gaps.
- FR-2.3: Panels shall provide static collision surfaces.
- FR-2.4: The system shall support a JSON or tile-manifest representation of level geometry.
- FR-2.5: Missing or invalid skatepark geometry shall fall back safely and report a problem.

The Park module's `TileData[][][]` manifest and panel identifiers are suitable foundations. Each tile shall contain an identifier and cardinal rotation.

### FR-3: Park tilt control

- FR-3.1: The player shall control park tilt using mouse movement.
- FR-3.2: Horizontal mouse movement shall control one tilt axis.
- FR-3.3: Vertical mouse movement shall control the opposing tilt axis.
- FR-3.4: Tilt shall be bounded to prevent uncontrolled or inverted movement.
- FR-3.5: Tilt shall be applied through the park/level physics representation rather than by directly teleporting the ball.
- FR-3.6: A reset or neutral action shall return the park to an un-tilted state.

### FR-4: Ball physics

- FR-4.1: The ball shall use a sphere mesh and sphere collision shape.
- FR-4.2: The ball shall be dynamic and affected by gravity.
- FR-4.3: Movement shall respond to the slope created by park tilt.
- FR-4.4: Resting, rolling, and bouncing behavior shall use material-specific parameters.
- FR-4.5: Ball parameters shall include at least restitution and friction.
- FR-4.6: The selected material shall visibly or behaviorally affect the ball.
- FR-4.7: The engine shall use a stable physics update loop and shall isolate physics objects from UI objects.

### FR-5: Ball material configuration

- FR-5.1: The configuration page shall list available ball materials.
- FR-5.2: The player shall be able to select one material before a game starts.
- FR-5.3: The selected material shall set ball restitution and friction.
- FR-5.4: The selected material shall persist across application sessions.
- FR-5.5: If no valid material is saved, the application shall use a safe default.
- FR-5.6: The configuration page shall use the existing settings infrastructure where practical.
- FR-5.7: Returning from configuration shall discard unsaved material selection changes.

Material configuration shall be separate from, or clearly combined with, the existing fullscreen and start-level settings.

### FR-5A: Level designer

- FR-5A.1: The configuration screen shall provide a Level Designer action.
- FR-5A.2: The designer shall provide selectable flat, ramp, sticky, and corner tiles.
- FR-5A.3: Left-click shall place the selected tile at the nearest snapped grid position.
- FR-5A.4: Right-click shall remove a tile at the nearest snapped grid position.
- FR-5A.5: The designer shall allow the selected tile rotation to cycle through north, east, south, and west.
- FR-5A.6: Save shall persist the grid and select it as the custom park level.
- FR-5A.7: Clear shall remove every tile from the unsaved layout.
- FR-5A.8: Back shall close the designer and restore the configuration screen.

### FR-5B: Tile friction

- FR-5B.1: Every tile shall have a friction value.
- FR-5B.2: Sticky tiles shall use high friction and slow a ball that is rolling across them.
- FR-5B.3: Sticky tiles shall use a lower restitution value than normal tiles.
- FR-5B.4: Flat, ramp, and corner tiles shall support normal or custom friction values.
- FR-5B.5: Tile friction shall be persisted with the custom park layout.
- FR-5B.6: Tile friction shall affect Minie rigid-body collision behavior.

### FR-6: Targets and hazards

- FR-6.1: A level shall support positive score targets.
- FR-6.2: The player shall receive points for reaching each positive target.
- FR-6.3: A level shall support negative-score targets.
- FR-6.4: Hitting a negative-score target shall reduce the score.
- FR-6.5: A level shall support trap holes.
- FR-6.6: Entering a trap hole shall end or penalize the attempt.
- FR-6.7: The level shall include an end target.
- FR-6.8: The end target shall be active after the required positive targets have been hit.
- FR-6.9: Reaching the end target shall complete the level and calculate the final score.

Target positions, point values, required targets, and trap definitions shall be data-driven where practical.

### FR-7: Scoring

- FR-7.1: The game shall maintain an active score.
- FR-7.2: Positive targets shall increase the score.
- FR-7.3: Negative targets shall decrease the score.
- FR-7.4: Trap-hole penalties shall be applied according to level data.
- FR-7.5: The score shall be reset when a new game or level attempt starts.
- FR-7.6: A score shall be eligible for the high-score table if it is among the best results.

### FR-8: Level completion

- FR-8.1: Required positive targets shall be tracked individually.
- FR-8.2: The end target shall remain inactive until all required targets are collected.
- FR-8.3: Reaching the end target shall stop active play and display the final score.
- FR-8.4: The player shall be able to restart the level or return to the opening screen.
- FR-8.5: Restart shall restore the ball, park tilt, targets, and score to their initial state.

### FR-9: High-score table

- FR-9.1: The application shall store high scores persistently.
- FR-9.2: A high-score entry shall include at least score, level or skatepark identifier, ball material, and date or timestamp.
- FR-9.3: The high-score table shall be sorted by score in descending order.
- FR-9.4: The table shall display a bounded number of entries.
- FR-9.5: The opening/loading screen shall provide access to the high-score table.
- FR-9.6: Invalid or corrupted high-score data shall be ignored or reset safely.

### FR-10: Skybox

- FR-10.1: The 3D environment shall display a skybox.
- FR-10.2: The level shall define right, left, back, front, top, and bottom skybox textures.
- FR-10.3: A complete skybox shall surround the playable environment.
- FR-10.4: An incomplete or missing skybox shall fail safely and be logged.

## 6. Existing implementation behavior

The current codebase provides the following foundations:

- `Roller` starts a jMonkeyEngine `SimpleApplication`.
- `App` creates a Minie `BulletAppState` and starts the loading screen.
- `Loading` displays a graphical menu and settings entry.
- `Settings` persists fullscreen and start-level values.
- `Level` loads `levels.json` and creates balls, skyboxes, and lights.
- `Ball` creates spherical ball geometry.
- Ball restitution and friction are read from `game.yml`.
- `Level` applies an inverted-hull outline to balls.
- `LevelData` parses ball, light, and skybox data.
- `SettingsStore` persists settings in `~/.roller_settings.properties`.
- `ParkLoader` parses a 3D tile manifest into `TileData[][][]`.
- `ParkModel` loads tile models and has placeholder coordinate/rotation handling.

These foundations support implementation but do not by themselves satisfy the Roller gameplay acceptance criteria.

## 7. Configuration requirements

### 7.1 `game.yml`

The application shall support game configuration for:

- Render outline thickness.
- Default ball size.
- Resolution and fullscreen defaults.
- Test mode.
- Ball restitution.
- Ball friction.
- GUI font settings.

Invalid numeric or boolean values shall use safe defaults.

### 7.2 `levels.json`

Level data shall be able to define:

- Level identifier.
- Skybox textures.
- Ambient and directional lights.
- Ball identifiers, sizes, start positions, and materials.
- Park/tile layout data.
- Tile friction and sticky-tile definitions.
- Positive targets.
- Negative targets.
- Trap holes.
- The end target.
- Required target count.

The level loader shall support both a top-level level array and a recognized single-level object, but malformed or missing data shall not stop application startup.

### 7.3 Persistent user settings

Persistent settings shall include:

- Fullscreen mode.
- Start level.
- Selected ball material.
- High-score entries.

Missing settings shall use documented defaults. Invalid persisted values shall be ignored or replaced safely.

## 8. Park and tile requirements

`Park` shall provide:

- Parsing of a 3D tile manifest.
- A tile identifier and `N`, `S`, `E`, or `W` rotation.
- Scene-node construction for all present tiles.
- Positioning of tiles in X, Y, and Z coordinates.
- Loading of the corresponding tile model assets.
- Integration with physics as static panels.
- Friction metadata for each tile, including sticky-tile defaults.

The current Park implementation does not yet set tile positions or apply rotations correctly and shall not be considered complete until those behaviors work.

The Builder module shall be responsible for converting source 3D tile files into assets usable by jMonkeyEngine. Its public functionality shall validate input, report failures, and produce a usable output asset.

## 9. Assets

The product shall include or validate:

- Opening/loading background and logo.
- A six-face skybox for each level.
- Ball materials.
- Skatepark panel models.
- Target models or visual markers.
- Trap-hole visuals.
- Negative-target visuals.
- End-target visuals.
- The default UI font.

Missing assets shall produce clear diagnostics and safe fallback geometry or visuals.

## 10. Build and runtime requirements

- The project shall target Java 25.
- The project shall use Maven.
- The Roller application shall have a standard public entry point.
- The main application and Park/Builder modules shall be represented consistently in the Maven reactor.
- The application shall run on a desktop OpenGL environment.
- Release packaging shall include required dependencies and native runtime components.
- The Park module shall retain passing manifest and loader tests.
- Gameplay changes shall include focused tests for scoring, material behavior, targets, and physics configuration.

## 11. Quality requirements

- The opening and gameplay transitions shall be deterministic.
- Invalid JSON shall not crash the application.
- Invalid settings shall fall back safely.
- The mouse tilt shall be bounded and stable.
- Level restart shall remove old targets, physics controls, and scene nodes.
- Temporary test platforms shall not appear in normal gameplay.
- Physics and rendering shall remain responsive while the park is tilted.
- High-score persistence shall not corrupt existing entries.
- Missing assets shall not prevent fallback rendering.

## 12. MVP acceptance criteria

The MVP is complete when:

1. AC1: a skatepark is assembled from visible, collidable panels.
2. AC2: mouse movement tilts the park and moves the ball according to material physics.
3. AC3: a skybox surrounds the environment.
4. AC4: the player can select a ball material in the configuration screen.
5. AC5: an opening/loading screen is available.
6. AC6: completed scores are persisted and shown in a high-score table.

The MVP shall also demonstrate:

- Positive, negative, trap, and end targets.
- A positive target collection sequence.
- Restart and return-to-menu behavior.
- Safe fallback behavior for missing level data.
- A stable desktop executable.

## 13. Release scope

### MVP

- Opening/loading screen.
- Ball-material selection.
- Tilt-controlled park.
- Panel-based skatepark.
- Ball physics and material behavior.
- Skybox.
- Positive, negative, trap, and end targets.
- High-score persistence and display.

### Post-MVP

- Additional skatepark layouts.
- Additional ball materials.
- Enhanced menu graphics and help.
- Level progression.
- Park/tile asset conversion workflow.
- Save/load of mid-level progress.
- Expanded test and integration coverage.
