package com.jarec.park;

import com.jarec.park.io.ParkLoader;
import com.jme3.scene.Node;

public class ParkModel extends Node {

    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(ParkModel.class);

    public static Node getParkModel(String tileManifest) {
        LOG.debug("Building park model for tileManifest={}", tileManifest);

        // Assumes ParkLoader.load is updated to return a 3D array of TileData objects: TileData[][][]
        var manifest = ParkLoader.load(tileManifest);
        if (manifest == null) {
            LOG.error("Unable to load Park Manifest");
            return null;
        }

        var parkNode = new Node();

        for (int x = 0; x < manifest.length; x++) {
            for (int y = 0; y < manifest[x].length; y++) {
                for (int z = 0; z < manifest[x][y].length; z++) {
                    com.jarec.park.TileData tile = manifest[x][y][z];

                    if (tile == null) {
                        continue;
                    }

                    String tileID = tile.getId();
                    ROTATION rotation = tile.getRot();

                    LOG.debug("Park Model: x={}, y={}, z={} contains tile ID={}, rot={}", x, y, z, tileID, rotation);

                    var tileNode = new Node();
                    // TODO: Load your geometry using tileID
                    // TODO: Apply spatial rotation to tileNode using rotation ("N", "S", "E", "W")

                    // parkNode.attachChild(tileNode);
                }
            }
        }
        return parkNode;
    }
}