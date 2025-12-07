package discount.oop;

import model.Invoice;
import model.Tier;

/**
 * Tier-based discount strategy.
 * GOLD: 15%, SILVER: 10%, BRONZE: 0%
 */
public class TierDiscount implements DiscountStrategy {
    
    @Override
    public double calculate(Invoice invoice) {
        return switch (invoice.getTier()) {
            case GOLD -> invoice.getTotal() * 0.15;
            case SILVER -> invoice.getTotal() * 0.10;
            case BRONZE -> 0.0;
        };
    }
}
