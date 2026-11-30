package academy.moodcover.config;

import academy.moodcover.render.AffineTransform;
import academy.moodcover.render.WeightedVariation;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

final class JsonConfig {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY);
    private static final Set<String> FIELDS = Set.of(
            "width",
            "height",
            "iterations",
            "seed",
            "threads",
            "output",
            "preset",
            "palette",
            "functions",
            "affineParams");
    private static final Set<String> FUNCTION_FIELDS = Set.of("name", "weight");
    private static final Set<String> AFFINE_FIELDS = Set.of("a", "b", "c", "d", "e", "f");

    private final JsonNode root;

    private JsonConfig(JsonNode root) {
        checkFields(root, FIELDS, "config");
        this.root = root;
    }

    static JsonConfig empty() {
        return new JsonConfig(MAPPER.createObjectNode());
    }

    static JsonConfig read(Path path) {
        try {
            JsonNode root = MAPPER.readTree(path.toFile());
            if (root == null || !root.isObject()) {
                throw new IllegalArgumentException("JSON config must be an object: " + path);
            }
            return new JsonConfig(root);
        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Cannot read JSON config: " + path + ": " + exception.getMessage(), exception);
        }
    }

    String text(String key, String fallback) {
        JsonNode node = root.path(key);
        return node.isMissingNode() ? fallback : requireText(node, key);
    }

    int integer(String key, int fallback) {
        JsonNode node = root.path(key);
        if (node.isMissingNode()) {
            return fallback;
        }
        if (!node.isIntegralNumber() || !node.canConvertToInt()) {
            throw new IllegalArgumentException(key + " must be an integer");
        }
        return node.intValue();
    }

    long longNumber(String key, long fallback) {
        JsonNode node = root.path(key);
        if (node.isMissingNode()) {
            return fallback;
        }
        if (!node.isIntegralNumber() || !node.canConvertToLong()) {
            throw new IllegalArgumentException(key + " must be an integer");
        }
        return node.longValue();
    }

    List<WeightedVariation> functions(List<WeightedVariation> fallback) {
        JsonNode node = root.path("functions");
        if (node.isMissingNode()) {
            return fallback;
        }
        requireArray(node, "functions");
        List<WeightedVariation> result = new ArrayList<>();
        for (JsonNode function : node) {
            checkFields(function, FUNCTION_FIELDS, "functions entry");
            result.add(WeightedVariation.parse(
                    requireText(function.path("name"), "functions.name"),
                    requireNumber(function.path("weight"), "functions.weight")));
        }
        return List.copyOf(result);
    }

    List<AffineTransform> affines(List<AffineTransform> fallback) {
        JsonNode node = root.path("affineParams");
        if (node.isMissingNode()) {
            return fallback;
        }
        requireArray(node, "affineParams");
        List<AffineTransform> result = new ArrayList<>();
        for (JsonNode affine : node) {
            checkFields(affine, AFFINE_FIELDS, "affineParams entry");
            result.add(new AffineTransform(
                    requireNumber(affine.path("a"), "affineParams.a"),
                    requireNumber(affine.path("b"), "affineParams.b"),
                    requireNumber(affine.path("c"), "affineParams.c"),
                    requireNumber(affine.path("d"), "affineParams.d"),
                    requireNumber(affine.path("e"), "affineParams.e"),
                    requireNumber(affine.path("f"), "affineParams.f")));
        }
        return List.copyOf(result);
    }

    private static void checkFields(JsonNode node, Set<String> fields, String label) {
        if (!node.isObject()) {
            throw new IllegalArgumentException(label + " must be an object");
        }
        var names = node.fieldNames();
        while (names.hasNext()) {
            String name = names.next();
            if (!fields.contains(name)) {
                throw new IllegalArgumentException("Unknown field in " + label + ": " + name);
            }
        }
    }

    private static void requireArray(JsonNode node, String label) {
        if (!node.isArray() || node.isEmpty()) {
            throw new IllegalArgumentException(label + " must be a non-empty array");
        }
    }

    private static String requireText(JsonNode node, String label) {
        if (!node.isTextual() || node.asText().isBlank()) {
            throw new IllegalArgumentException(label + " must be a non-empty string");
        }
        return node.asText();
    }

    private static double requireNumber(JsonNode node, String label) {
        if (!node.isNumber() || !Double.isFinite(node.doubleValue())) {
            throw new IllegalArgumentException(label + " must be a finite number");
        }
        return node.doubleValue();
    }
}
