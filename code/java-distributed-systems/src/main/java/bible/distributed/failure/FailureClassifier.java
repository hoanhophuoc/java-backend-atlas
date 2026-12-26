package bible.distributed.failure;

public final class FailureClassifier {

    public enum Kind {
        RETRYABLE,
        NON_RETRYABLE
    }

    private FailureClassifier() {
    }

    public static Kind classifyStatus(int statusCode) {
        if (statusCode == 408 || statusCode == 429 || statusCode >= 500) {
            return Kind.RETRYABLE;
        }
        return Kind.NON_RETRYABLE;
    }

    public static boolean isRetryable(Throwable failure) {
        return failure instanceof java.io.IOException;
    }
}
