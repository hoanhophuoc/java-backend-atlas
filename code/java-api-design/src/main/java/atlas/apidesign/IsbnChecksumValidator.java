package atlas.apidesign;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IsbnChecksumValidator implements ConstraintValidator<ValidIsbn, CreateBookRequest> {

    @Override
    public boolean isValid(CreateBookRequest request, ConstraintValidatorContext context) {
        if (request == null || request.isbn() == null || !request.isbn().matches("\\d{13}")) {
            return true;
        }
        String digits = request.isbn();
        int total = 0;
        for (int i = 0; i < 12; i++) {
            int digit = digits.charAt(i) - '0';
            total += (i % 2 == 0) ? digit : digit * 3;
        }
        int checkDigit = (10 - (total % 10)) % 10;
        if (checkDigit == digits.charAt(12) - '0') {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("isbn")
                .addConstraintViolation();
        return false;
    }
}
