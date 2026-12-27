package bible.springai.chat;

public class ModelUnavailableException extends RuntimeException {

    private final int statusCode;

    public ModelUnavailableException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int statusCode() {
        return statusCode;
    }

    public boolean retryable() {
        return statusCode == 429 || statusCode >= 500;
    }
}
