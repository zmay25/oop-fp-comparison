package validation.oop;

import model.User;
import model.ValidationResult;

/**
 * Validator interface for Chain-of-Responsibility pattern.
 * Each validator checks one aspect of user data.
 */
public interface Validator {
    ValidationResult validate(User user);
}
