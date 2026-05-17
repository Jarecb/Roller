package com.jarec.roller.game.objects;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Sphere;
import com.jarec.roller.game.GameProperties;

public class Ball {

    private final AssetManager assetManager;
    private final float ballSize;

    public Ball(AssetManager assetManager) {
        this.assetManager = assetManager;
        this.ballSize = GameProperties.getFloat("geometry.ball.size", 1f);
    }

    public Ball(AssetManager assetManager, float ballSize) {
        this.assetManager = assetManager;
        this.ballSize = ballSize;
    }

    public Geometry getGeom() {
        Sphere b = new Sphere(32, 32, ballSize);
        Geometry geom = new Geometry("Ball", b);

        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", ColorRGBA.Yellow);
        geom.setMaterial(mat);

        return geom;
    }
}