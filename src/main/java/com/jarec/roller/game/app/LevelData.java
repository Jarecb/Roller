package com.jarec.roller.game.app;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

class LevelData {

    private LevelData() {}

    /**
     * Reads a resource file from the classpath and returns its content as a String.
     */
    public static String readResource(String name) {
        try (InputStream in = LevelData.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) return null;
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException _) {
            return null;
        }
    }

    /**
     * Finds and returns a specific level object within a top-level JSON array/object.
     */
    public static String findLevelObject(String json, int level) {
        try {
            // Assumes the root structure contains an array of levels or is a container wrapper
            JSONArray levels = new JSONArray(json);
            for (int i = 0; i < levels.length(); i++) {
                JSONObject lvlObj = levels.getJSONObject(i);
                if (lvlObj.optInt("level", -1) == level) {
                    return lvlObj.toString();
                }
            }
        } catch (Exception _) {
            // Fallback strategy if root is a single object wrapper instead of a raw array
            try {
                JSONObject root = new JSONObject(json);
                if (root.optInt("level", -1) == level) {
                    return root.toString();
                }
            } catch (Exception _) {
                // Does nothing
            }
        }
        return null;
    }

    /**
     * Parses a JSON Array string into a list of BallSpec instances.
     */
    public static List<BallSpec> parseBalls(String ballsJson) {
        List<BallSpec> out = new ArrayList<>();
        if (ballsJson == null) return out;

        try {
            JSONArray array = new JSONArray(ballsJson);
            for (int i = 0; i < array.length(); i++) {
                out.add(BallSpec.fromJson(array.getJSONObject(i)));
            }
        } catch (Exception _) {
            // Does nothing
        }

        return out;
    }

    /**
     * Parses a JSON Array string into a list of LightSpec instances.
     */
    public static List<LightSpec> parseDirectionalLights(String lightsJson) {
        List<LightSpec> out = new ArrayList<>();
        if (lightsJson == null) return out;

        try {
            JSONArray array = new JSONArray(lightsJson);
            for (int i = 0; i < array.length(); i++) {
                out.add(LightSpec.fromJson(array.getJSONObject(i)));
            }
        } catch (Exception _) {
            // Does nothing
        }

        return out;
    }

    // Helper utilities to parse JSON array variants into primitive float arrays safely
    private static float[] toFloatArray(JSONArray array) {
        if (array == null) return new float[0];
        float[] res = new float[array.length()];
        for (int i = 0; i < array.length(); i++) {
            res[i] = array.optFloat(i, 0f);
        }
        return res;
    }

    static class BallSpec {
        String id;
        float size;
        float x;
        float y;
        float z;
        boolean hasMaterial = false;
        boolean useMaterialColors = true;
        float[] ambient;
        float[] diffuse;
        float[] specular;
        float shininess = 64f;

        public static BallSpec fromJson(JSONObject obj) {
            BallSpec s = new BallSpec();
            s.id = obj.optString("id", null);
            s.size = obj.optFloat("size", 1f);

            // Coalesce position fields from nested 'start' object, fallback to direct root fields
            JSONObject startObj = obj.optJSONObject("start");
            JSONObject posSource = (startObj != null) ? startObj : obj;
            s.x = posSource.optFloat("x", 0f);
            s.y = posSource.optFloat("y", 0f);
            s.z = posSource.optFloat("z", 0f);

            JSONObject matObj = obj.optJSONObject("material");
            if (matObj != null) {
                s.hasMaterial = true;
                s.useMaterialColors = matObj.optBoolean("UseMaterialColors", true);
                s.ambient = toFloatArray(matObj.optJSONArray("Ambient"));
                s.diffuse = toFloatArray(matObj.optJSONArray("Diffuse"));
                s.specular = toFloatArray(matObj.optJSONArray("Specular"));

                if (s.ambient.length == 0) s.ambient = new float[]{0.2f, 0.2f, 0.2f, 1.0f};
                if (s.diffuse.length == 0) s.diffuse = new float[]{0.4f, 0.4f, 0.4f, 1.0f};
                if (s.specular.length == 0) s.specular = new float[]{1.0f, 1.0f, 1.0f, 1.0f};

                s.shininess = matObj.optFloat("Shininess", 64f);
            }
            return s;
        }
    }

    static class LightSpec {
        float[] direction;
        float[] color;

        public static LightSpec fromJson(JSONObject obj) {
            LightSpec ls = new LightSpec();
            ls.direction = toFloatArray(obj.optJSONArray("direction"));
            ls.color = toFloatArray(obj.optJSONArray("color"));

            if (ls.direction.length == 0) ls.direction = new float[]{-1f, -1f, -1f};
            if (ls.color.length == 0) ls.color = new float[]{1f, 1f, 1f, 1f};

            return ls;
        }
    }
}