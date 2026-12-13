package academy.dealradar.provider;

import com.fasterxml.jackson.databind.JsonNode;

final class JsonFields {

    private JsonFields() {}

    static JsonNode requiredField(JsonNode root, String name) {
        JsonNode value = root.get(name);

        if (value == null || value.isNull()) {
            throw new IllegalArgumentException("Отсутствует поле: " + name);
        }

        return value;
    }

    static String requiredText(JsonNode root, String name) {
        JsonNode value = requiredField(root, name);

        if (!value.isTextual() || value.asText().isBlank()) {
            throw new IllegalArgumentException("Поле должно содержать текст: " + name);
        }

        return value.asText();
    }

    static long requiredLong(JsonNode root, String name) {
        JsonNode value = requiredField(root, name);

        if (!value.isIntegralNumber() || !value.canConvertToLong()) {
            throw new IllegalArgumentException("Поле должно содержать целое число: " + name);
        }

        return value.longValue();
    }

    static int requiredInt(JsonNode root, String name) {
        JsonNode value = requiredField(root, name);

        if (!value.isIntegralNumber() || !value.canConvertToInt()) {
            throw new IllegalArgumentException("Поле должно содержать целое число: " + name);
        }

        return value.intValue();
    }

    static boolean requiredBoolean(JsonNode root, String name) {
        JsonNode value = requiredField(root, name);

        if (!value.isBoolean()) {
            throw new IllegalArgumentException("Поле должно содержать boolean: " + name);
        }

        return value.booleanValue();
    }
}
