package academy.incidentradar.report;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HttpStatusNamesTest {

    @Test
    void getNameReturnsNameForKnownCode() {
        assertThat(HttpStatusNames.getName(500)).isEqualTo("Internal Server Error");
    }

    @Test
    void getNameReturnsNameForNginxCode() {
        assertThat(HttpStatusNames.getName(499)).isEqualTo("Client Closed Request");
    }

    @Test
    void getNameReturnsUnknownForUnrecognizedCode() {
        assertThat(HttpStatusNames.getName(777)).isEqualTo("Неизвестный код");
    }
}
