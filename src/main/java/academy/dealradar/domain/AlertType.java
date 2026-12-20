package academy.dealradar.domain;

import com.fasterxml.jackson.annotation.JsonValue;

public enum AlertType {
    TARGET_PRICE_REACHED("target_price_reached"),
    PRICE_DROP("price_drop");

    private final String code;

    AlertType(String code) {
        this.code = code;
    }

    @JsonValue
    public String code() {
        return code;
    }
}
