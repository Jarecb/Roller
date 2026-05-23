package com.jarec.park;

import com.jarec.park.io.ParkLoader;
import com.jme3.scene.Node;

public class ParkModel extends Node {

    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(ParkModel.class);

    public static Node getParkModel(String tileManifest) {
        LOG.debug("Building park model for tileManifest={}", tileManifest);
        var manifest = ParkLoader.load(tileManifest);
        if(manifest == null) {
            LOG.error("Unable to load Park Manifest");
            return null;
        }
        for (int x = 0; x < manifest.length; x++) {
            for(int y = 0; y < manifest[x].length; y++) {
                for(int z = 0; z < manifest[x][y].length; z++) {
                    var tileID = manifest[x][y][z];
                    LOG.debug("Park Model: x={}, y={}, z={} contains tile ID={}", x, y, z, tileID);
                }
            }
        }
        return null;
    }
}