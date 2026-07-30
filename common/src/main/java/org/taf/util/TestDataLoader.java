package org.taf.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class TestDataLoader {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Map<String, JsonNode> CACHE = new ConcurrentHashMap<>();

    private TestDataLoader() {
    }

    public static JsonNode loadFixture(String name) {
        return CACHE.computeIfAbsent(name, key -> {
            String path = "fixtures/" + key + ".json";
            try (InputStream is = TestDataLoader.class.getClassLoader().getResourceAsStream(path)) {
                if (is == null) throw new IllegalArgumentException("Fixture not found: " + path);
                return MAPPER.readTree(is);
            } catch (IOException e) {
                throw new RuntimeException("Failed to load fixture: " + path, e);
            }
        });
    }
}
