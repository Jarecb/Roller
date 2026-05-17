package com.jarec.roller.game.app.screen;

import com.jarec.roller.game.GameProperties;
import com.jme3.app.SimpleApplication;
import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;
import com.jme3.font.BitmapText;
import com.jme3.font.BitmapFont;
import com.jme3.math.ColorRGBA;
import com.jme3.input.RawInputListener;
import com.jme3.input.event.MouseButtonEvent;
import com.jme3.input.event.MouseMotionEvent;
import com.jme3.input.event.KeyInputEvent;
import com.jme3.input.event.JoyAxisEvent;
import com.jme3.input.event.JoyButtonEvent;
import com.jme3.input.event.TouchEvent;
import com.jarec.roller.game.SettingsStore;

public class Settings {
    private final SimpleApplication app;
    private final AssetManager assetManager;
    private final Node guiNode;

    private BitmapFont font;
    private BitmapText fullscreenText, levelText, saveText, backText;

    private int screenW, screenH;
    private float lastMouseX, lastMouseY;

    private boolean fullscreen;
    private int startLevel;

    private final Runnable onClose;

    private final RawInputListener mouseListener = new RawInputListener() {
        @Override public void beginInput() {}
        @Override public void endInput() {}
        @Override public void onKeyEvent(KeyInputEvent evt) {}
        @Override public void onJoyAxisEvent(JoyAxisEvent evt) {}
        @Override public void onJoyButtonEvent(JoyButtonEvent evt) {}
        @Override public void onTouchEvent(TouchEvent evt) {}

        @Override
        public void onMouseMotionEvent(MouseMotionEvent evt) {
            lastMouseX = evt.getX();
            lastMouseY = evt.getY();
        }

        @Override
        public void onMouseButtonEvent(MouseButtonEvent evt) {
            if (!evt.isPressed()) return;
            if (evt.getButtonIndex() != 0) return;

            if (isInside(fullscreenText, lastMouseX, lastMouseY)) {
                fullscreen = !fullscreen;
                updateTexts();
            } else if (isInside(levelText, lastMouseX, lastMouseY)) {
                // cycle levels 1..10
                startLevel = startLevel >= 10 ? 1 : startLevel + 1;
                updateTexts();
            } else if (isInside(saveText, lastMouseX, lastMouseY)) {
                SettingsStore.setFullscreen(fullscreen);
                SettingsStore.setStartLevel(startLevel);
                SettingsStore.save();
                // attempt to apply fullscreen change immediately
                applyFullscreenChange(fullscreen);
                remove();
                if (onClose != null) onClose.run();
            } else if (isInside(backText, lastMouseX, lastMouseY)) {
                remove();
                if (onClose != null) onClose.run();
            }
        }
    };

    public Settings(SimpleApplication app, Runnable onClose) {
        this.app = app;
        this.assetManager = app.getAssetManager();
        this.guiNode = app.getGuiNode();
        this.onClose = onClose;

        this.fullscreen = SettingsStore.isFullscreen();
        this.startLevel = SettingsStore.getStartLevel();

        show();
    }

    private void show() {
        screenW = app.getCamera().getWidth();
        screenH = app.getCamera().getHeight();

        try { app.getInputManager().setCursorVisible(true); } catch (Exception ignored) {}
        try { app.getFlyByCamera().setEnabled(false); } catch (Exception ignored) {}

        try { font = assetManager.loadFont("Interface/Fonts/Default.fnt"); } catch (Exception ignored) {}

        fullscreenText = createText("Fullscreen: " + (fullscreen ? "ON" : "OFF"), 28, screenW / 2f - 120, screenH / 2f + 40);
        guiNode.attachChild(fullscreenText);
        // game.yml contains nested key 'test.value', map accordingly
        if (GameProperties.getBoolean("test.value", false)) {
            levelText = createText("Start Level: " + startLevel, 28, screenW / 2f - 120, screenH / 2f);
            guiNode.attachChild(levelText);
        }
        saveText = createText("Save", 28, screenW / 2f - 120, screenH / 2f - 40);
        backText = createText("Back", 28, screenW / 2f + 40, screenH / 2f - 40);

        guiNode.attachChild(saveText);
        guiNode.attachChild(backText);

        app.getInputManager().addRawInputListener(mouseListener);
    }

    private BitmapText createText(String text, int size, float x, float y) {
        BitmapText bt = new BitmapText(font, false);
        bt.setSize(size);
        bt.setColor(ColorRGBA.White);
        bt.setText(text);
        bt.setLocalTranslation(x, y, 0);
        return bt;
    }

    private void updateTexts() {
        if (fullscreenText != null) fullscreenText.setText("Fullscreen: " + (fullscreen ? "ON" : "OFF"));
        if (levelText != null) levelText.setText("Start Level: " + startLevel);
    }

    private boolean isInside(BitmapText bt, float mx, float my) {
        if (bt == null) return false;
        float x = bt.getLocalTranslation().x;
        float y = bt.getLocalTranslation().y;
        float w = bt.getLineWidth();
        float h = bt.getLineHeight();
        return mx >= x && mx <= x + w && my >= y - h && my <= y;
    }

    public void remove() {
        try {
            if (fullscreenText != null) guiNode.detachChild(fullscreenText);
            if (levelText != null) guiNode.detachChild(levelText);
            if (saveText != null) guiNode.detachChild(saveText);
            if (backText != null) guiNode.detachChild(backText);
            app.getInputManager().removeRawInputListener(mouseListener);
            try { app.getInputManager().setCursorVisible(false); } catch (Exception ignored) {}
            try { app.getFlyByCamera().setEnabled(true); } catch (Exception ignored) {}
        } catch (Exception ignored) {}
    }

    private void applyFullscreenChange(boolean fs) {
        try {
            // Try to get current AppSettings via context.getSettings() using reflection (safe across contexts)
            com.jme3.system.AppSettings as = null;
            try {
                Object ctx = app.getContext();
                if (ctx != null) {
                    try {
                        java.lang.reflect.Method m = ctx.getClass().getMethod("getSettings");
                        Object maybe = m.invoke(ctx);
                        if (maybe instanceof com.jme3.system.AppSettings) {
                            as = (com.jme3.system.AppSettings) maybe;
                        }
                    } catch (NoSuchMethodException nsme) {
                        // ignore
                    }
                }
            } catch (Throwable ignore) {}

            if (as == null) {
                as = new com.jme3.system.AppSettings(true);
            }

            as.setFullscreen(fs);
            app.setSettings(as);

            // Restarting the app applies the new settings
            try {
                app.restart();
            } catch (Throwable t) {
                // If restart not supported, fall back to stop/start via System exit request
                System.out.println("Fullscreen change saved. Restart the application to apply display mode.");
            }
        } catch (Throwable t) {
            System.out.println("Unable to apply fullscreen change at runtime. Please restart the game. Error: " + t.getMessage());
        }
    }
}
