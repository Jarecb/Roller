package com.jarec.roller.game.app;

import com.jarec.roller.game.GameProperties;
import com.jarec.roller.game.ParkLayoutStore;
import com.jarec.roller.game.objects.Ball;
import com.jme3.asset.AssetManager;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.collision.shapes.BoxCollisionShape;
import com.jme3.bullet.collision.shapes.SphereCollisionShape;
import com.jme3.bullet.control.RigidBodyControl;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.material.RenderState.FaceCullMode;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Box;
import com.jme3.texture.Texture;
import com.jme3.util.SkyFactory;
import org.json.JSONArray;
import org.json.JSONObject;

class Level {
    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(Level.class);

    private static final float BALL_RESTITUTION = GameProperties.getFloat("physics.ballRestitution", 0.7f);
    private static final float BALL_FRICTION = GameProperties.getFloat("physics.ballFriction",  0.4f);
    private static final String MAT_UNSHADED = "Common/MatDefs/Misc/Unshaded.j3md";
    private static final String COLOR_PARAMETER = "Color";
    private static final float LINE_THICKNESS = GameProperties.getFloat("render.lineThickness", 0.04f);

    public Level(int level, AssetManager assetManager, Node rootNode, BulletAppState physicsState) {
        LOG.info("Attempting to load level {}", level);
        if (level == 99) {
            loadCustomLevel(assetManager, rootNode, physicsState);
            return;
        }
        try {
            String jsonStr = LevelData.readResource("levels.json");
            if (jsonStr == null) {
                LOG.warn("Configuration file 'levels.json' not found. Reverting to fallback level.");
                loadFallbackLevel(assetManager, rootNode, physicsState);
                return;
            }

            String levelJsonStr = LevelData.findLevelObject(jsonStr, level);
            if (levelJsonStr == null) {
                LOG.warn("Level {} configuration was not found in levels.json. Reverting to fallback level.", level);
                loadFallbackLevel(assetManager, rootNode, physicsState);
                return;
            }

            // Parse the specific level target into a single JSONObject
            JSONObject levelObj = new JSONObject(levelJsonStr);

            // Extract logic into clean, single-responsibility steps using structural JSON
            setupSkybox(levelObj, assetManager, rootNode);
            setupLights(levelObj, rootNode);
            boolean ballsLoaded = setupBalls(levelObj, assetManager, rootNode, physicsState);

            if (ballsLoaded) {
                LOG.info("Successfully loaded and initialized level {}.", level);
                return; // done successfully
            } else {
                LOG.warn("Level {} data structure parsing failed to parse 'balls' block. Reverting to fallback.", level);
            }

        } catch (Exception e) {
            LOG.error("Unexpected error encountered while loading level {}", level, e);
        }

        // Fallback execution if configurations fail or balls array is missing
        loadFallbackLevel(assetManager, rootNode, physicsState);
    }

    private void setupSkybox(JSONObject levelObj, AssetManager assetManager, Node rootNode) {
        JSONObject skyboxObj = levelObj.optJSONObject("skybox");
        if (skyboxObj == null) {
            LOG.debug("No skybox configuration defined for this level.");
            return;
        }

        String right = skyboxObj.optString("right", null);
        String left = skyboxObj.optString("left", null);
        String back = skyboxObj.optString("back", null);
        String front = skyboxObj.optString("front", null);
        String top = skyboxObj.optString("top", null);
        String bottom = skyboxObj.optString("bottom", null);

        if (right == null || left == null || back == null || front == null || top == null || bottom == null) {
            LOG.warn("Skybox mapping ignored: One or more texture paths are missing from the configuration.");
            return;
        }

        Texture texRight  = assetManager.loadTexture(right);
        Texture texLeft   = assetManager.loadTexture(left);
        Texture texBack   = assetManager.loadTexture(back);
        Texture texFront  = assetManager.loadTexture(front);
        Texture texTop    = assetManager.loadTexture(top);
        Texture texBottom = assetManager.loadTexture(bottom);

        Spatial sky = SkyFactory.createSky(assetManager, texRight, texLeft, texBack, texFront, texTop, texBottom);
        rootNode.attachChild(sky);
        LOG.debug("Skybox assets successfully loaded and attached to root node.");
    }

    private void setupLights(JSONObject levelObj, Node rootNode) {
        // Handle Ambient Light safely using JSON Arrays
        JSONArray ambientColorArr = levelObj.optJSONArray("ambient");
        if (ambientColorArr != null && ambientColorArr.length() >= 4) {
            AmbientLight al = new AmbientLight();
            al.setColor(new ColorRGBA(
                    ambientColorArr.getFloat(0),
                    ambientColorArr.getFloat(1),
                    ambientColorArr.getFloat(2),
                    ambientColorArr.getFloat(3)
            ));
            rootNode.addLight(al);
            LOG.debug("Ambient light profile applied.");
        } else if (ambientColorArr != null) {
            LOG.warn("Ambient light array provided but failed validation: Array length must be >= 4.");
        }

        // Handle Directional Lights Array using our updated LevelData parser
        JSONArray dirLightsArray = levelObj.optJSONArray("directionalLights");
        if (dirLightsArray != null) {
            java.util.List<LevelData.LightSpec> lightSpecs = LevelData.parseDirectionalLights(dirLightsArray.toString());
            for (LevelData.LightSpec ls : lightSpecs) {
                DirectionalLight dl = new DirectionalLight();
                dl.setDirection(new Vector3f(ls.direction[0], ls.direction[1], ls.direction[2]).normalizeLocal());
                dl.setColor(new ColorRGBA(ls.color[0], ls.color[1], ls.color[2], ls.color[3]));
                rootNode.addLight(dl);
            }
            LOG.debug("Configured {} directional lights.", lightSpecs.size());
        }
    }

    private boolean setupBalls(JSONObject levelObj, AssetManager assetManager, Node rootNode, BulletAppState physicsState) {
        JSONArray ballsArray = levelObj.optJSONArray("balls");
        if (ballsArray == null) {
            return false;
        }

        java.util.List<LevelData.BallSpec> specs = LevelData.parseBalls(ballsArray.toString());
        for (LevelData.BallSpec s : specs) {
            Geometry geom = new Ball(assetManager, s.size).getGeom();

            // Temporary layout mapping set via local bounds translation
            geom.setLocalTranslation(s.x, s.y, s.z);

            String ballName = s.id != null ? s.id : "ball";
            geom.setName(ballName);

            if (s.hasMaterial) {
                applyBallMaterial(geom, assetManager, s);
            }

            Spatial outlinedBall = applyInvertedHullOutline(geom, assetManager);

            // Attach physical properties to the structured compound toon container
            if (physicsState != null) {
                SphereCollisionShape ballShape = new SphereCollisionShape(s.size);
                // Standard dynamic entity mass calculation (e.g., 1.0f base mass)
                RigidBodyControl ballPhys = new RigidBodyControl(ballShape, 1.0f);

                // Configure physical properties for bounce and roll
                ballPhys.setRestitution(BALL_RESTITUTION);
                ballPhys.setFriction(BALL_FRICTION);

                outlinedBall.addControl(ballPhys);
                physicsState.getPhysicsSpace().add(ballPhys);
            }

            rootNode.attachChild(outlinedBall);
            LOG.trace("Instantiated physics-enabled ball element '{}' at position [{}, {}, {}]", ballName, s.x, s.y, s.z);

            // START TEMPORARY TESTING CODE
            if (physicsState != null) {
                // Instantiate a small cube directly below the ball spec point
                Box testingBoxMesh = new Box(1.5f, 0.2f, 1.5f);
                Geometry testingCubeGeom = new Geometry(ballName + "_TestPlatform", testingBoxMesh);

                Material testMat = new Material(assetManager, MAT_UNSHADED);
                testMat.setColor(COLOR_PARAMETER, ColorRGBA.Blue);
                testingCubeGeom.setMaterial(testMat);

                // Positioned a short distance under the ball's base
                testingCubeGeom.setLocalTranslation(s.x, s.y - (s.size + 5.0f), s.z);

                Spatial outlinedCube = applyInvertedHullOutline(testingCubeGeom, assetManager);

                // Pass precise shape parameters to construction map
                BoxCollisionShape boxShape = new BoxCollisionShape(new Vector3f(1.5f, 0.2f, 1.5f));
                RigidBodyControl testingCubePhys = new RigidBodyControl(boxShape, 0.0f);

                // Configure physical properties to reflect dynamic responses
                testingCubePhys.setRestitution(BALL_RESTITUTION);
                testingCubePhys.setFriction(BALL_FRICTION);

                outlinedCube.addControl(testingCubePhys);

                physicsState.getPhysicsSpace().add(testingCubePhys);
                rootNode.attachChild(outlinedCube);
            }
            // END TEMPORARY TESTING CODE
        }

        LOG.info("Configured {} cartoon-outlined physics balls.", specs.size());
        return true;
    }

    private void loadCustomLevel(AssetManager assetManager, Node rootNode,
                                 BulletAppState physicsState) {
        LOG.info("Initializing custom park level from the level designer.");

        java.util.List<ParkLayoutStore.TilePlacement> tiles = ParkLayoutStore.load();
        if (tiles.isEmpty()) {
            loadFallbackLevel(assetManager, rootNode, physicsState);
            return;
        }

        Geometry ball = new Ball(assetManager).getGeom();
        ball.setLocalTranslation(0f, 4f, 0f);
        Spatial outlinedBall = applyInvertedHullOutline(ball, assetManager);

        if (physicsState != null) {
            RigidBodyControl ballPhys = new RigidBodyControl(
                    new SphereCollisionShape(1f), 1f);
            ballPhys.setRestitution(BALL_RESTITUTION);
            ballPhys.setFriction(BALL_FRICTION);
            outlinedBall.addControl(ballPhys);
            physicsState.getPhysicsSpace().add(ballPhys);
        }
        rootNode.attachChild(outlinedBall);

        for (ParkLayoutStore.TilePlacement tile : tiles) {
            float worldX = tile.x() * 3f;
            float worldZ = tile.z() * 3f;
            Box tileMesh = new Box(1.5f,
                    "ramp".equals(tile.id()) ? 0.25f : 0.2f, 1.5f);
            Geometry tileGeometry = new Geometry(
                    "Custom_" + tile.id() + "_" + tile.x() + "_" + tile.z(),
                    tileMesh);

            Material tileMaterial = new Material(assetManager, MAT_UNSHADED);
            tileMaterial.setColor(COLOR_PARAMETER, switch (tile.id()) {
                case "sticky" -> ColorRGBA.Magenta;
                case "ramp" -> ColorRGBA.Orange;
                case "corner" -> ColorRGBA.Cyan;
                default -> ColorRGBA.Blue;
            });
            tileGeometry.setMaterial(tileMaterial);
            tileGeometry.setLocalTranslation(worldX, 0f, worldZ);

            float angle = switch (tile.rotation()) {
                case "E" -> com.jme3.math.FastMath.HALF_PI;
                case "S" -> com.jme3.math.FastMath.PI;
                case "W" -> -com.jme3.math.FastMath.HALF_PI;
                default -> 0f;
            };
            if ("ramp".equals(tile.id())) {
                tileGeometry.rotate(angle, 0f, 0f);
                tileGeometry.rotate(0f, 0f, com.jme3.math.FastMath.QUARTER_PI);
            } else {
                tileGeometry.rotate(0f, angle, 0f);
            }

            if (physicsState != null) {
                BoxCollisionShape tileShape =
                        new BoxCollisionShape(new Vector3f(1.5f, 0.2f, 1.5f));
                RigidBodyControl tilePhysics =
                        new RigidBodyControl(tileShape, 0f);
                tilePhysics.setRestitution(tile.friction() >= 0.85f
                        ? 0.05f : BALL_RESTITUTION);
                tilePhysics.setFriction(tile.friction());
                tileGeometry.addControl(tilePhysics);
                physicsState.getPhysicsSpace().add(tilePhysics);
            }
            rootNode.attachChild(tileGeometry);
        }
    }

    private void applyBallMaterial(Geometry geom, AssetManager assetManager, LevelData.BallSpec s) {
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", s.useMaterialColors);

        if (s.ambient != null && s.ambient.length >= 4) {
            mat.setColor("Ambient", new ColorRGBA(s.ambient[0], s.ambient[1], s.ambient[2], s.ambient[3]));
        }
        if (s.diffuse != null && s.diffuse.length >= 4) {
            ColorRGBA diffuseColor = new ColorRGBA(s.diffuse[0], s.diffuse[1], s.diffuse[2], s.diffuse[3]);
            mat.setColor("Diffuse", diffuseColor);

            // Check if the specified diffuse configuration intends any alpha transparency
            if (diffuseColor.a < 1.0f) {
                mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
                geom.setQueueBucket(RenderQueue.Bucket.Transparent);
                LOG.trace("Applied transparency rendering pipeline to object '{}' (Alpha: {})", geom.getName(), diffuseColor.a);
            }
        }
        if (s.specular != null && s.specular.length >= 4) {
            mat.setColor("Specular", new ColorRGBA(s.specular[0], s.specular[1], s.specular[2], s.specular[3]));
        }
        mat.setFloat("Shininess", s.shininess);

        geom.setMaterial(mat);
    }

    private void loadFallbackLevel(AssetManager assetManager, Node rootNode, BulletAppState physicsState) {
        LOG.info("Initializing baseline default fallback level profile.");
        Geometry ball = new Ball(assetManager).getGeom();

        // Use default fallback coordinate offsets
        ball.setLocalTranslation(0f, 5f, 0f);

        Spatial outlinedFallback = applyInvertedHullOutline(ball, assetManager);

        if (physicsState != null) {
            // Re-use standard scaling parameters matching default Ball initialization
            SphereCollisionShape fallbackShape = new SphereCollisionShape(1.0f);
            RigidBodyControl fallbackPhys = new RigidBodyControl(fallbackShape, 1.0f);

            // Apply bounce physics configuration here as well
            fallbackPhys.setRestitution(BALL_RESTITUTION);
            fallbackPhys.setFriction(BALL_FRICTION);

            outlinedFallback.addControl(fallbackPhys);
            physicsState.getPhysicsSpace().add(fallbackPhys);
        }

        rootNode.attachChild(outlinedFallback);

        if (physicsState != null) {
            Box fallbackBoxMesh = new Box(1.5f, 0.2f, 1.5f);
            Geometry fallbackCubeGeom = new Geometry("Fallback_TestPlatform", fallbackBoxMesh);

            Material testMat = new Material(assetManager, MAT_UNSHADED);
            testMat.setColor(COLOR_PARAMETER, ColorRGBA.Blue);
            fallbackCubeGeom.setMaterial(testMat);

            // Positioned right under the fallback ball coordinates (0, 5, 0)
            fallbackCubeGeom.setLocalTranslation(0f, 5.0f, 0f);

            Spatial outlinedCube = applyInvertedHullOutline(fallbackCubeGeom, assetManager);

            BoxCollisionShape fallbackBoxShape = new BoxCollisionShape(new Vector3f(1.5f, 0.2f, 1.5f));
            RigidBodyControl fallbackCubePhys = new RigidBodyControl(fallbackBoxShape, 0.0f);

            fallbackCubePhys.setRestitution(0.7f);
            fallbackCubePhys.setFriction(0.4f);

            outlinedCube.addControl(fallbackCubePhys);

            physicsState.getPhysicsSpace().add(fallbackCubePhys);
            rootNode.attachChild(outlinedCube);
        }
    }

    /**
     * Generates a duplicate back-facing mesh layer to serve as a high-performance, hardware-agnostic outline.
     */
    private Spatial applyInvertedHullOutline(Geometry originalGeo, AssetManager assetManager) {
        Node container = new Node(originalGeo.getName() + "_ToonGroup");

        container.setLocalTranslation(originalGeo.getLocalTranslation().clone());
        originalGeo.setLocalTranslation(Vector3f.ZERO);
        container.attachChild(originalGeo);

        Geometry outlineGeo = originalGeo.clone(false);
        outlineGeo.setName(originalGeo.getName() + "_Outline");
        outlineGeo.setLocalScale(1.0f + LINE_THICKNESS);

        Material outlineMat = new Material(assetManager, MAT_UNSHADED);
        outlineMat.setColor(COLOR_PARAMETER, ColorRGBA.Black);

        outlineMat.getAdditionalRenderState().setFaceCullMode(FaceCullMode.Front);
        outlineGeo.setMaterial(outlineMat);

        container.attachChild(outlineGeo);

        // Propagate transparent sorting order down to the container structure if the internal element uses it
        if (originalGeo.getQueueBucket() == RenderQueue.Bucket.Transparent) {
            container.setQueueBucket(RenderQueue.Bucket.Transparent);
            outlineMat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        }

        return container;
    }
}