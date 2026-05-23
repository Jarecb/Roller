package com.jarec.park;

import com.jarec.park.io.ParkLoader;
import com.jme3.asset.AssetManager;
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
        // Create a lightweight mock of AssetManager instead of instantiating the interface
        AssetManager mockAssetManager = mock(AssetManager.class);

        var node = ParkModel.getParkModel(nullManifest, mockAssetManager);
        assertNull(node);
    }

    @Test
    void parkModelReturnsNode() {
        // Create a lightweight mock of AssetManager
        AssetManager mockAssetManager = mock(AssetManager.class);

        // Create a dummy 3D array matching the type expected from ParkLoader.load()
        TileData[][][] mockManifestData = new TileData[][][]{
                {
                        {new TileData("flat", ROTATION.N), new TileData("low_ramp", ROTATION.S)},
                        {new TileData("low_ramp", ROTATION.W), new TileData("low_corner_ramp", ROTATION.E)}
                }
        };

        // Mock the static ParkLoader class
        try (MockedStatic<ParkLoader> mockedLoader = mockStatic(ParkLoader.class)) {

            // Return the 3D array to satisfy ParkLoader.load()'s return type signature
            mockedLoader.when(() -> ParkLoader.load(parkManifest)).thenReturn(mockManifestData);

            // Execute the method under test, passing our mocked asset manager dependency
            var node = ParkModel.getParkModel(parkManifest, mockAssetManager);
            assertInstanceOf(Node.class, node);

            // Verify that the load method was indeed called exactly once with our manifest
            mockedLoader.verify(() -> ParkLoader.load(parkManifest), times(1));
        }
    }
}