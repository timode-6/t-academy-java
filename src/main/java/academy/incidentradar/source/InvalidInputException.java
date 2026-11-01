package academy.incidentradar.source;

import java.io.IOException;

public class InvalidInputException extends IOException {

    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}
