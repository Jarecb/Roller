package com.jarec.roller.game;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParkLayoutStoreTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void savesAndLoadsTilePositionsRotationsAndFriction() {
        Path file = temporaryDirectory.resolve("park.json");
        List<ParkLayoutStore.TilePlacement> layout = List.of(
                new ParkLayoutStore.TilePlacement(2, 3, "sticky", "W", 0.95f),
                new ParkLayoutStore.TilePlacement(1, 3, "ramp", "N", 0.4f));

        assertTrue(ParkLayoutStore.save(file, layout));
        assertEquals(layout, ParkLayoutStore.load(file));
    }

    @Test
    void invalidLayoutReturnsEmptyAndReportsSaveFailure() throws Exception {
        Path invalidFile = temporaryDirectory.resolve("invalid.json");
        Files.writeString(invalidFile, "{");

        assertEquals(List.of(), ParkLayoutStore.load(invalidFile));
        assertFalse(ParkLayoutStore.save(temporaryDirectory, List.of()));
    }
}
