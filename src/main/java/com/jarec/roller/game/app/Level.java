package com.jarec.roller.game.app;

import com.jarec.roller.game.objects.Ball;
import com.jme3.asset.AssetManager;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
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

        // Try to read levels.json from resources and construct elements defined for this level
        try {
            String json = readResource("levels.json");
            if (json != null) {
                String levelObj = findLevelObject(json, level);
                if (levelObj != null) {

                    // --- 1. PARSE SCENE LIGHTING ---
                    // Handle Ambient Light
                    float[] ambientColorArr = findFloatArrayField(levelObj, "ambient", null);
                    if (ambientColorArr != null && ambientColorArr.length >= 4) {
                        AmbientLight al = new AmbientLight();
                        al.setColor(new ColorRGBA(ambientColorArr[0], ambientColorArr[1], ambientColorArr[2], ambientColorArr[3]));
                        rootNode.addLight(al);
                    }

                    // Handle Directional Lights Array
                    String dirLightsArray = findFieldArray(levelObj, "directionalLights");
                    if (dirLightsArray != null) {
                        java.util.List<LightSpec> lightSpecs = parseDirectionalLights(dirLightsArray);
                        for (LightSpec ls : lightSpecs) {
                            DirectionalLight dl = new DirectionalLight();
                            dl.setDirection(new Vector3f(ls.direction[0], ls.direction[1], ls.direction[2]).normalizeLocal());
                            dl.setColor(new ColorRGBA(ls.color[0], ls.color[1], ls.color[2], ls.color[3]));
                            rootNode.addLight(dl);
                        }
                    }

                    // --- 2. PARSE BALLS GEOMETRIES ---
                    String ballsArray = findFieldArray(levelObj, "balls");
                    if (ballsArray != null) {
                        java.util.List<BallSpec> specs = parseBalls(ballsArray);
                        for (BallSpec s : specs) {
                            Geometry geom = new Ball(assetManager, s.size).getGeom();
                            geom.setLocalTranslation(s.x, s.y, s.z);
                            geom.setName(s.id != null ? s.id : "ball");

                            // If material info present in spec, construct a Lighting material and apply
                            if (s.hasMaterial) {
                                Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
                                mat.setBoolean("UseMaterialColors", s.useMaterialColors);
                                if (s.ambient != null && s.ambient.length >= 4) {
                                    mat.setColor("Ambient", new ColorRGBA(s.ambient[0], s.ambient[1], s.ambient[2], s.ambient[3]));
                                }
                                if (s.diffuse != null && s.diffuse.length >= 4) {
                                    mat.setColor("Diffuse", new ColorRGBA(s.diffuse[0], s.diffuse[1], s.diffuse[2], s.diffuse[3]));
                                }
                                if (s.specular != null && s.specular.length >= 4) {
                                    mat.setColor("Specular", new ColorRGBA(s.specular[0], s.specular[1], s.specular[2], s.specular[3]));
                                }
                                mat.setFloat("Shininess", s.shininess);

                                geom.setMaterial(mat);
                            }

                            rootNode.attachChild(geom);
                        }
                        System.out.println("Loaded level " + level + " with " + specs.size() + " balls and light assets applied.");
                        return; // done successfully
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Failed to load level data: " + e.getMessage());
            e.printStackTrace();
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

            String startObj = findFieldObject(obj, "start");
            if (startObj != null) {
                s.x = findFloatField(startObj, "x", 0f);
                s.y = findFloatField(startObj, "y", 0f);
                s.z = findFloatField(startObj, "z", 0f);
            } else {
                s.x = findFloatField(obj, "x", 0f);
                s.y = findFloatField(obj, "y", 0f);
                s.z = findFloatField(obj, "z", 0f);
            }

            String matObj = findFieldObject(obj, "material");
            if (matObj != null) {
                s.hasMaterial = true;
                s.useMaterialColors = findBooleanField(matObj, "UseMaterialColors", true);
                s.ambient = findFloatArrayField(matObj, "Ambient", new float[]{0.2f,0.2f,0.2f,1.0f});
                s.diffuse = findFloatArrayField(matObj, "Diffuse", new float[]{0.4f,0.4f,0.4f,1.0f});
                s.specular = findFloatArrayField(matObj, "Specular", new float[]{1.0f,1.0f,1.0f,1.0f});
                s.shininess = findFloatField(matObj, "Shininess", 64f);
            }

            out.add(s);
            idx = objEnd + 1;
        }
        return out;
    }

    private static java.util.List<LightSpec> parseDirectionalLights(String lightsJson) {
        java.util.List<LightSpec> out = new java.util.ArrayList<>();
        int idx = 0;
        while (idx < lightsJson.length()) {
            int objStart = lightsJson.indexOf('{', idx);
            if (objStart < 0) break;
            int objEnd = findMatchingBracket(lightsJson, objStart, '{', '}');
            if (objEnd < 0) break;
            String obj = lightsJson.substring(objStart, objEnd + 1);

            LightSpec ls = new LightSpec();
            ls.direction = findFloatArrayField(obj, "direction", new float[]{-1f, -1f, -1f});
            ls.color = findFloatArrayField(obj, "color", new float[]{1f, 1f, 1f, 1f});

            out.add(ls);
            idx = objEnd + 1;
        }
        return out;
    }

    private static String findFieldObject(String objJson, String field) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\\{", Pattern.MULTILINE);
        Matcher m = p.matcher(objJson);
        if (m.find()) {
            int start = m.end() - 1;
            int end = findMatchingBracket(objJson, start, '{', '}');
            if (end > start) return objJson.substring(start, end + 1);
        }
        return null;
    }

    private static String findStringField(String json, String field) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\"(.*?)\"", Pattern.DOTALL);
        Matcher m = p.matcher(json);
        if (m.find()) return m.group(1);
        return null;
    }

    private static boolean findBooleanField(String json, String field, boolean def) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(json);
        if (m.find()) return Boolean.parseBoolean(m.group(1));
        return def;
    }

    private static float[] findFloatArrayField(String json, String field, float[] def) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\\[(.*?)\\]", Pattern.DOTALL);
        Matcher m = p.matcher(json);
        if (m.find()) {
            String body = m.group(1).trim();
            if (body.isEmpty()) return new float[0];
            String[] parts = body.split(",");
            float[] out = new float[parts.length];
            for (int i = 0; i < parts.length; i++) {
                try {
                    out[i] = Float.parseFloat(parts[i].trim());
                } catch (NumberFormatException e) {
                    out[i] = 0f;
                }
            }
            return out;
        }
        return def;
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
        boolean hasMaterial = false;
        boolean useMaterialColors = true;
        float[] ambient;
        float[] diffuse;
        float[] specular;
        float shininess = 64f;
    }

    private static class LightSpec {
        float[] direction;
        float[] color;
    }
}