package bible.architecture.lending;

public record BookId(String value) {

    public BookId {
        if (value == null || !value.matches("[0-9]{13}")) {
            throw new IllegalArgumentException("BookId must be a 13-digit ISBN");
        }
    }
}
