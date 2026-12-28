package atlas.java27;

import java.util.Objects;

/** Base type that validates the raw account identifier. */
class AccountId {

    private final String value;

    AccountId(String value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    String value() {
        return value;
    }
}
