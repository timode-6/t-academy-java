package academy.dealradar.provider;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

final class JsonFields {

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();

    private JsonFields() {}

    static JsonNode readObject(String json) {
        try {
            JsonNode root = MAPPER.readTree(json);

            if (root == null || !root.isObject()) {
                throw new IllegalArgumentException("Ответ провайдера должен быть JSON-объектом");
            }

            return root;
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Некорректный JSON в ответе провайдера", exception);
        }
    }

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

    static JsonNode requiredArray(JsonNode root, String name) {
        JsonNode value = requiredField(root, name);

        if (!value.isArray()) {
            throw new IllegalArgumentException("Поле " + name + " должно содержать массив");
        }

        return value;
    }
}
