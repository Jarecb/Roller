package com.jarec.roller.game.app.screen;

import com.jarec.roller.game.GameProperties;
import com.jarec.roller.game.SettingsStore;
import com.jme3.app.SimpleApplication;
import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.input.RawInputListener;
import com.jme3.input.event.JoyAxisEvent;
import com.jme3.input.event.JoyButtonEvent;
import com.jme3.input.event.KeyInputEvent;
import com.jme3.input.event.MouseButtonEvent;
import com.jme3.input.event.MouseMotionEvent;
import com.jme3.input.event.TouchEvent;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Node;
import com.jme3.system.AppSettings;
import com.jme3.ui.Picture;

public class Settings {
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(Settings.class);
    private final SimpleApplication app;
    private final AssetManager assetManager;
    private final Node guiNode;
    private final Runnable onClose;

    private Picture background;
    private BitmapFont font;
    private BitmapText fullscreenText;
    private BitmapText levelText;
    private BitmapText saveText;
    private BitmapText backText;
    private BitmapText designerText;

    private static final int MEDIUM_FONT = GameProperties.getInt("gui.fontSizeMedium", 28);

    private float lastMouseX;
    private float lastMouseY;

    private boolean fullscreen;
    private int startLevel;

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
            lastMouseX = (float) evt.getX();
            lastMouseY = (float) evt.getY();
        }

        @Override
        public void onMouseButtonEvent(MouseButtonEvent evt) {
            if (!evt.isPressed()) return;
            if (evt.getButtonIndex() != 0) return; // left click

            if (isInside(fullscreenText, lastMouseX, lastMouseY)) {
                fullscreen = !fullscreen;
                updateTexts();
            } else if (isInside(levelText, lastMouseX, lastMouseY)) {
                startLevel = (startLevel >= 10) ? 1 : startLevel + 1;
                updateTexts();
            } else if (isInside(saveText, lastMouseX, lastMouseY)) {
                SettingsStore.setFullScreen(fullscreen);
                SettingsStore.setStartLevel(startLevel);
                SettingsStore.save();
                applyFullscreenChange(fullscreen);
                remove();
                if (onClose != null) onClose.run();
            } else if (isInside(backText, lastMouseX, lastMouseY)) {
                remove();
                if (onClose != null) onClose.run();
            } else if (isInside(designerText, lastMouseX, lastMouseY)) {
                remove();
                new com.jarec.roller.game.app.screen.LevelDesigner(
                        app, Settings.this::returnFromDesigner);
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

        private void updateTexts() {
            if (fullscreenText != null) fullscreenText.setText("Fullscreen: " + (fullscreen ? "ON" : "OFF"));
            if (levelText != null) levelText.setText("Start Level: " + startLevel);
        }

        private void applyFullscreenChange(boolean fs) {
            AppSettings as = null;
            try {
                var ctx = app.getContext();
                if (ctx != null) {
                    var getSettingsMethod = ctx.getClass().getMethod("getSettings");
                    var settingsObj = getSettingsMethod.invoke(ctx);
                    if (settingsObj instanceof AppSettings settings) {
                        as = settings;
                    }
                }
            } catch (Exception _) {
                // Handle context errors gracefully
            }

            if (as == null) {
                as = new AppSettings(true);
            }

            as.setFullscreen(fs);
            app.setSettings(as);

            restartApp();
        }

        private void restartApp() {
            try {
                app.restart();
            } catch (Exception _) {
                LOG.info("Fullscreen change saved. Restart the application to apply display mode.");
            }
        }
    };

    public Settings(SimpleApplication app, Runnable onClose) {
        this.app = app;
        this.assetManager = app.getAssetManager();
        this.guiNode = app.getGuiNode();
        this.onClose = onClose;
        this.fullscreen = SettingsStore.getFullScreen();
        this.startLevel = SettingsStore.getStartLevel();
        show();
    }

    private void show() {
        float screenW = (float) app.getCamera().getWidth();
        float screenH = (float) app.getCamera().getHeight();

        setCursorVisible(true);
        setFlyCamEnabled(false);

        try {
            background = new Picture("SettingsBackground");
            background.setImage(assetManager, "Textures/loading_bg.png", true);
            background.setWidth(screenW);
            background.setHeight(screenH);
            background.setPosition(0, 0);
            // Expressly send the background to a negative Z layer so text stays cleanly in front
            background.setLocalTranslation(0, 0, -1f);
            guiNode.attachChild(background);
        } catch (Exception _) {
            // Does nothing
        }

        try {
            font = assetManager.loadFont("Interface/Fonts/Default.fnt");
        } catch (Exception _) {
            // Does nothing
        }

        if (GameProperties.getBoolean("test.value", false)) {
            levelText = createButtonText("Start Level: " + startLevel,
                    screenW / 2f - 120f, screenH / 2f + 40f);
            guiNode.attachChild(levelText);
        }

        fullscreenText = createButtonText("Fullscreen: " + (fullscreen ? "ON" : "OFF"),
                screenW / 2f - 120f, screenH / 2f);
        guiNode.attachChild(fullscreenText);

        saveText = createButtonText("Save",
                screenW / 2f - 120f, screenH / 2f - 40f);
        backText = createButtonText("Back",
                screenW / 2f + 40f, screenH / 2f - 40f);

        guiNode.attachChild(saveText);
        guiNode.attachChild(backText);
        designerText = createButtonText(
                "Level Designer", screenW / 2f - 120f, screenH / 2f - 80f);
        guiNode.attachChild(designerText);

        app.getInputManager().addRawInputListener(mouseListener);
    }

    private void returnFromDesigner() {
        startLevel = SettingsStore.getStartLevel();
        show();
    }

    private BitmapText createButtonText(String text, float x, float y) {
        var bt = new BitmapText(font);
        bt.setSize((float) MEDIUM_FONT);
        bt.setColor(ColorRGBA.White);
        bt.setText(text);
        bt.setLocalTranslation(x, y, 0);
        return bt;
    }

    public void remove() {
        try {
            if (background != null) guiNode.detachChild(background);
            if (fullscreenText != null) guiNode.detachChild(fullscreenText);
            if (levelText != null) guiNode.detachChild(levelText);
            if (saveText != null) guiNode.detachChild(saveText);
            if (backText != null) guiNode.detachChild(backText);
            if (designerText != null) guiNode.detachChild(designerText);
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