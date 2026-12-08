package com.jarec.park;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TileDataTest {
    @Test
    void normalTileDefaultsToStandardFriction() {
        TileData tile = new TileData("flat", ROTATION.N);

        assertEquals(0.4f, tile.getFriction());
        assertFalse(tile.isSticky());
    }

    @Test
    void stickyTileDefaultsToHighFriction() {
        TileData tile = new TileData("sticky", ROTATION.E);

        assertEquals(0.95f, tile.getFriction());
        assertTrue(tile.isSticky());
    }

    @Test
    void customFrictionUpdatesStickyClassification() {
        TileData tile = new TileData("flat", ROTATION.S);
        tile.setFriction(0.9f);

        assertEquals(0.9f, tile.getFriction());
        assertTrue(tile.isSticky());
    }

    @Test
    void settersUpdateTileProperties() {
        TileData tile = new TileData();

        tile.setId("ramp");
        tile.setRot(ROTATION.W);
        tile.setSticky(true);

        assertEquals("ramp", tile.getId());
        assertEquals(ROTATION.W, tile.getRot());
        assertTrue(tile.isSticky());
        assertEquals(0.95f, tile.getFriction());
    }
}
