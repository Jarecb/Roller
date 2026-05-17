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

    static {
        load();
    }

    private SettingsStore() {}

    private static void load() {
        if (FILE.exists()) {
            try (InputStream in = new FileInputStream(FILE)) {
                props.load(in);
                fullscreen = Boolean.parseBoolean(props.getProperty("fullscreen", "false"));
                try {
                    startLevel = Integer.parseInt(props.getProperty("startLevel", "2"));
                } catch (NumberFormatException e) {
                    startLevel = 2;
                }
            } catch (IOException e) {
                // ignore and use defaults
            }
        } else {
            // defaults, allow system properties to override
            fullscreen = Boolean.parseBoolean(System.getProperty("roller.fullscreen", "false"));
            try {
                startLevel = Integer.parseInt(System.getProperty("roller.startLevel", "2"));
            } catch (NumberFormatException e) {
                startLevel = 2;
            }
        }
    }

    public static synchronized void save() {
        try (OutputStream out = new FileOutputStream(FILE)) {
            props.setProperty("fullscreen", Boolean.toString(fullscreen));
            props.setProperty("startLevel", Integer.toString(startLevel));
            props.store(out, "Roller settings");
        } catch (IOException e) {
            // ignore
        }
    }

    public static boolean isFullscreen() { return fullscreen; }
    public static int getStartLevel() { return startLevel; }
    public static synchronized void setFullscreen(boolean f) { fullscreen = f; props.setProperty("fullscreen", Boolean.toString(f)); }
    public static synchronized void setStartLevel(int lvl) { startLevel = lvl; props.setProperty("startLevel", Integer.toString(lvl)); }
}