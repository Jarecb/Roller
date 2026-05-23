package com.jarec.park.io;

import com.jarec.park.ROTATION;
import com.jarec.park.TileData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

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
      assertEquals(ROTATION.N, result[0][0][0].getRot());

      assertEquals("low_ramp", result[0][0][1].getId());
      assertEquals(ROTATION.S, result[0][0][1].getRot());

      assertEquals("low_ramp", result[0][1][0].getId());
      assertEquals(ROTATION.W, result[0][1][0].getRot());

      assertEquals("low_corner_ramp", result[0][1][1].getId());
      assertEquals(ROTATION.E, result[0][1][1].getRot());
    }
  }

  @ParameterizedTest
  @NullSource          // Passes null
  @EmptySource         // Passes ""
  @ValueSource(strings = {"   ", "\t", "\n"}) // Passes blank variations
  void loadInvalidOrEmptyManifestReturnsNull(String invalidInput) {
    TileData[][][] result = ParkLoader.load(invalidInput);
    assertNull(result, "Expected null output for input: '" + invalidInput + "'");
  }

  @Test
  void loadMalformedJsonReturnsNull() {
    String invalidJson = "[[[\"flat\", \"low_ramp\" ]]"; // Missing closing brackets
    TileData[][][] result = ParkLoader.load(invalidJson);
    assertNull(result);
  }
}