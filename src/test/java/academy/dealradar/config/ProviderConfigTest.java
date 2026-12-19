package academy.dealradar.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProviderConfigTest {

    @Test
    @DisplayName("URL с фрагментом после параметров запроса отклоняется")
    void rejectsFragmentAfterQuery() {
        URI url = URI.create("https://a.example/offers?mode=ok#test");

        assertThrows(IllegalArgumentException.class, () -> new ProviderConfig("provider-a", url));
    }

    @Test
    @DisplayName("Символ %23 в значении параметра допускается")
    void acceptsEncodedHashInQuery() {
        URI url = URI.create("https://a.example/offers?tag=%23test");

        assertEquals(url, new ProviderConfig("provider-a", url).url());
    }
}
