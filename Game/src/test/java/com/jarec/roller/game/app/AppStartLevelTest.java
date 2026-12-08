package com.jarec.roller.game.app;

import com.jarec.roller.game.SettingsStore;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppStartLevelTest {
    @Test
    void readsStartLevelWhenNewGameIsSelected() {
        int originalLevel = SettingsStore.getStartLevel();
        try {
            SettingsStore.setStartLevel(97);

            assertEquals(97, App.getStartLevelForNewGame());
        } finally {
            SettingsStore.setStartLevel(originalLevel);
        }
    }
}
