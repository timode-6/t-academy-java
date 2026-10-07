package academy.cashbackmerge.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.ValueInstantiationException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/** Загрузка конфига кампании из JSON */
public final class ConfigLoader {

    private static final ObjectMapper MAPPER =
            new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    private ConfigLoader() {}

    /** Читает и валидирует конфиг */
    public static CampaignConfig load(Path path) {
        Objects.requireNonNull(path, "path");
        try {
            return parse(Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать конфиг: " + path, e);
        }
    }

    public static CampaignConfig parse(String json) {
        Objects.requireNonNull(json, "json");
        try {
            return MAPPER.readValue(json, CampaignConfig.class);
        } catch (ValueInstantiationException e) {
            throw unwrapValidationFailure(e);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось разобрать JSON конфига", e);
        }
    }

    /**
     * Jackson оборачивает исключение из конструктора в своё. Разворачиваем, чтобы наружу уходило понятное сообщение о
     * нарушенном инварианте, а не стектрейс десериализатора
     */
    private static RuntimeException unwrapValidationFailure(ValueInstantiationException failure) {
        Throwable cause = failure.getCause();
        if (cause instanceof IllegalArgumentException invalid) {
            return invalid;
        }
        return new IllegalArgumentException("Некорректный конфиг кампании", failure);
    }
}
