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
import java.util.function.Function;

/**
 * Game properties loader with YAML support.
 * - Loads src/main/resources/game.yml if present (simple inline YAML parser for basic key/value and nested maps).
 * - Falls back to game.properties when YAML is not present.
 */
public final class GameProperties {
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(GameProperties.class);

    private static final Map<String, String> props = new HashMap<>();

    static {
        // Load YAML config (game.yml). If absent, defaults will be used.
        try (InputStream in = GameProperties.class.getClassLoader().getResourceAsStream("game.yml")) {
            if (in != null) {
                loadYaml(in);
                LOG.info("Loaded game.yml configuration");
            }
        } catch (Exception _) {
            LOG.info("game.yml not found or failed to load, falling back to defaults");
        }
    }

    private GameProperties() {}

    private static void loadYaml(InputStream in) throws IOException {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            List<String> prefixes = new ArrayList<>();
            while ((line = r.readLine()) != null) {
                parseLine(line, prefixes);
            }
        }
    }

    private static void parseLine(String line, List<String> prefixes) {
        String normalized = line.replace('\t', ' ');
        int leadingSpaces = countLeadingSpaces(normalized);
        String content = normalized.substring(leadingSpaces);

        if (content.isEmpty() || content.startsWith("#")) {
            return;
        }

        int level = Math.max(0, leadingSpaces / 2);

        if (isBlockKey(content)) {
            updatePrefixes(prefixes, content.substring(0, content.length() - 1).trim(), level);
            return;
        }

        parseKeyValue(content, prefixes, level);
    }

    private static int countLeadingSpaces(String str) {
        int count = 0;
        while (count < str.length() && str.charAt(count) == ' ') {
            count++;
        }
        return count;
    }

    private static boolean isBlockKey(String content) {
        return content.endsWith(":") && content.indexOf(':') == content.length() - 1;
    }

    private static void updatePrefixes(List<String> prefixes, String key, int level) {
        while (prefixes.size() <= level) {
            prefixes.add(null);
        }
        prefixes.set(level, key);
        for (int i = level + 1; i < prefixes.size(); i++) {
            prefixes.set(i, null);
        }
    }

    private static void parseKeyValue(String content, List<String> prefixes, int level) {
        int colonIndex = content.indexOf(':');
        if (colonIndex < 0) {
            return;
        }

        String key = content.substring(0, colonIndex).trim();
        if (key.isEmpty()) {
            return;
        }

        String value = stripQuotes(content.substring(colonIndex + 1).trim());
        String fullKey = buildFullKey(prefixes, level, key);
        props.put(fullKey, value);
    }

    private static String stripQuotes(String value) {
        if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

    private static String buildFullKey(List<String> prefixes, int level, String key) {
        StringBuilder full = new StringBuilder();
        for (int i = 0; i < level; i++) {
            String prefix = i < prefixes.size() ? prefixes.get(i) : null;
            if (prefix != null && !prefix.isEmpty()) {
                if (!full.isEmpty()) {
                    full.append('.');
                }
                full.append(prefix);
            }
        }
        if (!full.isEmpty()) {
            full.append('.');
        }
        full.append(key);
        return full.toString();
    }

    public static String get(String key, String defaultValue) {
        String v = props.get(key);
        return v != null ? v : defaultValue;
    }

    private static <T> T parseOrDefault(String key, T defaultValue, Function<String, T> parser) {
        String v = get(key, null);
        if (v == null) {
            return defaultValue;
        }
        try {
            return parser.apply(v.trim());
        } catch (Exception _) {
            return defaultValue;
        }
    }

    public static int getInt(String key, int defaultValue) {
        return parseOrDefault(key, defaultValue, Integer::parseInt);
    }

    public static float getFloat(String key, float defaultValue) {
        return parseOrDefault(key, defaultValue, Float::parseFloat);
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return parseOrDefault(key, defaultValue, Boolean::parseBoolean);
    }
}