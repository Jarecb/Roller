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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Settings {
    private static final Logger LOG = LoggerFactory.getLogger(Settings.class);

    private static final int FONT_SIZE = GameProperties.getInt("gui.fontSize", 28);

    private final SimpleApplication app;
    private final AssetManager assetManager;
    private final Node guiNode;
    private final Runnable onClose;

    private BitmapFont font;
    private BitmapText fullscreenText;
    private BitmapText levelText;
    private BitmapText saveText;
    private BitmapText backText;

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
            lastMouseX = evt.getX();
            lastMouseY = evt.getY();
        }

        @Override
        public void onMouseButtonEvent(MouseButtonEvent evt) {
            if (!evt.isPressed() || evt.getButtonIndex() != 0) return;

            // Pattern matching / Switch over targeted elements based on click location
            var clickedText = getClickedElement(lastMouseX, lastMouseY);
            if (clickedText == null) return;

            switch (clickedText) {
                case BitmapText t when t == fullscreenText -> {
                    fullscreen = !fullscreen;
                    updateTexts();
                }
                case BitmapText t when t == levelText -> {
                    startLevel = (startLevel >= 10) ? 1 : startLevel + 1;
                    updateTexts();
                }
                case BitmapText t when t == saveText -> {
                    SettingsStore.setFullScreen(fullscreen);
                    SettingsStore.setStartLevel(startLevel);
                    SettingsStore.save();
                    applyFullscreenChange(fullscreen);
                    closeSettings();
                }
                case BitmapText t when t == backText -> closeSettings();
                default -> {
                    // Does nothing
                }
            }
        }

        private void updateTexts() {
            if (fullscreenText != null) fullscreenText.setText("Fullscreen: " + (fullscreen ? "ON" : "OFF"));
            if (levelText != null) levelText.setText("Start Level: " + startLevel);
        }

        private BitmapText getClickedElement(float mx, float my) {
            if (isInside(fullscreenText, mx, my)) return fullscreenText;
            if (isInside(levelText, mx, my)) return levelText;
            if (isInside(saveText, mx, my)) return saveText;
            if (isInside(backText, mx, my)) return backText;
            return null;
        }

        private boolean isInside(BitmapText bt, float mx, float my) {
            if (bt == null) return false;
            var translation = bt.getLocalTranslation();
            float x = translation.x;
            float y = translation.y;
            float w = bt.getLineWidth();
            float h = bt.getLineHeight();
            return mx >= x && mx <= x + w && my >= y - h && my <= y;
        }

        private void closeSettings() {
            remove();
            if (onClose != null) {
                onClose.run();
            }
        }

        private void applyFullscreenChange(boolean fs) {
            AppSettings as = null;
            try {
                var ctx = app.getContext();
                if (ctx != null) {
                    var getSettingsMethod = ctx.getClass().getMethod("getSettings");
                    if (getSettingsMethod.invoke(ctx) instanceof AppSettings settings) {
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
        var screenW = app.getCamera().getWidth();
        var screenH = app.getCamera().getHeight();

        setCursorVisible(true);
        setFlyCamEnabled(false);
        loadFont();

        fullscreenText = createText("Fullscreen: " + (fullscreen ? "ON" : "OFF"), screenW / 2f - 120, screenH / 2f + 40);
        guiNode.attachChild(fullscreenText);

        if (GameProperties.getBoolean("test.value", false)) {
            levelText = createText("Start Level: " + startLevel, screenW / 2f - 120, screenH / 2f);
            guiNode.attachChild(levelText);
        }

        saveText = createText("Save", screenW / 2f - 120, screenH / 2f - 40);
        backText = createText("Back", screenW / 2f + 40, screenH / 2f - 40);

        guiNode.attachChild(saveText);
        guiNode.attachChild(backText);

        app.getInputManager().addRawInputListener(mouseListener);
    }

    private BitmapText createText(String text, float x, float y) {
        // Updated to use the non-deprecated constructor
        BitmapText bt = new BitmapText(font);
        bt.setSize(FONT_SIZE);
        bt.setColor(ColorRGBA.White);
        bt.setText(text);
        bt.setLocalTranslation(x, y, 0);
        return bt;
    }

    public void remove() {
        try {
            if (fullscreenText != null) guiNode.detachChild(fullscreenText);
            if (levelText != null) guiNode.detachChild(levelText);
            if (saveText != null) guiNode.detachChild(saveText);
            if (backText != null) guiNode.detachChild(backText);

            app.getInputManager().removeRawInputListener(mouseListener);
        } catch (Exception _) {
            // Suppress secondary clean-up exceptions safely via unnamed catch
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

    private void loadFont() {
        try {
            font = assetManager.loadFont("Interface/Fonts/Default.fnt");
        } catch (Exception _) {
            // Does nothing
        }
    }
}