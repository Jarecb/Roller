# Roller Delivery Plan

## 1. Purpose and source of truth

This plan describes a test-first path from the current Roller prototype to the product defined in [`prd.md`](prd.md). The PRD acceptance criteria AC1–AC8 are authoritative. Existing code is treated as implementation groundwork, not proof that an acceptance criterion is complete.

Roller is a Java 25 desktop game using jMonkeyEngine 3.6.1 and Minie. The player tilts a panel-based skatepark with the mouse, rolls a material-configured ball to score targets, avoids hazards, reaches the end target, and can save high scores.

## 2. Current implementation baseline

### Present

- `Roller` bootstraps a jMonkeyEngine `SimpleApplication`.
- `App` attaches `BulletAppState`, reads a starting level, and opens the loading/menu UI.
- `Loading` provides New Game, Load Game, Help, and Settings UI; Load Game and Help are not implemented.
- `SettingsStore` persists fullscreen and start-level settings.
- `Level` and `LevelData` load JSON-defined balls, lighting, and six-face skybox mappings, with a fallback ball.
- `Ball` builds a spherical mesh. Ball friction and restitution are currently configuration-based.
- `ParkLoader` parses a 3D `TileData[][][]` manifest.
- `TileData` now has rotation, friction, and sticky-tile metadata.
- `ParkModel` attempts to load tile models and applies grid spacing and cardinal rotation.
- A `LevelDesigner` UI is reachable from Settings. It has a fixed snap grid, flat/ramp/sticky/corner palette, rotations, placement/removal, save, and clear actions.
- `ParkLayoutStore` persists a custom layout to `~/.roller_custom_park.json`.
- Custom level loading creates simple box-based tiles and applies each saved tile's friction to its static rigid body.
- The latest Sonar cleanup removed stale commented-out park-loading code, consolidated repeated rendering constants, simplified conditional logic, and made numeric conversions explicit.
- `LevelDesigner` now keeps mouse-action handlers with its input listener, uses named tile/grid constants and a color-selection switch, and returns an empty grid-position array rather than `null`.
- The JVM-required `Roller.main(String[])` signature is retained, with its intentionally unused argument documented to static analysis.

### Incomplete or unverified against the PRD

- The designer is a 2D text-grid prototype, not a 3D preview of assembled park panels. Its available tile choices are not yet validated against real panel models.
- Custom park physics and placement require runtime verification; saved layouts currently use placeholder geometry rather than authored tile assets.
- Sticky friction metadata is wired into custom tile rigid bodies, but gameplay must demonstrate that it slows a moving ball as intended.
- There is no mouse-controlled park tilt.
- Panel-based park collisions and a complete tile asset set are not established.
- Ball material selection is not implemented as a persistent material configuration workflow.
- Positive/negative targets, traps, an end target, scoring, and completion/restart flow are absent.
- Persistent high scores and a high-score table are absent.
- Skybox asset references and checked-in skybox assets need reconciliation.
- The Maven reactor now includes `Game`, `Park`, and `Builder`; `Game` compiles the existing top-level `src` tree.
- Park tests no longer depend on Mockito's unsupported Java 25 static instrumentation. The prior compatibility failure was removed by replacing static mocking with a real manifest fixture and a lightweight `AssetManager` proxy.
- The Builder module remains a placeholder.

## 3. Delivery principles and definition of done

Every implementation action in this plan follows TDD:

1. Write or update a focused failing test for the expected behavior.
2. Implement the smallest change that makes the test pass.
3. Refactor while keeping the tests green.
4. Run the focused tests, then the relevant module/build checks.

Every change must also:

- Follow clean-code and DRY practices: reuse shared parsing, grid, persistence, and physics helpers rather than duplicating behavior.
- Keep each method's cognitive complexity below 10. Split decision-heavy workflows into named, single-purpose methods and verify with the configured inspection/static-analysis tool.
- Keep UI input, park layout data, persistence, scene construction, and physics responsibilities separated.
- Avoid silent fallbacks for save/load or asset failures; surface actionable feedback and log diagnostics.
- Add no unrelated behavior while addressing a phase.

A phase is complete only when its acceptance tests pass, its code is integrated into the supported build, and the affected behavior is manually verified where graphics or physics are involved.

## 4. Blockers and dependency gates

| Blocker | Impact | Resolution gate |
|---|---|---|
| Missing/inconsistent panel and skybox assets | Realistic designer preview, park scenes, and levels cannot be validated | Inventory and resolve asset paths; provide real or explicitly approved placeholder assets |
| No defined tilt/score/target data contract | Gameplay features would otherwise be implemented against incompatible assumptions | Agree on the small level data model and physics interaction contract before implementation |

Do not treat a later phase as blocked by unrelated Builder tooling unless it requires converted models; use approved primitive/test assets to complete independent gameplay logic.

## 5. Phased plan

### Phase 0 — Establish a green, testable baseline

**Status: Complete.** `mvn clean verify` builds all three modules and runs their tests on Java 25. `mvn -pl Game exec:java` launches the desktop application.

**Exit condition met:** Production Roller, Park, and Builder code can be built through one documented command, focused tests run on the supported JDK, and the game has a standard Java entry point.

#### 0.1 Build and test foundation — complete

- Added the `Game` Maven module and included it in the parent reactor. It currently compiles the legacy root `src` tree.
- Added a public `main(String[])` entry point and a reflection test for its standard JVM signature.
- Added Maven execution and JAR manifest configuration for the desktop entry point.
- Removed the Java 25 Mockito static-mocking failure from the Park tests and declared Gson directly in the Park module.
- Documented `mvn clean verify` and `mvn -pl Game exec:java`.

#### 0.2 Current-feature regression tests — baseline coverage added

- Added Park tests for manifest parsing, TileData friction defaults/custom friction classification, and ParkModel behavior using a fixture.
- Added Game tests for custom layout save/load round-trip, invalid layout handling, sticky friction persistence, and the application entry point.
- Remaining regression coverage for level parsing/fallbacks, Settings persistence, and missing-asset behavior is scheduled with the feature phases that change those behaviors.

#### 0.3 Static-analysis cleanup — complete

- Resolved the reported SonarJava findings in `Level.java`, `LevelDesigner.java`, and `Roller.java` without changing the JVM entry-point contract or required `RawInputListener` callbacks.
- Replaced repeated string literals with constants, removed obsolete commented code, and simplified nested conditionals and grid-position handling.
- Added explicit integer-to-float conversions where screen/grid coordinates require them; moved designer input handlers into the listener that uses them.
- Verified the three affected files with IntelliJ inspections and ran `mvn clean verify` successfully.

**Dependencies:** None.  
**Can run in parallel:** Build setup, regression-test design, and static-analysis cleanup were independent; all are now integrated.

### Phase 1 — Complete the level designer and tile model (AC1, AC7, AC8)

**Exit condition:** A layout can be edited, saved, reopened, loaded as a park, and its tile friction is observable in physics.

#### 1.1 Define the reusable tile/layout contract

- **Test first:** Specify and test a tile value object with tile ID, grid coordinates, rotation, and friction; verify defaults, bounds, and serialization.
- Extract grid snapping, rotation stepping, and placement validation from UI event handling.
- Define stable tile IDs and friction/restitution defaults for flat, ramp, sticky, and corner tiles.
- Validate friction as a finite, non-negative value and set a documented upper bound appropriate to Minie.
- Keep the layout store independent of jMonkeyEngine and UI.

#### 1.2 Designer workflow and persistence

- **Test first:** Cover placement on snapped cells, replacement, rotation, removal, clear, save, reopen, empty layout, and corrupt save feedback.
- Keep Settings-to-designer navigation and return navigation functional.
- Replace ambiguous text-only placement affordances with visible grid cells, clear palette selection, and status messages.
- Save layouts atomically; preserve the last valid layout if a save fails.
- Ensure saved layouts can be selected as the custom park without relying on a magic level number spread across classes.

#### 1.3 Park rendering and physics

- **Test first:** Verify each tile's world transform, rotation, collision shape, and friction/restitution configuration through testable construction helpers.
- Load authored tile models when present, with explicit visible placeholder geometry in development when absent.
- Snap tile transforms to one shared grid definition used by both designer and runtime.
- Add static collision surfaces matching the tile shape/orientation.
- Demonstrate sticky tiles slowing the ball in a repeatable physics test or controlled manual test.
- Keep rendering data and physics configuration derived from the same tile definition.

**Dependencies:** Phase 0 build gate. 1.1 precedes 1.2 and 1.3.  
**Can run in parallel:** 1.2 UI work and 1.3 tile scene work can proceed after the 1.1 contract is agreed; integrate against the shared contract.

### Phase 2 — Build a complete park scene and control scheme (AC1, AC2, AC3)

**Exit condition:** Player can control bounded park tilt, the ball responds through physics, and the park is a collidable panel layout within a working skybox.

#### 2.1 Panel layout and level assets

- **Test first:** Verify level parsing for panels, positions, rotations, skybox paths, and missing-asset outcomes.
- Inventory all existing skybox and model files against level references.
- Add or correct panel and skybox assets; document canonical asset paths.
- Build panels from the reusable Phase 1 tile definitions and attach colliders.
- Ensure panel gaps and trap-ready spaces remain representable.

#### 2.2 Mouse tilt

- **Test first:** Test input-to-angle mapping, dead zone, bounds, neutral reset, and sensitivity independent of rendering.
- Add a dedicated tilt controller with low-complexity methods and configurable sensitivity/maximum angle.
- Apply tilt to a physics-compatible park root or equivalent physical representation; do not directly teleport the ball.
- Cleanly register/unregister input mappings as gameplay starts and ends.
- Manually verify control feel, stability, and simultaneous ball movement.

#### 2.3 Ball material behavior and skybox integration

- **Test first:** Verify material selection maps to expected ball friction/restitution, persists, and falls back when invalid.
- Add the material selector to the configuration screen and persist a stable material ID.
- Keep ball material coefficients separate from per-tile surface friction; verify both participate in contact behavior.
- Validate skybox face completeness and show a useful fallback when a referenced texture is missing.

**Dependencies:** 2.1 and 2.2 depend on Phase 1 tile contract; 2.3 depends on Phase 0 and asset inventory.  
**Can run in parallel:** Asset inventory (2.1), tilt controller tests (2.2), and ball material model/persistence (2.3) can proceed independently; integrate them in the park runtime.

### Phase 3 — Targets, hazards, scoring, and completion

**Exit condition:** A complete level loop tracks targets, applies penalties, gates the end target, and supports restart.

#### 3.1 Level objective data and collision events

- **Test first:** Define tests for positive targets, negative targets, trap holes, end target, target re-entry, and invalid/missing objective data.
- Add data-driven target IDs, positions, values, activation conditions, and trap penalties.
- Separate collision/event detection from score and progression rules.
- Ensure a target can score only once per attempt unless the PRD explicitly requires repeat scoring.

#### 3.2 Score and progression rules

- **Test first:** Cover score increments/decrements, target completion, end-target gating, failure, and final score.
- Implement a small deterministic gameplay model, independent of UI and rendering.
- Display score and objective status in a HUD.
- Show success/failure states with restart and return-to-menu actions.
- Reset ball, park tilt, target states, score, and physics on restart.

**Dependencies:** Phase 2 physics scene and Phase 0 level model.  
**Can run in parallel:** Objective parsing/collision setup and pure scoring/progression model can proceed in parallel once the shared objective contract is defined.

### Phase 4 — High scores and opening flow (AC5, AC6)

**Exit condition:** Player can reach the game from the opening screen and completed results persist and display in a ranked table.

#### 4.1 Opening/loading flow

- **Test first:** Cover menu navigation, configuration return, start-game transition, and input listener cleanup.
- Keep New Game as the start action.
- Add direct access to material configuration and high scores.
- Keep Load Game visibly unavailable until save/load is implemented; do not imply a working feature.

#### 4.2 High-score persistence and UI

- **Test first:** Test ordering, tie behavior, maximum entry count, invalid-file handling, and persistence round-trip.
- Store score, level/layout ID, ball material, and timestamp.
- Add a high-score screen reachable from the opening screen.
- Submit a score only after a completed attempt and avoid duplicate submissions on repeated screen transitions.

**Dependencies:** 4.2 depends on Phase 3 final-score output.  
**Can run in parallel:** 4.1 can proceed independently; score store/model tests and UI shell can proceed in parallel after the score record shape is set.

### Phase 5 — Release hardening and optional tooling

**Exit condition:** The MVP acceptance criteria pass from a clean build and a packaged desktop run.

#### 5.1 Runtime and content hardening

- **Test first:** Add smoke checks for startup configuration, missing resources, fallback level, and clean shutdown.
- Remove temporary test platforms from production mode; gate development-only geometry explicitly.
- Verify scene/physics cleanup on restart, failure, and return to menu.
- Verify all references in `levels.json` resolve to real assets.
- Run all AC1–AC8 walkthroughs with a clean user settings directory and a populated one.

#### 5.2 Builder module (independent follow-on)

- **Test first:** Define accepted source formats, invalid inputs, output paths, and conversion success/failure tests.
- Implement tile conversion only after the required source format and asset pipeline are chosen.
- Keep conversion independent from runtime game code; the game consumes validated `.j3o` assets.

**Dependencies:** 5.1 depends on Phases 0–4. 5.2 depends on an agreed source format and is not required to complete the MVP when suitable panel assets already exist.

## 6. Parallel work map

| Workstream | Can proceed in parallel with | Must wait for |
|---|---|---|
| Maven integration and Java 25 test-tool fix | Regression-test design; asset inventory | None |
| Tile/layout domain model | Build foundation | Phase 0 build gate for integration |
| Designer UI | Park rendering implementation | Shared tile/layout contract |
| Tile physics and sticky friction | Designer persistence | Shared friction contract and build gate |
| Skybox/panel asset audit | Tilt-controller unit tests | None |
| Ball material selection | Panel asset audit | Build foundation |
| Objective/scoring model | Objective collision setup | Shared objective data contract |
| Opening-screen navigation | Score model work | None |
| High-score screen | High-score persistence tests | Final-score contract from Phase 3 |
| Builder conversion | Release hardening | Source model format decision |

Parallel work must use separate files or agreed interfaces. Avoid concurrent edits to the same UI/controller or data-contract files; nominate one integrator for each shared contract.

## 7. MVP completion checklist

- [ ] One documented Maven build compiles Roller, Park, and Builder.
- [ ] TDD checks pass on the supported JDK/toolchain.
- [ ] AC1: panel-based skatepark renders and has collision surfaces.
- [ ] AC2: mouse tilts the park and physics gives the ball material-dependent movement and bounce.
- [ ] AC3: a complete skybox surrounds gameplay.
- [ ] AC4: player can select and persist ball material.
- [ ] AC5: opening/loading screen starts the game.
- [ ] AC6: high scores persist and display in descending order.
- [ ] AC7: configuration opens a designer where tiles snap together, rotate, save, reload, and remove.
- [ ] AC8: per-tile friction persists and sticky tiles observably slow the ball.
- [ ] Targets, hazards, score, end condition, restart, and return-to-menu work as described by the PRD.
- [ ] Each changed behavior has focused tests, clean interfaces, and methods below cognitive complexity 10.
