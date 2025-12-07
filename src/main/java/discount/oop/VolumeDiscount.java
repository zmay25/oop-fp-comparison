package discount.oop;

import model.Invoice;

/**
 * Volume-based discount strategy.
 * Orders over $1000: 5%, over $5000: 10%
 */
public class VolumeDiscount implements DiscountStrategy {
    
    private static final double THRESHOLD_LOW = 1000.0;
    private static final double THRESHOLD_HIGH = 5000.0;
    
    @Override
    public double calculate(Invoice invoice) {
        double total = invoice.getTotal();
        
        if (total >= THRESHOLD_HIGH) {
            return total * 0.10;
        } else if (total >= THRESHOLD_LOW) {
            return total * 0.05;
        }
        return 0.0;
    }
}
