package com.jarec.roller.game.app;

import com.jarec.roller.game.objects.Ball;
import com.jme3.asset.AssetManager;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Level {
    private final AssetManager assetManager;
    private final Node rootNode;

    public Level(int level, AssetManager assetManager, Node rootNode) {
        this.assetManager = assetManager;
        this.rootNode = rootNode;

        // Try to read levels.json from resources and construct balls defined for this level
        try {
            String json = readResource("levels.json");
            if (json != null) {
                String levelObj = findLevelObject(json, level);
                if (levelObj != null) {
                    String ballsArray = findFieldArray(levelObj, "balls");
                    if (ballsArray != null) {
                        java.util.List<BallSpec> specs = parseBalls(ballsArray);
                        for (BallSpec s : specs) {
                            Geometry geom = new Ball(assetManager, s.size).getGeom();
                            geom.setLocalTranslation(s.x, s.y, s.z);
                            geom.setName(s.id != null ? s.id : "ball");
                            rootNode.attachChild(geom);
                        }
                        System.out.println("Loaded level " + level + " with " + specs.size() + " balls");
                        return; // done
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Failed to load level data: " + e.getMessage());
        }

        // Fallback: single default ball
        System.out.println("Using default level with one ball");
        Geometry ball = new Ball(assetManager).getGeom();
        rootNode.attachChild(ball);
    }

    private static String readResource(String name) {
        try (InputStream in = Level.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) return null;
            try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) {
                    sb.append(line).append('\n');
                }
                return sb.toString();
            }
        } catch (IOException e) {
            return null;
        }
    }

    private static String findLevelObject(String json, int level) {
        Pattern p = Pattern.compile("\"level\"\\s*:\\s*" + level);
        Matcher m = p.matcher(json);
        if (m.find()) {
            int pos = m.start();
            // find opening brace for the enclosing object
            int objStart = json.lastIndexOf('{', pos);
            if (objStart < 0) return null;
            int objEnd = findMatchingBracket(json, objStart, '{', '}');
            if (objEnd > objStart) return json.substring(objStart, objEnd + 1);
        }
        return null;
    }

    private static String findFieldArray(String objJson, String field) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\\[", Pattern.MULTILINE);
        Matcher m = p.matcher(objJson);
        if (m.find()) {
            int start = m.end() - 1; // position of '['
            int end = findMatchingBracket(objJson, start, '[', ']');
            if (end > start) return objJson.substring(start, end + 1);
        }
        return null;
    }

    private static int findMatchingBracket(String s, int start, char open, char close) {
        int depth = 0;
        for (int i = start; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == open) depth++;
            else if (c == close) {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }

    private static java.util.List<BallSpec> parseBalls(String ballsJson) {
        java.util.List<BallSpec> out = new java.util.ArrayList<>();
        // Find each object in the array
        int idx = 0;
        while (idx < ballsJson.length()) {
            int objStart = ballsJson.indexOf('{', idx);
            if (objStart < 0) break;
            int objEnd = findMatchingBracket(ballsJson, objStart, '{', '}');
            if (objEnd < 0) break;
            String obj = ballsJson.substring(objStart, objEnd + 1);

            BallSpec s = new BallSpec();
            s.id = findStringField(obj, "id");
            s.size = findFloatField(obj, "size", 1f);
            s.x = findFloatField(obj, "x", 0f);
            s.y = findFloatField(obj, "y", 0f);
            s.z = findFloatField(obj, "z", 0f);

            out.add(s);
            idx = objEnd + 1;
        }
        return out;
    }

    private static String findStringField(String json, String field) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\"(.*?)\"", Pattern.DOTALL);
        Matcher m = p.matcher(json);
        if (m.find()) return m.group(1);
        return null;
    }

    private static float findFloatField(String json, String field, float def) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*([-+]?[0-9]*\\.?[0-9]+)", Pattern.DOTALL);
        Matcher m = p.matcher(json);
        if (m.find()) {
            try {
                return Float.parseFloat(m.group(1));
            } catch (NumberFormatException e) {
                return def;
            }
        }
        return def;
    }

    private static class BallSpec {
        String id;
        float size;
        float x, y, z;
    }
}
