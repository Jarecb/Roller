package com.jarec.builder;

public class Converter {
    private static Converter converter;

    public static Object convert(String tilePath) {
        // tilePath must be a filepath to a 3D file
        var raewTile = loadTile(tilePath);
        // Must return the 3D file converted to JMonkeyEngine format
        return null;
    }

    private static Object loadTile(String tilePath) {
        // Loads the 3D object or returns null;
        // Handle exception if file cannot be loaded and log the failure
        // Otherwise log success
        return null;
    }
}
