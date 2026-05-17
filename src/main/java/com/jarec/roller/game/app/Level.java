package com.jarec.roller.game.app;

import com.jarec.roller.game.objects.Ball;
import com.jme3.asset.AssetManager;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.material.RenderState.FaceCullMode;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.texture.Texture;
import com.jme3.util.SkyFactory;

class Level {
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(Level.class);

    public Level(int level, AssetManager assetManager, Node rootNode) {

        // Try to read levels.json from resources and construct elements defined for this level
        try {
            String json = LevelData.readResource("levels.json");
            if (json != null) {
                String levelObj = LevelData.findLevelObject(json, level);
                if (levelObj != null) {

                    // --- 1. PARSE 6-IMAGE SKYBOX ---
                    String skyboxObj = LevelData.findFieldObject(levelObj, "skybox");
                    if (skyboxObj != null) {
                        String right = LevelData.findStringField(skyboxObj, "right");
                        String left = LevelData.findStringField(skyboxObj, "left");
                        String back = LevelData.findStringField(skyboxObj, "back");
                        String front = LevelData.findStringField(skyboxObj, "front");
                        String top = LevelData.findStringField(skyboxObj, "top");
                        String bottom = LevelData.findStringField(skyboxObj, "bottom");

                        if (right != null && left != null && back != null && front != null && top != null && bottom != null) {
                            Texture texRight  = assetManager.loadTexture(right);
                            Texture texLeft   = assetManager.loadTexture(left);
                            Texture texBack   = assetManager.loadTexture(back);
                            Texture texFront  = assetManager.loadTexture(front);
                            Texture texTop    = assetManager.loadTexture(top);
                            Texture texBottom = assetManager.loadTexture(bottom);

                            Spatial sky = SkyFactory.createSky(assetManager, texRight, texLeft, texBack, texFront, texTop, texBottom);
                            rootNode.attachChild(sky);
                        }
                    }

                    // --- 2. PARSE SCENE LIGHTING ---
                    // Handle Ambient Light
                    float[] ambientColorArr = LevelData.findFloatArrayField(levelObj, "ambient", null);
                    if (ambientColorArr != null && ambientColorArr.length >= 4) {
                        AmbientLight al = new AmbientLight();
                        al.setColor(new ColorRGBA(ambientColorArr[0], ambientColorArr[1], ambientColorArr[2], ambientColorArr[3]));
                        rootNode.addLight(al);
                    }

                    // Handle Directional Lights Array
                    String dirLightsArray = LevelData.findFieldArray(levelObj, "directionalLights");
                    if (dirLightsArray != null) {
                        java.util.List<LevelData.LightSpec> lightSpecs = LevelData.parseDirectionalLights(dirLightsArray);
                        for (LevelData.LightSpec ls : lightSpecs) {
                            DirectionalLight dl = new DirectionalLight();
                            dl.setDirection(new Vector3f(ls.direction[0], ls.direction[1], ls.direction[2]).normalizeLocal());
                            dl.setColor(new ColorRGBA(ls.color[0], ls.color[1], ls.color[2], ls.color[3]));
                            rootNode.addLight(dl);
                        }
                    }

                    // --- 3. PARSE BALLS GEOMETRIES ---
                    String ballsArray = LevelData.findFieldArray(levelObj, "balls");
                    if (ballsArray != null) {
                        java.util.List<LevelData.BallSpec> specs = LevelData.parseBalls(ballsArray);
                        for (LevelData.BallSpec s : specs) {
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

                            // Wrap geometry inside the cartoon outline node assembly
                            Spatial outlinedBall = applyInvertedHullOutline(geom, assetManager, 0.04f);
                            rootNode.attachChild(outlinedBall);
                        }
                        LOG.info("Loaded level " + level + " with " + specs.size() + " cartoon-outlined balls and light assets applied.");
                        return; // done successfully
                    }
                }
            }
        } catch (Exception e) {
            LOG.info("Failed to load level data: " + e.getMessage());
            LOG.error("Failed to load level data", e);
        }

        // Fallback: single default ball
        LOG.info("Using default level with one ball");
        Geometry ball = new Ball(assetManager).getGeom();
        Spatial outlinedFallback = applyInvertedHullOutline(ball, assetManager, 0.04f);
        rootNode.attachChild(outlinedFallback);
    }

    /**
     * Generates a duplicate back-facing mesh layer to serve as a high-performance, hardware-agnostic outline.
     */
    private Spatial applyInvertedHullOutline(Geometry originalGeo, AssetManager assetManager, float outlineThickness) {
        Node container = new Node(originalGeo.getName() + "_ToonGroup");

        // Retain original positions onto the parent pivot node container
        container.setLocalTranslation(originalGeo.getLocalTranslation().clone());
        originalGeo.setLocalTranslation(Vector3f.ZERO);
        container.attachChild(originalGeo);

        // Make an independent geometry copy for the background outline frame
        Geometry outlineGeo = originalGeo.clone(false);
        outlineGeo.setName(originalGeo.getName() + "_Outline");
        outlineGeo.setLocalScale(1.0f + outlineThickness);

        // Create an unshaded flat color material
        Material outlineMat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        outlineMat.setColor("Color", ColorRGBA.Black);

        // Invert culling face structure so only external borders bleed outward
        outlineMat.getAdditionalRenderState().setFaceCullMode(FaceCullMode.Front);
        outlineGeo.setMaterial(outlineMat);

        container.attachChild(outlineGeo);
        return container;
    }
}