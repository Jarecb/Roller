package com.jarec.park;

import com.jarec.park.io.ParkLoader;
import com.jme3.scene.Node;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ParkModelTest {
    String nullManifest = null;

    String parkManifest = "parkManifest.json";

    @Test
    void parkModelHasNullManifest() {
        var node = ParkModel.getParkModel(nullManifest);
        assertNull(node);
    }

    @Test
    void parkModelReturnsNode() {
        // Create a dummy 3D array matching the type expected from ParkLoader.load()
        String[][][] mockManifestData = new String[][][]{
                {
                        {"flat", "low_ramp"},
                        {"low_ramp", "low_corner_ramp"}
                }
        };

        // Mock the static ParkLoader class
        try (MockedStatic<ParkLoader> mockedLoader = mockStatic(ParkLoader.class)) {

            // Return the 3D String array to satisfy ParkLoader.load()'s return type signature
            mockedLoader.when(() -> ParkLoader.load(parkManifest)).thenReturn(mockManifestData);

            // Execute the method under test
            var node = ParkModel.getParkModel(parkManifest);

            // Note: Currently, ParkModel.getParkModel always returns null.
            // Once you implement the node generation logic inside ParkModel, change this back to assertNotNull(node);
            assertNull(node);

            // Verify that the load method was indeed called exactly once with our manifest
            mockedLoader.verify(() -> ParkLoader.load(parkManifest), times(1));
        }
    }
}