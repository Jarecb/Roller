package com.jarec.park.io;

import com.jarec.park.TileData;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class ParkLoaderTest {

  @Test
  void loadValidManifestFromFileReturnsCorrectArray() throws Exception {
    // Load the file content as a raw JSON string from your test resources
    try (InputStream is = getClass().getResourceAsStream("/parkManifest.json")) {
      assertNotNull(is, "Could not find parkManifest.json in test resources");

      String jsonContent = new String(is.readAllBytes(), StandardCharsets.UTF_8);

      // Execute the loader with the raw JSON string text
      TileData[][][] result = ParkLoader.load(jsonContent);

      // Assert structure matches your JSON layout: [1][2][2]
      assertNotNull(result, "The parsed layout array should not be null");
      assertEquals(1, result.length);
      assertEquals(2, result[0].length);
      assertEquals(2, result[0][0].length);

      // Assert specific values using our updated standard bean getters
      assertEquals("flat", result[0][0][0].getId());
      assertEquals("N", result[0][0][0].getRot());

      assertEquals("low_ramp", result[0][0][1].getId());
      assertEquals("S", result[0][0][1].getRot());

      assertEquals("low_ramp", result[0][1][0].getId());
      assertEquals("W", result[0][1][0].getRot());

      assertEquals("low_corner_ramp", result[0][1][1].getId());
      assertEquals("E", result[0][1][1].getRot());
    }
  }

  @Test
  void loadNullManifestReturnsNull() {
    TileData[][][] result = ParkLoader.load(null);
    assertNull(result);
  }

  @Test
  void loadEmptyManifestReturnsNull() {
    TileData[][][] result = ParkLoader.load("");
    assertNull(result);
  }

  @Test
  void loadBlankManifestReturnsNull() {
    TileData[][][] result = ParkLoader.load("   ");
    assertNull(result);
  }

  @Test
  void loadMalformedJsonReturnsNull() {
    String invalidJson = "[[[\"flat\", \"low_ramp\" ]]"; // Missing closing brackets
    TileData[][][] result = ParkLoader.load(invalidJson);
    assertNull(result);
  }
}