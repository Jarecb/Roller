package com.jarec.roller.game.app.screen;

import com.jarec.roller.game.GameProperties;
import com.jme3.app.SimpleApplication;
import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;
import com.jme3.ui.Picture;
import com.jme3.font.BitmapText;
import com.jme3.font.BitmapFont;
import com.jme3.input.RawInputListener;
import com.jme3.input.event.MouseButtonEvent;
import com.jme3.input.event.MouseMotionEvent;
import com.jme3.input.event.KeyInputEvent;
import com.jme3.input.event.JoyAxisEvent;
import com.jme3.input.event.JoyButtonEvent;
import com.jme3.input.event.TouchEvent;
import com.jme3.math.ColorRGBA;

public class Loading {
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(Loading.class);
    private final SimpleApplication app;
    private final AssetManager assetManager;
    private final Node guiNode;

    private Picture background;
    private Picture logo;
    private BitmapFont font;
    private BitmapText newGameText;
    private BitmapText loadGameText;
    private BitmapText helpText;
    private BitmapText settingsText;

    private static final int LARGE_FONT = GameProperties.getInt("loading.fontSizeLarge", 36);
    private static final int MEDIUM_FONT = GameProperties.getInt("loading.fontSizeMedium", 28);

    private float lastMouseX;
    private float lastMouseY;

    private final Runnable onNewGame;

    private final RawInputListener mouseListener = new RawInputListener() {
        @Override public void beginInput() {
            // Does nothing
        }
        @Override public void endInput() {
            // Does nothing
        }
        @Override public void onKeyEvent(KeyInputEvent evt) {
            // Does nothing
        }
        @Override public void onJoyAxisEvent(JoyAxisEvent evt) {
            // Does nothing
        }
        @Override public void onJoyButtonEvent(JoyButtonEvent evt) {
            // Does nothing
        }
        @Override public void onTouchEvent(TouchEvent evt) {
            // Does nothing
        }

        @Override
        public void onMouseMotionEvent(MouseMotionEvent evt) {
            lastMouseX = evt.getX();
            lastMouseY = evt.getY();
        }

        @Override
        public void onMouseButtonEvent(MouseButtonEvent evt) {
            if (!evt.isPressed()) return;
            if (evt.getButtonIndex() != 0) return; // left click

            if (isInside(newGameText, lastMouseX, lastMouseY)) {
                // remove UI then notify
                remove();
                if (onNewGame != null) onNewGame.run();
            } else if (isInside(loadGameText, lastMouseX, lastMouseY)) {
                LOG.info("Load Game clicked (not implemented)");
            } else if (isInside(settingsText, lastMouseX, lastMouseY)) {
                // open settings screen: remove loading UI so settings doesn't overlay
                remove();
                new com.jarec.roller.game.app.screen.Settings(app, Loading.this::show);
            }
        }

        private boolean isInside(BitmapText bt, float mx, float my) {
            if (bt == null) return false;
            var x = bt.getLocalTranslation().x;
            var y = bt.getLocalTranslation().y;
            var w = bt.getLineWidth();
            var h = bt.getLineHeight();
            return mx >= x && mx <= x + w && my >= y - h && my <= y;
        }
    };

    public Loading(SimpleApplication app, Runnable onNewGame) {
        this.app = app;
        this.assetManager = app.getAssetManager();
        this.guiNode = app.getGuiNode();
        this.onNewGame = onNewGame;
        show();
    }

    private void show() {
        var screenW = app.getCamera().getWidth();
        var screenH = app.getCamera().getHeight();

        setCursorVisible(true);
        setFlyCamEnabled(false);

        try {
            background = new Picture("LoadingBackground");
            background.setImage(assetManager, "Textures/loading_bg.png", true);
            background.setWidth(screenW);
            background.setHeight(screenH);
            background.setPosition(0, 0);
            // Expressly send the background to a negative Z layer so text/logos stay cleanly in front
            background.setLocalTranslation(0, 0, -1f);
            guiNode.attachChild(background);
        } catch (Exception _) {
            // Does nothing
        }

        try {
            logo = new Picture("Logo");
            logo.setImage(assetManager, "Textures/logo.png", true);
            var lw = 400;
            var lh = 200;
            logo.setWidth(lw);
            logo.setHeight(lh);
            logo.setPosition((screenW - lw) / 2f, screenH - lh - 20f);
            guiNode.attachChild(logo);
        } catch (Exception _) {
            // Does nothing
        }

        try {
            font = assetManager.loadFont("Interface/Fonts/Default.fnt");
        } catch (Exception _) {
            // Does nothing
        }

        newGameText = createButtonText("New Game", LARGE_FONT, screenW / 2f - 80, screenH / 2f + 20);
        loadGameText = createButtonText("Load Game", MEDIUM_FONT, screenW / 2f - 80, screenH / 2f - 30);
        helpText = createButtonText("Help", MEDIUM_FONT, screenW / 2f - 80, screenH / 2f - 70);
        settingsText = createButtonText("Settings", MEDIUM_FONT, screenW / 2f - 80, screenH / 2f - 110);

        guiNode.attachChild(newGameText);
        guiNode.attachChild(loadGameText);
        guiNode.attachChild(helpText);
        guiNode.attachChild(settingsText);

        app.getInputManager().addRawInputListener(mouseListener);
    }

    private BitmapText createButtonText(String text, int size, float x, float y) {
        var bt = new BitmapText(font);
        bt.setSize(size);
        bt.setColor(ColorRGBA.White);
        bt.setText(text);
        bt.setLocalTranslation(x, y, 0);
        return bt;
    }

    public void remove() {
        try {
            if (background != null) guiNode.detachChild(background);
            if (logo != null) guiNode.detachChild(logo);
            if (newGameText != null) guiNode.detachChild(newGameText);
            if (loadGameText != null) guiNode.detachChild(loadGameText);
            if (helpText != null) guiNode.detachChild(helpText);
            if (settingsText != null) guiNode.detachChild(settingsText);
            app.getInputManager().removeRawInputListener(mouseListener);
        } catch (Exception _) {
            // Does nothing
        }

        setCursorVisible(false);
        setFlyCamEnabled(true);
    }

    private void setCursorVisible(boolean visible) {
        try {
            app.getInputManager().setCursorVisible(visible);
        } catch (Exception _) {
            // Does nothing
        }
    }

    private void setFlyCamEnabled(boolean enabled) {
        try {
            app.getFlyByCamera().setEnabled(enabled);
        } catch (Exception _) {
            // Does nothing
        }
    }
}