package validation.oop;

import model.User;
import model.ValidationResult;

/**
 * Validates password strength requirements.
 */
public class PasswordValidator implements Validator {
    
    private static final int MIN_LENGTH = 8;
    
    @Override
    public ValidationResult validate(User user) {
        String password = user.getPassword();
        
        if (password == null || password.length() < MIN_LENGTH) {
            return ValidationResult.error("Password must be at least " + MIN_LENGTH + " characters");
        }
        
        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(c -> "!@#$%^&*()".indexOf(c) >= 0);
        
        if (!hasUpper || !hasLower || !hasDigit || !hasSpecial) {
            return ValidationResult.error("Password must contain uppercase, lowercase, digit, and special character");
        }
        
        return ValidationResult.success();
    }
}
