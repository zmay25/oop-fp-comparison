package validation.oop;

import model.User;
import model.ValidationResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Chain-of-Responsibility implementation for user validation.
 * Composes multiple validators and collects all errors.
 * 
 * This demonstrates the OOP approach using design patterns
 * (Gamma et al., 1994) for handling validation logic.
 */
public class UserValidator implements Validator {
    
    private final List<Validator> validators;
    
    public UserValidator() {
        this.validators = List.of(
            new EmailValidator(),
            new AgeValidator(),
            new PasswordValidator()
        );
    }
    
    public UserValidator(List<Validator> validators) {
        this.validators = List.copyOf(validators);
    }
    
    @Override
    public ValidationResult validate(User user) {
        List<String> allErrors = new ArrayList<>();
        
        for (Validator validator : validators) {
            ValidationResult result = validator.validate(user);
            if (!result.isValid()) {
                allErrors.addAll(result.errors());
            }
        }
        
        return allErrors.isEmpty() 
            ? ValidationResult.success() 
            : ValidationResult.errors(allErrors);
    }
    
    /**
     * Validates and fails fast on first error.
     */
    public ValidationResult validateFailFast(User user) {
        for (Validator validator : validators) {
            ValidationResult result = validator.validate(user);
            if (!result.isValid()) {
                return result;
            }
        }
        return ValidationResult.success();
    }
}
