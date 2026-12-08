package com.jarec.roller.game;

import com.jme3.app.SimpleApplication;
import com.jme3.app.state.AppState;
import com.jme3.system.AppSettings;
import com.jarec.roller.game.app.App;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The JMonkeyEngine game entry, you should only do initialisations for your game here, game logic is handled by
 * Custom states {@link com.jme3.app.state.BaseAppState}, Custom controls {@link com.jme3.scene.control.AbstractControl}
 * and your custom entities implementations of the previous.
 *
 */
public class Roller extends SimpleApplication {

    private static final Logger LOG = LoggerFactory.getLogger(Roller.class);

    @SuppressWarnings({"java:S1172", "unused"})
    public static void main(String[] args) {
        LOG.info("Bootstrapping Roller application instance...");
        try {
            Roller app = new Roller();

            var testMode = GameProperties.getBoolean("test.value", false);

            // Configure application settings to bypass the native settings dialogue window
            AppSettings settings = new AppSettings(true);
            settings.setTitle("Roller");

            // The application configures AppSettings above, so don't block startup on the native dialog.
            app.setShowSettings(false);
            app.setDisplayStatView(testMode);
            app.setDisplayFps(testMode);

            // Define fallback defaults since the dialogue is skipped
            settings.setResolution(GameProperties.getInt("gui.resolutionX", 1280), GameProperties.getInt("gui.resolutionY", 720));
            settings.setFullscreen(GameProperties.getBoolean("gui.fullscreen", false));
            settings.setVSync(true);

            if (testMode) {
                LOG.info("App Setting:\n{}", settings);
            }

            app.setSettings(settings);

            app.start();
        } catch (Exception e) {
            LOG.error("Critical failure during native engine startup sequence", e);
        }
    }

    public Roller() {
        super();
        LOG.debug("Roller game instance initialized via default constructor.");
    }

    public Roller(AppState... initialStates) {
        super(initialStates);
        if (LOG.isDebugEnabled()) {
            LOG.debug("Roller game instance initialized with {} baseline AppStates.",
                    initialStates != null ? initialStates.length : 0);
        }
    }

    @Override
    public void simpleInitApp() {
        LOG.info("jMonkeyEngine simpleInitApp invocation lifecycle started.");

        // Hide standard engine performance metrics in production environments if needed,
        // but log that they are currently active.
        LOG.debug("Display settings status - FPS: {}, Stats: {}", isShowSettings(), isShowSettings());

        LOG.info("Initializing custom App controller and handing off lifecycle management...");
        new App(this);

        LOG.info("Application hand-off to App management layer complete.");
    }
}