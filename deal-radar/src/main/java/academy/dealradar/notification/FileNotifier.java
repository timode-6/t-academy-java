package academy.dealradar.notification;

import academy.dealradar.domain.Alert;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public final class FileNotifier {

    private final Path file;

    public FileNotifier(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("Путь к файлу уведомлений не должен быть null");
        }

        this.file = file;
    }

    public void append(List<Alert> alerts) {
        if (alerts == null) {
            throw new IllegalArgumentException("Список уведомлений не должен быть null");
        }

        if (alerts.stream().anyMatch(alert -> alert == null)) {
            throw new IllegalArgumentException("Список не должен содержать null вместо уведомления");
        }

        if (alerts.isEmpty()) {
            return;
        }

        Path absoluteFile = file.toAbsolutePath();
        Path parent = absoluteFile.getParent();

        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }

            StringBuilder content = new StringBuilder();

            if (needsLineSeparator(absoluteFile)) {
                content.append(System.lineSeparator());
            }

            for (Alert alert : alerts) {
                content.append(format(alert)).append(System.lineSeparator());
            }

            Files.writeString(
                    absoluteFile,
                    content,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND);

        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось записать уведомления в файл: " + file, exception);
        }
    }

    private String format(Alert alert) {
        return alert.type().code()
                + " | product=" + escapeField(alert.productId())
                + " | price=" + alert.price().format()
                + " | provider=" + escapeField(alert.providerId());
    }

    private boolean needsLineSeparator(Path file) throws IOException {
        if (Files.notExists(file)) {
            return false;
        }

        long size = Files.size(file);

        if (size == 0) {
            return false;
        }

        try (SeekableByteChannel channel = Files.newByteChannel(file, StandardOpenOption.READ)) {

            channel.position(size - 1);

            ByteBuffer buffer = ByteBuffer.allocate(1);

            return channel.read(buffer) == 1 && buffer.array()[0] != '\n';
        }
    }

    private String escapeField(String value) {
        return value.replace("\\", "\\\\").replace("\r", "\\r").replace("\n", "\\n");
    }
}
