package academy.dealradar.history;

import academy.dealradar.domain.Money;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PriceHistory {

    private static final TypeReference<List<PriceHistoryEntry>> HISTORY_TYPE = new TypeReference<>() {};

    private static final ObjectMapper MAPPER = createMapper();

    private final Path file;
    private final List<PriceHistoryEntry> entries;

    public PriceHistory(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("Путь к файлу истории не должен быть null");
        }

        this.file = file;
        this.entries = loadEntries();
    }

    public Optional<Money> previousBestPrice(String productId, String currency) {

        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("ID товара не должен быть пустым");
        }

        if (currency == null || currency.isBlank()) {
            throw new IllegalArgumentException("Валюта должна быть задана");
        }

        for (int i = entries.size() - 1; i >= 0; i--) {
            PriceHistoryEntry entry = entries.get(i);

            if (entry.productId().equals(productId)
                    && entry.bestPrice().currency().equals(currency)) {
                return Optional.of(entry.bestPrice());
            }
        }

        return Optional.empty();
    }

    public void add(PriceHistoryEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException("Запись истории не должна быть null");
        }

        entries.add(entry);
    }

    public void save() {
        Path absoluteFile = file.toAbsolutePath();
        Path parent = absoluteFile.getParent();

        Path temporaryFile = null;
        IOException saveFailure = null;

        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }

            temporaryFile = Files.createTempFile(parent, "price-history-", ".tmp");

            MAPPER.writerWithDefaultPrettyPrinter().writeValue(temporaryFile.toFile(), entries);

            try {
                Files.move(
                        temporaryFile,
                        absoluteFile,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, absoluteFile, StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException exception) {
            saveFailure = exception;

        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException cleanupException) {
                    if (saveFailure == null) {
                        saveFailure = cleanupException;
                    } else {
                        saveFailure.addSuppressed(cleanupException);
                    }
                }
            }
        }

        if (saveFailure != null) {
            throw new IllegalStateException("Не удалось сохранить историю цен: " + file, saveFailure);
        }
    }

    private List<PriceHistoryEntry> loadEntries() {
        if (Files.notExists(file)) {
            return new ArrayList<>();
        }

        try {
            List<PriceHistoryEntry> loaded = MAPPER.readValue(file.toFile(), HISTORY_TYPE);

            if (loaded == null || loaded.stream().anyMatch(entry -> entry == null)) {
                throw new IllegalStateException("Файл истории содержит некорректные записи: " + file);
            }

            return new ArrayList<>(loaded);

        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось загрузить историю цен: " + file, exception);
        }
    }

    private static ObjectMapper createMapper() {
        return JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();
    }
}
