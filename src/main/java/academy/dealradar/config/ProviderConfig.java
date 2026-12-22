package academy.dealradar.config;

import academy.dealradar.provider.ProviderAdapters;
import java.net.URI;

public record ProviderConfig(String id, URI url) {

    public ProviderConfig {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID провайдера не должен быть пустым");
        }

        ProviderAdapters.require(id);

        if (url == null
                || !url.isAbsolute()
                || url.getHost() == null
                || !("http".equalsIgnoreCase(url.getScheme()) || "https".equalsIgnoreCase(url.getScheme()))) {
            throw new IllegalArgumentException("Некорректный URL провайдера");
        }

        if (url.getRawFragment() != null) {
            throw new IllegalArgumentException("URL провайдера " + id + " не должен содержать фрагмент (#)");
        }
    }
}
