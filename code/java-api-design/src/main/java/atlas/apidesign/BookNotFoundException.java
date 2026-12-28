package atlas.apidesign;

public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(String id) {
        super("Book " + id + " was not found");
    }
}
