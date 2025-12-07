package discount.oop;

import model.Invoice;

/**
 * Strategy pattern interface for discount calculations.
 * Demonstrates the Strategy design pattern (Gamma et al., 1994).
 */
public interface DiscountStrategy {
    double calculate(Invoice invoice);
}
