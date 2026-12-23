package bible.java25.lang;

import java.util.Objects;

public record Address(String city, String country) {
    public Address {
        Objects.requireNonNull(city, "city");
        Objects.requireNonNull(country, "country");
    }
}
