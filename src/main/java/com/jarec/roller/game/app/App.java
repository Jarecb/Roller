package com.jarec.roller.game.app;

import com.jarec.roller.game.SettingsStore;
import com.jme3.app.SimpleApplication;
import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;
import com.jarec.roller.game.app.screen.Loading;

public class App {
    private final AssetManager assetManager;
    private final Node rootNode;

    public App(SimpleApplication app) {
        this.assetManager = app.getAssetManager();
        this.rootNode = app.getRootNode();
        new Loading(app, () -> initializeGame(SettingsStore.getStartLevel()));
    }

    private void initializeGame(int level) {
        new Level(level, assetManager, rootNode);
    }
}