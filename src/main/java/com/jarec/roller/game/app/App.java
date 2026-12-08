package com.jarec.roller.game.app;

import com.jarec.roller.game.SettingsStore;
import com.jme3.app.SimpleApplication;
import com.jme3.app.state.AppStateManager;
import com.jme3.asset.AssetManager;
import com.jme3.bullet.BulletAppState;
import com.jme3.scene.Node;
import com.jarec.roller.game.app.screen.Loading;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class App {
    private static final Logger LOG = LoggerFactory.getLogger(App.class);

    private final AssetManager assetManager;
    private final Node rootNode;
    private final AppStateManager stateManager;

    // Track the active Minie physics simulation context
    private BulletAppState physicsState;

    public App(SimpleApplication app) {
        LOG.info("Initializing game Core Application layer...");

        if (app == null) {
            LOG.error("Initialization context aborted: Provided SimpleApplication instance is null.");
            throw new IllegalArgumentException("SimpleApplication instance cannot be null");
        }

        this.assetManager = app.getAssetManager();
        this.rootNode = app.getRootNode();
        this.stateManager = app.getStateManager();

        // 1. Initialize Minie Physics Simulation State
        setupPhysicsContext();

        int startLevel = SettingsStore.getStartLevel();
        LOG.info("Retrieved target initial level index from SettingsStore: {}", startLevel);

        LOG.info("Spawning active Asset Loading Screen state...");
        new Loading(app, () -> {
            LOG.info("Loading screen asset pre-fetch completed. Dispatching level instantiation callback.");
            initializeGame(getStartLevelForNewGame());
        });
    }

    static int getStartLevelForNewGame() {
        return SettingsStore.getStartLevel();
    }

    /**
     * Instantiates the BulletAppState and attaches it to the game's state manager
     * so that the background physics space thread updates automatically every tick.
     */
    private void setupPhysicsContext() {
        LOG.info("Initializing Minie physics runtime context...");
        try {
            this.physicsState = new BulletAppState();

            // Optional debugging flag: Set to true if you want to visually render wireframes
            // of the collision meshes (very helpful during development).
            this.physicsState.setDebugEnabled(false);

            this.stateManager.attach(physicsState);
            LOG.info("Minie BulletAppState successfully attached to application StateManager.");
        } catch (Exception e) {
            LOG.error("Fatal error loading native physics runtime through Minie integration layers", e);
        }
    }

    private void initializeGame(int level) {
        LOG.info("Executing scene setup assembly routine for Level: {}", level);
        try {
            // 2. Pass the structural physics state reference directly down to the level renderer
            new Level(level, assetManager, rootNode, physicsState);
            LOG.info("Scene graph structure and systems generation complete for Level: {}", level);
        } catch (Exception e) {
            LOG.error("Failed to compile or instantiate runtime assets for Level: {}", level, e);
        }
    }
}