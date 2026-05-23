package com.jarec.park.io;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.jarec.park.TileData;

public class ParkLoader {
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(ParkLoader.class);

    private static final Gson GSON = new Gson();

    private ParkLoader() {
    }

    /**
     * Parses a JSON string representation of a 3D grid into a String[][][] array.
     *
     * @param tileManifest The JSON manifest string to pass down.
     * @return A 3D String array representation, or null if parsing fails or input is invalid.
     */
    public static TileData[][][] load(String tileManifest) {
        if (tileManifest == null || tileManifest.isBlank()) {
            LOG.error("tileManifest is null or empty");
            return null;
        }

        try {
            // Gson handles mapping nested JSON arrays directly to multi-dimensional Java arrays
            return GSON.fromJson(tileManifest, TileData[][][].class);
        } catch (JsonSyntaxException e) {
            LOG.error(e.getMessage());
            return null;
        }
    }
}
