import model.User;
import model.ValidationResult;
import validation.fp.ValidationPipeline;
import validation.oop.UserValidator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for validation pipeline implementations.
 * Compares OOP (Chain-of-Responsibility) vs FP (function composition).
 */
public class ValidationPipelineTest {

    // ==================== FP VALIDATION TESTS ====================
    
    @Test
    @DisplayName("FP: Valid user passes all validations")
    void testValidUser() {
        User user = new User("alice@example.com", "StrongPass1!", 25);
        
        ValidationResult result = ValidationPipeline.validate(user);
        
        assertTrue(result.isValid());
        assertEquals(0, result.errors().size());
    }
    
    @Test
    @DisplayName("FP: Invalid email format is rejected")
    void testInvalidEmail() {
        User user = new User("not-an-email", "StrongPass1!", 25);
        
        ValidationResult result = ValidationPipeline.validate(user);
        
        assertFalse(result.isValid());
        assertTrue(result.errors().contains("Invalid email"));
    }
    
    @Test
    @DisplayName("FP: Underage user is rejected")
    void testUnderage() {
        User user = new User("bob@example.com", "StrongPass1!", 12);
        
        ValidationResult result = ValidationPipeline.validate(user);
        
        assertFalse(result.isValid());
        assertTrue(result.errors().stream()
            .anyMatch(e -> e.contains("Age must be at least")));
    }
    
    @Test
    @DisplayName("FP: Weak password is rejected")
    void testWeakPassword() {
        User user = new User("bob@example.com", "weak", 25);
        
        ValidationResult result = ValidationPipeline.validate(user);
        
        assertFalse(result.isValid());
        assertTrue(result.errors().stream()
            .anyMatch(e -> e.contains("Password")));
    }
    
    @Test
    @DisplayName("FP: Multiple validation errors are collected")
    void testMultipleErrors() {
        User user = new User("bad-email", "weak", 10);
        
        ValidationResult result = ValidationPipeline.validate(user);
        
        assertFalse(result.isValid());
        assertTrue(result.errors().size() >= 2);
    }
    
    @Test
    @DisplayName("FP: Parallel validation produces same results")
    void testParallelValidation() {
        User validUser = new User("test@example.com", "StrongPass1!", 30);
        User invalidUser = new User("bad", "weak", 5);
        
        ValidationResult seqValid = ValidationPipeline.validate(validUser);
        ValidationResult parValid = ValidationPipeline.validateParallel(validUser);
        
        ValidationResult seqInvalid = ValidationPipeline.validate(invalidUser);
        ValidationResult parInvalid = ValidationPipeline.validateParallel(invalidUser);
        
        assertEquals(seqValid.isValid(), parValid.isValid());
        assertEquals(seqInvalid.isValid(), parInvalid.isValid());
    }
    
    @Test
    @DisplayName("FP: Batch validation works correctly")
    void testBatchValidation() {
        List<User> users = List.of(
            new User("good@example.com", "StrongPass1!", 25),
            new User("bad-email", "weak", 10),
            new User("another@example.com", "AnotherPass1!", 40)
        );
        
        List<ValidationResult> results = ValidationPipeline.validateBatch(users);
        
        assertEquals(3, results.size());
        assertTrue(results.get(0).isValid());
        assertFalse(results.get(1).isValid());
        assertTrue(results.get(2).isValid());
    }
    
    // ==================== OOP VALIDATION TESTS ====================
    
    @Test
    @DisplayName("OOP: Valid user passes chain validation")
    void testOopValidUser() {
        User user = new User("alice@example.com", "StrongPass1!", 25);
        UserValidator validator = new UserValidator();
        
        ValidationResult result = validator.validate(user);
        
        assertTrue(result.isValid());
    }
    
    @Test
    @DisplayName("OOP: Invalid email rejected by chain")
    void testOopInvalidEmail() {
        User user = new User("invalid", "StrongPass1!", 25);
        UserValidator validator = new UserValidator();
        
        ValidationResult result = validator.validate(user);
        
        assertFalse(result.isValid());
        assertTrue(result.errors().contains("Invalid email"));
    }
    
    @Test
    @DisplayName("OOP: Fail-fast stops on first error")
    void testOopFailFast() {
        User user = new User("bad", "weak", 5);
        UserValidator validator = new UserValidator();
        
        ValidationResult failFast = validator.validateFailFast(user);
        ValidationResult collectAll = validator.validate(user);
        
        // Fail-fast should have fewer errors
        assertTrue(failFast.errors().size() <= collectAll.errors().size());
        assertFalse(failFast.isValid());
    }
    
    // ==================== COMPARISON TESTS ====================
    
    @Test
    @DisplayName("OOP and FP produce equivalent results for valid input")
    void testEquivalenceValidInput() {
        User user = new User("test@example.com", "ValidPass1!", 30);
        
        ValidationResult oopResult = new UserValidator().validate(user);
        ValidationResult fpResult = ValidationPipeline.validate(user);
        
        assertEquals(oopResult.isValid(), fpResult.isValid());
    }
    
    @Test
    @DisplayName("OOP and FP produce equivalent results for invalid input")
    void testEquivalenceInvalidInput() {
        User user = new User("bad", "weak", 5);
        
        ValidationResult oopResult = new UserValidator().validate(user);
        ValidationResult fpResult = ValidationPipeline.validate(user);
        
        assertEquals(oopResult.isValid(), fpResult.isValid());
        // Both should catch multiple errors
        assertTrue(oopResult.errors().size() >= 2);
        assertTrue(fpResult.errors().size() >= 2);
    }
    
    @ParameterizedTest
    @DisplayName("Parameterized validation tests")
    @CsvSource({
        "valid@email.com, StrongPass1!, 25, true",
        "invalid, StrongPass1!, 25, false",
        "valid@email.com, weak, 25, false",
        "valid@email.com, StrongPass1!, 10, false"
    })
    void testParameterizedValidation(String email, String password, int age, boolean expectedValid) {
        User user = new User(email, password, age);

        ValidationResult result = ValidationPipeline.validate(user);

        assertEquals(expectedValid, result.isValid());
    }

    @Test
    @DisplayName("FP: Null email is rejected")
    void testNullEmail() {
        User user = new User(null, "StrongPass1!", 25);

        ValidationResult result = ValidationPipeline.validate(user);

        assertFalse(result.isValid());
        assertTrue(result.errors().stream()
            .anyMatch(e -> e.toLowerCase().contains("email")));
    }

    @Test
    @DisplayName("FP: Empty password is rejected")
    void testEmptyPassword() {
        User user = new User("test@example.com", "", 25);

        ValidationResult result = ValidationPipeline.validate(user);

        assertFalse(result.isValid());
        assertTrue(result.errors().stream()
            .anyMatch(e -> e.toLowerCase().contains("password")));
    }
}
