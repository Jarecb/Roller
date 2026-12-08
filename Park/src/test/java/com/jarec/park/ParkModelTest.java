package com.jarec.park;

import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class ParkModelTest {
    @Test
    void parkModelReturnsNullForInvalidManifest() {
        assertNull(ParkModel.getParkModel(null, null));
    }

    @Test
    void parkModelReturnsNodeForValidManifest() throws IOException {
        String manifest;
        try (InputStream input = getClass().getResourceAsStream("/parkManifest.json")) {
            assertNotNull(input);
            manifest = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }

        AssetManager assetManager = (AssetManager) Proxy.newProxyInstance(
                AssetManager.class.getClassLoader(),
                new Class<?>[]{AssetManager.class},
                new NullModelAssetManager());

        Node park = ParkModel.getParkModel(manifest, assetManager);

        assertNotNull(park);
    }

    private static final class NullModelAssetManager implements InvocationHandler {
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (method.getDeclaringClass() == Object.class) {
                return handleObjectMethod(proxy, method, args);
            }
            if ("loadModel".equals(method.getName())) {
                return null;
            }
            throw new UnsupportedOperationException("Unexpected AssetManager method: " + method.getName());
        }

        private Object handleObjectMethod(Object proxy, Method method, Object[] args) {
            return switch (method.getName()) {
                case "equals" -> proxy == args[0];
                case "hashCode" -> System.identityHashCode(proxy);
                case "toString" -> NullModelAssetManager.class.getSimpleName();
                default -> throw new UnsupportedOperationException(
                        "Unexpected Object method: " + method.getName());
            };
        }
    }
}
