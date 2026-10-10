package academy.cashbackmerge.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.ValueInstantiationException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/** Загрузка конфига кампании из JSON */
public final class ConfigLoader {

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .addMixIn(CampaignConfig.class, AllowNote.class)
            .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .defaultSetterInfo(JsonSetter.Value.forContentNulls(Nulls.FAIL))
            .build();

    @JsonIgnoreProperties({"_note"})
    private abstract static class AllowNote {}

    private ConfigLoader() {}

    /** Читает и валидирует конфиг */
    public static CampaignConfig load(Path path) {
        Objects.requireNonNull(path, "Не указан путь к файлу конфига кампании");
        String json;
        try {
            json = Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать конфиг: " + path, e);
        }
        return parse(json);
    }

    /*public */ static CampaignConfig parse(String json) {
        Objects.requireNonNull(json, "Не передан текст конфига кампании");
        CampaignConfig config;
        try {
            config = MAPPER.readValue(json, CampaignConfig.class);
        } catch (ValueInstantiationException e) {
            throw unwrapValidationFailure(e);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "Некорректный конфиг кампании" + at(e.getLocation()) + ": " + e.getOriginalMessage(), e);
        }
        if (config == null) {
            throw new IllegalArgumentException("Конфиг кампании пуст: в файле записан null");
        }
        return config;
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

    /** Место ошибки в файле, чтобы её можно было найти в редакторе */
    private static String at(@Nullable JsonLocation location) {
        return location == null ? "" : " (строка " + location.getLineNr() + ", столбец " + location.getColumnNr() + ")";
    }
}
