package com.jarec.roller.game.app;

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
        var startLevel = 2;
        // show loading UI inside the same game window; when New Game is pressed, initialize
        new Loading(app, () -> initializeGame(startLevel));
    }

    private void initializeGame(int level) {
        new Level(level, assetManager, rootNode);
    }
}
