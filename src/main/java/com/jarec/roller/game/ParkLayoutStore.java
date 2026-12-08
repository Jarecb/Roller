package com.jarec.roller.game;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ParkLayoutStore {
    private static final Logger LOG = LoggerFactory.getLogger(ParkLayoutStore.class);
    private static final File FILE = new File(
            System.getProperty("user.home"), ".roller_custom_park.json");

    private ParkLayoutStore() {
    }

    public static synchronized boolean save(List<TilePlacement> tiles) {
        return save(FILE.toPath(), tiles);
    }

    static synchronized boolean save(Path path, List<TilePlacement> tiles) {
        JSONArray json = new JSONArray();
        for (TilePlacement tile : tiles) {
            JSONObject item = new JSONObject();
            item.put("x", tile.x());
            item.put("z", tile.z());
            item.put("id", tile.id());
            item.put("rotation", tile.rotation());
            item.put("friction", tile.friction());
            json.put(item);
        }

        try {
            Files.writeString(path, json.toString(2), StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            LOG.error("Unable to save custom park layout to {}", path, e);
            return false;
        }
    }

    public static synchronized List<TilePlacement> load() {
        return load(FILE.toPath());
    }

    static synchronized List<TilePlacement> load(Path path) {
        List<TilePlacement> tiles = new ArrayList<>();
        if (!Files.exists(path)) {
            return tiles;
        }

        try {
            String json = Files.readString(path, StandardCharsets.UTF_8);
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                String id = item.optString("id", "flat");
                float friction = (float) item.optDouble("friction", "sticky".equals(id) ? 0.95 : 0.4);
                tiles.add(new TilePlacement(
                        item.optInt("x"),
                        item.optInt("z"),
                        id,
                        item.optString("rotation", "N"),
                        friction));
            }
        } catch (Exception e) {
            LOG.error("Unable to load custom park layout from {}", path, e);
            return new ArrayList<>();
        }
        return tiles;
    }

    public record TilePlacement(int x, int z, String id, String rotation, float friction) {
    }
}
