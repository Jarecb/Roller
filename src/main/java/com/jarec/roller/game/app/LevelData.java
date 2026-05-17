package com.jarec.roller.game.app;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class LevelData {

    private LevelData(){}

    public static String readResource(String name) {
        try (InputStream in = LevelData.class.getClassLoader().getResourceAsStream(name)) {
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

    public static String findLevelObject(String json, int level) {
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

    public static String findFieldArray(String objJson, String field) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\\[", Pattern.MULTILINE);
        Matcher m = p.matcher(objJson);
        if (m.find()) {
            int start = m.end() - 1; // position of '['
            int end = findMatchingBracket(objJson, start, '[', ']');
            if (end > start) return objJson.substring(start, end + 1);
        }
        return null;
    }

    public static int findMatchingBracket(String s, int start, char open, char close) {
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

    public static java.util.List<BallSpec> parseBalls(String ballsJson) {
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

    public static java.util.List<LightSpec> parseDirectionalLights(String lightsJson) {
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

    public static String findFieldObject(String objJson, String field) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\\{", Pattern.MULTILINE);
        Matcher m = p.matcher(objJson);
        if (m.find()) {
            int start = m.end() - 1;
            int end = findMatchingBracket(objJson, start, '{', '}');
            if (end > start) return objJson.substring(start, end + 1);
        }
        return null;
    }

    public static String findStringField(String json, String field) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*\"(.*?)\"", Pattern.DOTALL);
        Matcher m = p.matcher(json);
        if (m.find()) return m.group(1);
        return null;
    }

    public static boolean findBooleanField(String json, String field, boolean def) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(field) + "\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);
        Matcher m = p.matcher(json);
        if (m.find()) return Boolean.parseBoolean(m.group(1));
        return def;
    }

    public static float[] findFloatArrayField(String json, String field, float[] def) {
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

    public static float findFloatField(String json, String field, float def) {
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

    static class BallSpec {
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

    static class LightSpec {
        float[] direction;
        float[] color;
    }
}