package bible.springai.chat;

import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;

public class StructuredOutputValidator {

    private final Validator validator;

    public StructuredOutputValidator(Validator validator) {
        this.validator = validator;
    }

    public <T> T validate(T value) {
        var violations = validator.validate(value);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .sorted()
                    .collect(Collectors.joining("; "));
            throw new ConstraintViolationException(message, violations);
        }
        return value;
    }
}
