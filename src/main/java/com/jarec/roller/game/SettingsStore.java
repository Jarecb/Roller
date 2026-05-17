package com.jarec.roller.game;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

public final class SettingsStore {
    private static final File FILE = new File(System.getProperty("user.home"), ".roller_settings.properties");
    private static final Properties props = new Properties();
    private static volatile boolean fullscreen = false;
    private static volatile int startLevel = 2;

    private static final String FULL_SCREEN = "fullscreen";
    private static final String START_LEVEL = "startLevel";

    static {
        load();
    }

    private SettingsStore() {}

    private static void load() {
        if (FILE.exists()) {
            try (InputStream in = new FileInputStream(FILE)) {
                props.load(in);
                fullscreen = Boolean.parseBoolean(props.getProperty(FULL_SCREEN, "false"));
                parseStartLevel(props.getProperty(START_LEVEL, "2"));
            } catch (IOException _) {
                // ignore and use defaults
            }
        } else {
            // defaults, allow system properties to override
            fullscreen = Boolean.parseBoolean(System.getProperty("roller.fullscreen", "false"));
            try {
                startLevel = Integer.parseInt(System.getProperty("roller.startLevel", "2"));
            } catch (NumberFormatException _) {
                startLevel = 2;
            }
        }
    }

    private static void parseStartLevel(String value) {
        try {
            startLevel = Integer.parseInt(value);
        } catch (NumberFormatException _) {
            startLevel = 2;
        }
    }

    public static synchronized void save() {
        try (OutputStream out = new FileOutputStream(FILE)) {
            props.setProperty(FULL_SCREEN, Boolean.toString(fullscreen));
            props.setProperty(START_LEVEL, Integer.toString(startLevel));
            props.store(out, "Roller settings");
        } catch (IOException _) {
            // ignore
        }
    }

    public static synchronized boolean getFullScreen() { return fullscreen; }
    public static synchronized int getStartLevel() { return startLevel; }
    public static synchronized void setFullScreen(boolean f) { fullscreen = f; props.setProperty(FULL_SCREEN, Boolean.toString(f)); }
    public static synchronized void setStartLevel(int lvl) { startLevel = lvl; props.setProperty(START_LEVEL, Integer.toString(lvl)); }
}