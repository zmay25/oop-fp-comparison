package discount.oop;

import model.Invoice;

import java.util.List;

/**
 * OOP Discount Engine using Strategy pattern.
 * Combines multiple discount strategies and applies the maximum.
 * 
 * Demonstrates classic OOP design patterns (Gamma et al., 1994)
 * for handling business rule composition.
 */
public class DiscountEngine {
    
    private final List<DiscountStrategy> strategies;
    
    public DiscountEngine() {
        this.strategies = List.of(
            new TierDiscount(),
            new VolumeDiscount()
        );
    }
    
    public DiscountEngine(List<DiscountStrategy> strategies) {
        this.strategies = List.copyOf(strategies);
    }
    
    /**
     * Applies all strategies and returns the maximum discount.
     */
    public double applyDiscounts(Invoice invoice) {
        double maxDiscount = 0.0;
        
        for (DiscountStrategy strategy : strategies) {
            double discount = strategy.calculate(invoice);
            if (discount > maxDiscount) {
                maxDiscount = discount;
            }
        }
        
        return maxDiscount;
    }
    
    /**
     * Applies all strategies and sums the discounts.
     */
    public double applyCumulativeDiscounts(Invoice invoice) {
        double totalDiscount = 0.0;
        
        for (DiscountStrategy strategy : strategies) {
            totalDiscount += strategy.calculate(invoice);
        }
        
        // Cap at invoice total
        return Math.min(totalDiscount, invoice.getTotal());
    }
    
    /**
     * Static convenience method for default engine.
     */
    public static double applyDiscounts(Invoice invoice, DiscountEngine engine) {
        return engine.applyDiscounts(invoice);
    }
}
