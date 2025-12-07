package model;

import java.util.Collections;
import java.util.List;

/**
 * Immutable validation result record.
 * Used by both OOP and FP validation implementations.
 */
public record ValidationResult(boolean valid, List<String> errors) {
    
    public ValidationResult {
        errors = errors == null ? Collections.emptyList() : List.copyOf(errors);
    }
    
    public static ValidationResult success() {
        return new ValidationResult(true, Collections.emptyList());
    }
    
    public static ValidationResult error(String message) {
        return new ValidationResult(false, List.of(message));
    }
    
    public static ValidationResult errors(List<String> messages) {
        return new ValidationResult(false, messages);
    }
    
    public boolean isValid() { return valid; }
    
    public ValidationResult merge(ValidationResult other) {
        if (this.valid && other.valid) {
            return success();
        }
        var combined = new java.util.ArrayList<>(this.errors);
        combined.addAll(other.errors);
        return errors(combined);
    }
}
