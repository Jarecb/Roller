package com.jarec.park;

import com.jarec.park.io.ParkLoader;
import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.math.FastMath;

public class ParkModel extends Node {

    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(ParkModel.class);

    public static Node getParkModel(String tileManifest, AssetManager assetManager) {
        LOG.debug("Building park model for tileManifest={}", tileManifest);

        var manifest = ParkLoader.load(tileManifest);
        if (manifest == null) {
            LOG.error("Unable to load Park Manifest");
            return null;
        }

        var parkNode = new Node();
        populateParkNode(parkNode, manifest, assetManager);

        return parkNode;
    }

    private static void populateParkNode(Node parkNode, com.jarec.park.TileData[][][] manifest, AssetManager assetManager) {
        for (int x = 0; x < manifest.length; x++) {
            for (int y = 0; y < manifest[x].length; y++) {
                for (int z = 0; z < manifest[x][y].length; z++) {
                    com.jarec.park.TileData tile = manifest[x][y][z];
                    if (tile != null) {
                        processTile(parkNode, tile, x, y, z, assetManager);
                    }
                }
            }
        }
    }

    private static void processTile(Node parkNode, com.jarec.park.TileData tile, int x, int y, int z, AssetManager assetManager) {
        String tileID = tile.getId();
        ROTATION rotation = tile.getRot();

        LOG.debug("Park Model: x={}, y={}, z={} contains tile ID={}, rot={}", x, y, z, tileID, rotation);
        LOG.info("Loading model for tile ID={}", tileID);

        Spatial model = assetManager.loadModel("Models/tiles/" + tileID + ".j3o");

        if (model == null) {
            LOG.warn("Unable to load model for tile ID={}", tileID);
            return;
        }

        Node modelNode = new Node(x + "/" + y + "/" + z);
        modelNode.setLocalTranslation(x * 3f, y * 0.4f, z * 3f);
        float angle = switch (rotation == null ? ROTATION.N : rotation) {
            case N -> 0f;
            case E -> FastMath.HALF_PI;
            case S -> FastMath.PI;
            case W -> -FastMath.HALF_PI;
        };
        modelNode.setLocalRotation(
                new com.jme3.math.Quaternion().fromAngleAxis(
                        angle, com.jme3.math.Vector3f.UNIT_Y));
        modelNode.attachChild(model);

        LOG.info("Applying rotation {} to tile ID={}", rotation, tileID);
        parkNode.attachChild(modelNode);

        LOG.info("Attached tile ID={} to park model at position {}/{}/{}", tileID, x, y, z);
    }
}