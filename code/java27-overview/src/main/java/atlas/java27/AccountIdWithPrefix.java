package atlas.java27;

/**
 * Flexible constructor body (JEP 513): validate the prefix before super(...)
 * so an invalid value never reaches the superclass constructor.
 */
public final class AccountIdWithPrefix extends AccountId {

    private final String prefix;

    public AccountIdWithPrefix(String prefix, String raw) {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("prefix must not be blank");
        }
        if (raw == null || !raw.startsWith(prefix + ":")) {
            throw new IllegalArgumentException("raw must start with prefix");
        }
        super(raw.substring(prefix.length() + 1));
        this.prefix = prefix;
    }

    public String prefix() {
        return prefix;
    }

    @Override
    public String toString() {
        return prefix + ":" + value();
    }
}
