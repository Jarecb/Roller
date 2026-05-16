package com.jarec.roller.game.app;
import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;

public class App {
    private final AssetManager assetManager;
    private final Node rootNode;

    public App(AssetManager assetManager, Node rootNode) {
        this.assetManager = assetManager;
        this.rootNode = rootNode;
        initializeGame(2);
    }

    private void initializeGame(int level) {
        new Level(level, assetManager, rootNode);
    }
}
