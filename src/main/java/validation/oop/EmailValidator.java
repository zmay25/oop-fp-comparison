package validation.oop;

import model.User;
import model.ValidationResult;

/**
 * Validates email format using regex pattern.
 */
public class EmailValidator implements Validator {
    
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    
    @Override
    public ValidationResult validate(User user) {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            return ValidationResult.error("Email is required");
        }
        if (!user.getEmail().matches(EMAIL_REGEX)) {
            return ValidationResult.error("Invalid email");
        }
        return ValidationResult.success();
    }
}
