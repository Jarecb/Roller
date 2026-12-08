package com.jarec.roller.game;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RollerEntryPointTest {
    @Test
    void exposesStandardJavaApplicationEntryPoint() throws NoSuchMethodException {
        var main = Roller.class.getMethod("main", String[].class);

        assertTrue(Modifier.isPublic(main.getModifiers()));
        assertTrue(Modifier.isStatic(main.getModifiers()));
    }
}
