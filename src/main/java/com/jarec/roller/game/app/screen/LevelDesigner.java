package com.jarec.roller.game.app.screen;

import com.jarec.roller.game.GameProperties;
import com.jarec.roller.game.ParkLayoutStore;
import com.jarec.roller.game.SettingsStore;
import com.jme3.app.SimpleApplication;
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
import com.jme3.ui.Picture;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LevelDesigner {
    private static final int GRID_WIDTH = 8;
    private static final int GRID_HEIGHT = 6;
    private static final int TILE_LABEL_SIZE = 28;
    private static final float GRID_CELL_SIZE = 55f;
    private static final int CUSTOM_LEVEL = 99;
    private static final String TILE_STICKY = "sticky";
    private static final String TILE_RAMP = "ramp";
    private static final String TILE_CORNER = "corner";

    private final SimpleApplication app;
    private final Node guiNode;
    private final Runnable onClose;
    private final Map<String, BitmapText> paletteText = new HashMap<>();
    private final BitmapText[][] gridText = new BitmapText[GRID_HEIGHT][GRID_WIDTH];
    private final String[][] gridIds = new String[GRID_HEIGHT][GRID_WIDTH];
    private final String[][] gridRotations = new String[GRID_HEIGHT][GRID_WIDTH];
    private final float[][] gridFriction = new float[GRID_HEIGHT][GRID_WIDTH];

    private Picture background;
    private BitmapFont font;
    private BitmapText titleText;
    private BitmapText selectedText;
    private BitmapText saveText;
    private BitmapText clearText;
    private BitmapText rotateText;
    private BitmapText backText;

    private float lastMouseX;
    private float lastMouseY;
    private String selectedId = "flat";
    private String selectedRotation = "N";
    private float gridOriginX;
    private float gridOriginY;

    private final RawInputListener inputListener = new RawInputListener() {
        @Override public void beginInput() {
            // This screen only responds to mouse input.
        }

        @Override public void endInput() {
            // This screen only responds to mouse input.
        }

        @Override public void onKeyEvent(KeyInputEvent evt) {
            // This screen does not bind keyboard actions.
        }

        @Override public void onJoyAxisEvent(JoyAxisEvent evt) {
            // This screen does not use joystick axes.
        }

        @Override public void onJoyButtonEvent(JoyButtonEvent evt) {
            // This screen does not use joystick buttons.
        }

        @Override public void onTouchEvent(TouchEvent evt) {
            // This desktop screen does not handle touch input.
        }

        @Override
        public void onMouseMotionEvent(MouseMotionEvent evt) {
            lastMouseX = (float) evt.getX();
            lastMouseY = (float) evt.getY();
        }

        @Override
        public void onMouseButtonEvent(MouseButtonEvent evt) {
            if (!evt.isPressed()) return;

            if (evt.getButtonIndex() == 0) {
                handleLeftClick();
            } else if (evt.getButtonIndex() == 1) {
                removeTileAtMouse();
            }
        }

        private void handleLeftClick() {
            for (Map.Entry<String, BitmapText> entry : paletteText.entrySet()) {
                if (isInside(entry.getValue())) {
                    selectedId = entry.getKey();
                    updateSelectedText();
                    return;
                }
            }

            if (isInside(saveText)) {
                saveLayout();
                return;
            }
            if (isInside(clearText)) {
                clearLayout();
                return;
            }
            if (isInside(rotateText)) {
                selectedRotation = nextRotation(selectedRotation);
                rotateText.setText("Rotate: " + selectedRotation);
                return;
            }
            if (isInside(backText)) {
                remove();
                if (onClose != null) onClose.run();
                return;
            }

            int[] gridPosition = gridPositionAtMouse();
            if (gridPosition.length > 0) {
                placeTile(gridPosition[0], gridPosition[1]);
            }
        }

        private void removeTileAtMouse() {
            int[] gridPosition = gridPositionAtMouse();
            if (gridPosition.length == 0) return;
            int x = gridPosition[0];
            int y = gridPosition[1];
            gridIds[y][x] = null;
            gridRotations[y][x] = null;
            gridFriction[y][x] = 0f;
            gridText[y][x].setText(".");
            gridText[y][x].setColor(ColorRGBA.LightGray);
        }

        private void placeTile(int x, int y) {
            gridIds[y][x] = selectedId;
            gridRotations[y][x] = selectedRotation;
            gridFriction[y][x] = TILE_STICKY.equals(selectedId) ? 0.95f : 0.4f;
            gridText[y][x].setText(tileLabel(selectedId));
            gridText[y][x].setColor(tileColor(selectedId));
        }

        private int[] gridPositionAtMouse() {
            int x = (int) ((lastMouseX - gridOriginX) / GRID_CELL_SIZE);
            int y = (int) ((gridOriginY - lastMouseY) / GRID_CELL_SIZE);
            if (x >= 0 && x < GRID_WIDTH && y >= 0 && y < GRID_HEIGHT) {
                return new int[]{x, y};
            }
            return new int[0];
        }

        private void saveLayout() {
            List<ParkLayoutStore.TilePlacement> placements = new ArrayList<>();
            for (int y = 0; y < GRID_HEIGHT; y++) {
                for (int x = 0; x < GRID_WIDTH; x++) {
                    if (gridIds[y][x] != null) {
                        placements.add(new ParkLayoutStore.TilePlacement(
                                x, y, gridIds[y][x],
                                gridRotations[y][x] == null ? "N" : gridRotations[y][x],
                                gridFriction[y][x]));
                    }
                }
            }

            if (ParkLayoutStore.save(placements)) {
                SettingsStore.setStartLevel(CUSTOM_LEVEL);
                SettingsStore.save();
                saveText.setText("Saved - Custom Park");
            } else {
                saveText.setText("Save Failed");
            }
        }

        private void clearLayout() {
            for (int y = 0; y < GRID_HEIGHT; y++) {
                for (int x = 0; x < GRID_WIDTH; x++) {
                    gridIds[y][x] = null;
                    gridRotations[y][x] = null;
                    gridFriction[y][x] = 0f;
                    gridText[y][x].setText(".");
                    gridText[y][x].setColor(ColorRGBA.LightGray);
                }
            }
        }

        private String nextRotation(String rotation) {
            return switch (rotation) {
                case "N" -> "E";
                case "E" -> "S";
                case "S" -> "W";
                default -> "N";
            };
        }

        private ColorRGBA tileColor(String tileId) {
            return switch (tileId) {
                case TILE_STICKY -> ColorRGBA.Magenta;
                case TILE_RAMP -> ColorRGBA.Orange;
                case TILE_CORNER -> ColorRGBA.Cyan;
                default -> ColorRGBA.White;
            };
        }

        private boolean isInside(BitmapText text) {
            if (text == null) return false;
            float x = text.getLocalTranslation().x;
            float y = text.getLocalTranslation().y;
            float width = text.getLineWidth();
            float height = text.getLineHeight();
            return lastMouseX >= x && lastMouseX <= x + width
                    && lastMouseY >= y - height && lastMouseY <= y;
        }
    };

    public LevelDesigner(SimpleApplication app, Runnable onClose) {
        this.app = app;
        this.guiNode = app.getGuiNode();
        this.onClose = onClose;
        show();
    }

    private void show() {
        float screenW = (float) app.getCamera().getWidth();
        float screenH = (float) app.getCamera().getHeight();
        app.getInputManager().setCursorVisible(true);
        app.getFlyByCamera().setEnabled(false);

        background = new Picture("LevelDesignerBackground");
        background.setImage(app.getAssetManager(), "Textures/loading_bg.png", true);
        background.setWidth(screenW);
        background.setHeight(screenH);
        background.setPosition(0, 0);
        background.setLocalTranslation(0, 0, -1f);
        guiNode.attachChild(background);

        font = app.getAssetManager().loadFont("Interface/Fonts/Default.fnt");
        int fontSize = GameProperties.getInt("gui.fontSizeMedium", 28);
        titleText = createText("Level Designer - click a grid tile to place",
                fontSize, 30f, screenH - 30f);
        selectedText = createText("", fontSize - 4, 30f, screenH - 75f);
        guiNode.attachChild(titleText);
        guiNode.attachChild(selectedText);

        float paletteX = 30f;
        float paletteY = screenH - 125f;
        addPaletteItem("flat", "Flat", paletteX, paletteY);
        addPaletteItem(TILE_RAMP, "Ramp", paletteX, paletteY - 40f);
        addPaletteItem(TILE_STICKY, "Sticky", paletteX, paletteY - 80f);
        addPaletteItem(TILE_CORNER, "Corner", paletteX, paletteY - 120f);

        gridOriginX = 230f;
        gridOriginY = screenH - 145f;
        for (int y = 0; y < GRID_HEIGHT; y++) {
            for (int x = 0; x < GRID_WIDTH; x++) {
                gridText[y][x] = createText(".", TILE_LABEL_SIZE,
                        gridOriginX + (float) x * GRID_CELL_SIZE,
                        gridOriginY - (float) y * GRID_CELL_SIZE);
                gridText[y][x].setColor(ColorRGBA.LightGray);
                guiNode.attachChild(gridText[y][x]);
            }
        }

        saveText = createText("Save Park", fontSize,
                gridOriginX, gridOriginY - GRID_HEIGHT * GRID_CELL_SIZE - 10f);
        clearText = createText("Clear", fontSize,
                gridOriginX + 150f, gridOriginY - GRID_HEIGHT * GRID_CELL_SIZE - 10f);
        rotateText = createText("Rotate: N", fontSize,
                gridOriginX + 280f, gridOriginY - GRID_HEIGHT * GRID_CELL_SIZE - 10f);
        backText = createText("Back", fontSize,
                gridOriginX + 460f, gridOriginY - GRID_HEIGHT * GRID_CELL_SIZE - 10f);
        guiNode.attachChild(saveText);
        guiNode.attachChild(clearText);
        guiNode.attachChild(rotateText);
        guiNode.attachChild(backText);

        loadLayout();
        updateSelectedText();
        app.getInputManager().addRawInputListener(inputListener);
    }

    private void addPaletteItem(String id, String label, float x, float y) {
        BitmapText text = createText(label, 26, x, y);
        paletteText.put(id, text);
        guiNode.attachChild(text);
    }

    private void loadLayout() {
        for (ParkLayoutStore.TilePlacement tile : ParkLayoutStore.load()) {
            if (tile.x() >= 0 && tile.x() < GRID_WIDTH
                    && tile.z() >= 0 && tile.z() < GRID_HEIGHT) {
                gridIds[tile.z()][tile.x()] = tile.id();
                gridRotations[tile.z()][tile.x()] = tile.rotation();
                gridFriction[tile.z()][tile.x()] = tile.friction();
                gridText[tile.z()][tile.x()].setText(tileLabel(tile.id()));
            }
        }
    }

    private String tileLabel(String id) {
        return switch (id) {
            case TILE_RAMP -> "R";
            case TILE_STICKY -> "S";
            case TILE_CORNER -> "C";
            default -> "F";
        };
    }

    private void updateSelectedText() {
        selectedText.setText("Selected: " + selectedId + " | Rotation: " + selectedRotation
                + " | left=place, right=remove");
    }

    private BitmapText createText(String text, int size, float x, float y) {
        BitmapText label = new BitmapText(font);
        label.setSize((float) size);
        label.setColor(ColorRGBA.White);
        label.setText(text);
        label.setLocalTranslation(x, y, 0);
        return label;
    }

    public void remove() {
        guiNode.detachChild(background);
        guiNode.detachChild(titleText);
        guiNode.detachChild(selectedText);
        guiNode.detachChild(saveText);
        guiNode.detachChild(clearText);
        guiNode.detachChild(rotateText);
        guiNode.detachChild(backText);
        for (BitmapText text : paletteText.values()) guiNode.detachChild(text);
        for (BitmapText[] row : gridText) {
            for (BitmapText text : row) guiNode.detachChild(text);
        }
        app.getInputManager().removeRawInputListener(inputListener);
        app.getInputManager().setCursorVisible(false);
        app.getFlyByCamera().setEnabled(true);
    }
}
