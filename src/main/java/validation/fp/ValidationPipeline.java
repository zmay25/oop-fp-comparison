package validation.fp;

import model.User;
import model.ValidationResult;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * Functional Programming approach to validation using
 * predicate composition and transformation pipelines.
 * 
 * This demonstrates FP concepts: pure functions, immutability,
 * and declarative style (Urma, Fusco & Mycroft, 2014).
 */
public class ValidationPipeline {
    
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final int MIN_AGE = 13;
    private static final int MAX_AGE = 120;
    private static final int MIN_PASSWORD_LENGTH = 8;
    
    // Individual validators as pure functions
    public static final Function<User, ValidationResult> emailValidator = user -> {
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            return ValidationResult.error("Email is required");
        }
        return user.getEmail().matches(EMAIL_REGEX)
            ? ValidationResult.success()
            : ValidationResult.error("Invalid email");
    };
    
    public static final Function<User, ValidationResult> ageValidator = user ->
        (user.getAge() >= MIN_AGE && user.getAge() <= MAX_AGE)
            ? ValidationResult.success()
            : ValidationResult.error("Age must be at least " + MIN_AGE);
    
    public static final Function<User, ValidationResult> passwordValidator = user -> {
        String pwd = user.getPassword();
        if (pwd == null || pwd.length() < MIN_PASSWORD_LENGTH) {
            return ValidationResult.error("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
        }
        
        boolean hasUpper = pwd.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = pwd.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = pwd.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = pwd.chars().anyMatch(c -> "!@#$%^&*()".indexOf(c) >= 0);
        
        return (hasUpper && hasLower && hasDigit && hasSpecial)
            ? ValidationResult.success()
            : ValidationResult.error("Password must contain uppercase, lowercase, digit, and special character");
    };
    
    // Composed validators list
    private static final List<Function<User, ValidationResult>> allValidators = List.of(
        emailValidator,
        ageValidator,
        passwordValidator
    );
    
    /**
     * Validates user by applying all validators and collecting errors.
     * Sequential stream processing.
     */
    public static ValidationResult validate(User user) {
        List<String> errors = allValidators.stream()
            .map(v -> v.apply(user))
            .filter(r -> !r.isValid())
            .flatMap(r -> r.errors().stream())
            .toList();
        
        return errors.isEmpty() 
            ? ValidationResult.success() 
            : ValidationResult.errors(errors);
    }
    
    /**
     * Parallel validation using parallel streams.
     */
    public static ValidationResult validateParallel(User user) {
        List<String> errors = allValidators.parallelStream()
            .map(v -> v.apply(user))
            .filter(r -> !r.isValid())
            .flatMap(r -> r.errors().stream())
            .toList();
        
        return errors.isEmpty() 
            ? ValidationResult.success() 
            : ValidationResult.errors(errors);
    }
    
    /**
     * Fail-fast validation - stops on first error.
     */
    public static ValidationResult validateFailFast(User user) {
        return allValidators.stream()
            .map(v -> v.apply(user))
            .filter(r -> !r.isValid())
            .findFirst()
            .orElse(ValidationResult.success());
    }
    
    /**
     * Batch validation of multiple users.
     */
    public static List<ValidationResult> validateBatch(List<User> users) {
        return users.stream()
            .map(ValidationPipeline::validate)
            .toList();
    }
    
    /**
     * Parallel batch validation.
     */
    public static List<ValidationResult> validateBatchParallel(List<User> users) {
        return users.parallelStream()
            .map(ValidationPipeline::validate)
            .toList();
    }
}
