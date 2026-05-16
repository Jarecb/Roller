package com.jarec.roller.game;

import com.jme3.app.SimpleApplication;
import com.jme3.app.state.AppState;
import com.jarec.roller.game.app.App;

/**
 * The JMonkeyEngine game entry, you should only do initializations for your game here, game logic is handled by
 * Custom states {@link com.jme3.app.state.BaseAppState}, Custom controls {@link com.jme3.scene.control.AbstractControl}
 * and your custom entities implementations of the previous.
 *
 */
public class Roller extends SimpleApplication {

    public static void main(String[] args){
        Roller app = new Roller();
        app.start();
    }

    public Roller() {
    }

    public Roller(AppState... initialStates) {
        super(initialStates);
    }

    @Override
    public void simpleInitApp() {
        new App(assetManager, rootNode);
    }

}
