package bible.java27.lang;

import java.util.Objects;

public record Customer(String name, Address address) {
    public Customer {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(address, "address");
    }
}
