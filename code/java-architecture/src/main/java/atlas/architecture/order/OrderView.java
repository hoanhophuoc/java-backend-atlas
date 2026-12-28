package atlas.architecture.order;

public record OrderView(long id, String isbn, int quantity, String status) {
}
