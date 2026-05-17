package com.jarec.roller.game.app;

import com.jarec.roller.game.SettingsStore;
import com.jme3.app.SimpleApplication;
import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;
import com.jarec.roller.game.app.screen.Loading;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class App {
    private static final Logger LOG = LoggerFactory.getLogger(App.class);

    private final AssetManager assetManager;
    private final Node rootNode;

    public App(SimpleApplication app) {
        LOG.info("Initializing game Core Application layer...");

        if (app == null) {
            LOG.error("Initialization context aborted: Provided SimpleApplication instance is null.");
            throw new IllegalArgumentException("SimpleApplication instance cannot be null");
        }

        this.assetManager = app.getAssetManager();
        this.rootNode = app.getRootNode();

        int startLevel = SettingsStore.getStartLevel();
        LOG.info("Retrieved target initial level index from SettingsStore: {}", startLevel);

        LOG.info("Spawning active Asset Loading Screen state...");
        new Loading(app, () -> {
            LOG.info("Loading screen asset pre-fetch completed. Dispatching level instantiation callback.");
            initializeGame(startLevel);
        });
    }

    private void initializeGame(int level) {
        LOG.info("Executing scene setup assembly routine for Level: {}", level);
        try {
            new Level(level, assetManager, rootNode);
            LOG.info("Scene graph structure and systems generation complete for Level: {}", level);
        } catch (Exception e) {
            LOG.error("Failed to compile or instantiate runtime assets for Level: {}", level, e);
        }
    }
}