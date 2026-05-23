package com.jarec.park.io;

import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class ParkLoaderTest {

  @Test
  void loadValidManifestFromFileReturnsCorrectArray() throws Exception {
    // Load the file from src/test/resources/parkManifest.json
    try (InputStream is = getClass().getResourceAsStream("/parkManifest.json")) {
      assertNotNull(is, "Could not find parkManifest.json in test resources");

      String jsonContent = new String(is.readAllBytes(), StandardCharsets.UTF_8);

      // Execute the loader
      String[][][] result = ParkLoader.load(jsonContent);

      // Assert structure matches your JSON layout: [1][2][2]
      assertNotNull(result);
      assertEquals(1, result.length);
      assertEquals(2, result[0].length);
      assertEquals(2, result[0][0].length);

      // Assert specific values
      assertEquals("flat", result[0][0][0]);
      assertEquals("low_ramp", result[0][0][1]);
      assertEquals("low_ramp", result[0][1][0]);
      assertEquals("low_corner_ramp", result[0][1][1]);
    }
  }

  @Test
  void loadNullManifestReturnsNull() {
    String[][][] result = ParkLoader.load(null);
    assertNull(result);
  }

  @Test
  void loadEmptyManifestReturnsNull() {
    String[][][] result = ParkLoader.load("");
    assertNull(result);
  }

  @Test
  void loadBlankManifestReturnsNull() {
    String[][][] result = ParkLoader.load("   ");
    assertNull(result);
  }

  @Test
  void loadMalformedJsonReturnsNull() {
    String invalidJson = "[[[\"flat\", \"low_ramp\" ]]"; // Missing closing brackets
    String[][][] result = ParkLoader.load(invalidJson);
    assertNull(result);
  }
}