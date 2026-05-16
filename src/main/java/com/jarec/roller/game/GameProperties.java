package com.jarec.roller.game;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

/**
 * Game properties loader with YAML support.
 *
 * - Loads src/main/resources/game.yml if present (simple inline YAML parser for basic key/value and nested maps).
 * - Falls back to game.properties when YAML is not present.
 */
public final class GameProperties {

    private static final Map<String, String> props = new HashMap<>();

    static {
        // Load YAML config (game.yml). If absent, defaults will be used.
        try (InputStream in = GameProperties.class.getClassLoader().getResourceAsStream("game.yml")) {
            if (in != null) {
                loadYaml(in);
            }
        } catch (Exception e) {
            // ignore - defaults will be used
        }
    }

    private GameProperties() {}

    private static void loadYaml(InputStream in) throws IOException {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            List<String> prefixes = new ArrayList<>();
            while ((line = r.readLine()) != null) {
                // replace tabs with two spaces to normalize indentation
                String normalized = line.replace('\t', ' ');
                int leading = 0;
                while (leading < normalized.length() && normalized.charAt(leading) == ' ') leading++;
                String s = normalized.substring(leading);
                if (s.isEmpty() || s.startsWith("#")) continue;

                int level = Math.max(0, leading / 2);

                if (s.endsWith(":") && s.indexOf(':') == s.length() - 1) {
                    String key = s.substring(0, s.length() - 1).trim();
                    // ensure prefixes size
                    while (prefixes.size() <= level) prefixes.add(null);
                    prefixes.set(level, key);
                    // clear deeper levels
                    for (int i = level + 1; i < prefixes.size(); i++) prefixes.set(i, null);
                    continue;
                }

                int colon = s.indexOf(':');
                if (colon < 0) continue;
                String key = s.substring(0, colon).trim();
                String value = s.substring(colon + 1).trim();
                if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }

                StringBuilder full = new StringBuilder();
                for (int i = 0; i < level; i++) {
                    String p = i < prefixes.size() ? prefixes.get(i) : null;
                    if (p != null && !p.isEmpty()) {
                        if (full.length() > 0) full.append('.');
                        full.append(p);
                    }
                }
                if (!key.isEmpty()) {
                    if (full.length() > 0) full.append('.');
                    full.append(key);
                }
                props.put(full.toString(), value);
            }
        }
    }

    public static String get(String key, String defaultValue) {
        String v = props.get(key);
        return v != null ? v : defaultValue;
    }

    public static int getInt(String key, int defaultValue) {
        String v = get(key, null);
        if (v == null) return defaultValue;
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static float getFloat(String key, float defaultValue) {
        String v = get(key, null);
        if (v == null) return defaultValue;
        try {
            return Float.parseFloat(v.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String v = get(key, null);
        if (v == null) return defaultValue;
        return Boolean.parseBoolean(v.trim());
    }
}
