package discount.fp;

import model.Invoice;
import model.Tier;

import java.util.List;
import java.util.function.Function;

/**
 * Functional Programming approach to discount calculations.
 * Uses function composition instead of class hierarchy.
 * 
 * Demonstrates FP concepts: pure functions, immutability,
 * and higher-order functions (Urma, Fusco & Mycroft, 2014).
 */
public class DiscountPipeline {
    
    // Individual discount functions as pure lambdas
    public static final Function<Invoice, Double> tierDiscount = inv ->
        switch (inv.getTier()) {
            case GOLD -> inv.getTotal() * 0.15;
            case SILVER -> inv.getTotal() * 0.10;
            case BRONZE -> 0.0;
        };
    
    public static final Function<Invoice, Double> volumeDiscount = inv -> {
        double total = inv.getTotal();
        if (total >= 5000) return total * 0.10;
        if (total >= 1000) return total * 0.05;
        return 0.0;
    };
    
    public static final Function<Invoice, Double> seasonalDiscount = inv ->
        inv.getTotal() * 0.03; // 3% seasonal promo
    
    public static final Function<Invoice, Double> referralDiscount = inv ->
        inv.isReferral() ? inv.getTotal() * 0.05 : 0.0;
    
    // List of all discount functions
    private static final List<Function<Invoice, Double>> allDiscounts = List.of(
        tierDiscount,
        volumeDiscount,
        seasonalDiscount,
        referralDiscount
    );
    
    /**
     * Applies all discounts and returns the maximum.
     */
    public static double applyMaxDiscount(Invoice invoice) {
        return allDiscounts.stream()
            .mapToDouble(f -> f.apply(invoice))
            .max()
            .orElse(0.0);
    }
    
    /**
     * Parallel version using parallel streams.
     */
    public static double applyMaxDiscountParallel(Invoice invoice) {
        return allDiscounts.parallelStream()
            .mapToDouble(f -> f.apply(invoice))
            .max()
            .orElse(0.0);
    }
    
    /**
     * Applies all discounts cumulatively.
     */
    public static double applyCumulativeDiscount(Invoice invoice) {
        double total = allDiscounts.stream()
            .mapToDouble(f -> f.apply(invoice))
            .sum();
        return Math.min(total, invoice.getTotal());
    }
    
    /**
     * Higher-order function: combine multiple discount functions
     * and return the one yielding maximum discount.
     */
    @SafeVarargs
    public static Function<Invoice, Double> maxOf(Function<Invoice, Double>... discounts) {
        return invoice -> List.of(discounts).stream()
            .mapToDouble(f -> f.apply(invoice))
            .max()
            .orElse(0.0);
    }
    
    /**
     * Convenience method matching the interface expected by tests.
     */
    public static double applyDiscounts(Invoice invoice) {
        return applyMaxDiscount(invoice);
    }
}
