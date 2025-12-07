package validation.oop;

import model.User;
import model.ValidationResult;

/**
 * Validates user age is within acceptable range.
 */
public class AgeValidator implements Validator {
    
    private static final int MIN_AGE = 13;
    private static final int MAX_AGE = 120;
    
    @Override
    public ValidationResult validate(User user) {
        if (user.getAge() < MIN_AGE) {
            return ValidationResult.error("Age must be at least " + MIN_AGE);
        }
        if (user.getAge() > MAX_AGE) {
            return ValidationResult.error("Age must be at most " + MAX_AGE);
        }
        return ValidationResult.success();
    }
}
