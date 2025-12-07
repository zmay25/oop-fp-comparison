import model.Invoice;
import model.Tier;
import discount.oop.DiscountEngine;
import discount.fp.DiscountPipeline;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for discount engine implementations.
 * Compares OOP (Strategy pattern) vs FP (function composition).
 */
public class DiscountEngineTest {

    // ==================== OOP DISCOUNT TESTS ====================
    
    @Test
    @DisplayName("OOP: Gold tier receives 15% discount")
    void testGoldTierDiscount() {
        Invoice invoice = new Invoice(Tier.GOLD, 1000.0);
        DiscountEngine engine = new DiscountEngine();
        
        double discount = engine.applyDiscounts(invoice);
        
        assertEquals(150.0, discount, 0.01);
    }
    
    @Test
    @DisplayName("OOP: Silver tier receives 10% discount")
    void testSilverTierDiscount() {
        Invoice invoice = new Invoice(Tier.SILVER, 1000.0);
        DiscountEngine engine = new DiscountEngine();
        
        double discount = engine.applyDiscounts(invoice);
        
        assertEquals(100.0, discount, 0.01);
    }
    
    @Test
    @DisplayName("OOP: Bronze tier with high volume gets volume discount")
    void testBronzeVolumeDiscount() {
        Invoice invoice = new Invoice(Tier.BRONZE, 5000.0);
        DiscountEngine engine = new DiscountEngine();
        
        double discount = engine.applyDiscounts(invoice);
        
        // Volume discount: 10% of $5000 = $500
        assertEquals(500.0, discount, 0.01);
    }
    
    @Test
    @DisplayName("OOP: Maximum discount is selected")
    void testMaxDiscountSelection() {
        // Gold tier (15%) vs Volume (10%) - Gold wins
        Invoice invoice = new Invoice(Tier.GOLD, 5000.0);
        DiscountEngine engine = new DiscountEngine();
        
        double discount = engine.applyDiscounts(invoice);
        
        // Gold 15% = $750, Volume 10% = $500, max = $750
        assertEquals(750.0, discount, 0.01);
    }
    
    @Test
    @DisplayName("OOP: Cumulative discounts are summed")
    void testCumulativeDiscounts() {
        Invoice invoice = new Invoice(Tier.GOLD, 5000.0);
        DiscountEngine engine = new DiscountEngine();
        
        double discount = engine.applyCumulativeDiscounts(invoice);
        
        // Gold 15% = $750 + Volume 10% = $500 = $1250
        assertEquals(1250.0, discount, 0.01);
    }
    
    // ==================== FP DISCOUNT TESTS ====================
    
    @Test
    @DisplayName("FP: Gold tier discount function")
    void testFpGoldTierDiscount() {
        Invoice invoice = new Invoice(Tier.GOLD, 1000.0);
        
        double discount = DiscountPipeline.tierDiscount.apply(invoice);
        
        assertEquals(150.0, discount, 0.01);
    }
    
    @Test
    @DisplayName("FP: Volume discount function")
    void testFpVolumeDiscount() {
        Invoice invoice = new Invoice(Tier.BRONZE, 5000.0);
        
        double discount = DiscountPipeline.volumeDiscount.apply(invoice);
        
        assertEquals(500.0, discount, 0.01);
    }
    
    @Test
    @DisplayName("FP: Referral discount applied when flag set")
    void testFpReferralDiscount() {
        Invoice withReferral = new Invoice(Tier.BRONZE, 1000.0, 1, true);
        Invoice noReferral = new Invoice(Tier.BRONZE, 1000.0, 1, false);
        
        double withRef = DiscountPipeline.referralDiscount.apply(withReferral);
        double noRef = DiscountPipeline.referralDiscount.apply(noReferral);
        
        assertEquals(50.0, withRef, 0.01);  // 5% of $1000
        assertEquals(0.0, noRef, 0.01);
    }
    
    @Test
    @DisplayName("FP: Max discount pipeline")
    void testFpMaxDiscount() {
        Invoice invoice = new Invoice(Tier.GOLD, 5000.0);
        
        double discount = DiscountPipeline.applyMaxDiscount(invoice);
        
        // Gold 15% = $750 is max
        assertEquals(750.0, discount, 0.01);
    }
    
    @Test
    @DisplayName("FP: Parallel max discount matches sequential")
    void testFpParallelEquivalence() {
        Invoice invoice = new Invoice(Tier.SILVER, 3000.0);
        
        double seqDiscount = DiscountPipeline.applyMaxDiscount(invoice);
        double parDiscount = DiscountPipeline.applyMaxDiscountParallel(invoice);
        
        assertEquals(seqDiscount, parDiscount, 0.01);
    }
    
    @Test
    @DisplayName("FP: Cumulative discount pipeline")
    void testFpCumulativeDiscount() {
        Invoice invoice = new Invoice(Tier.GOLD, 5000.0);
        
        double discount = DiscountPipeline.applyCumulativeDiscount(invoice);
        
        // Gold 15% + Volume 10% + Seasonal 3% = 28% = $1400
        assertTrue(discount > 1000);
    }
    
    @Test
    @DisplayName("FP: Higher-order maxOf combinator")
    void testFpMaxOfCombinator() {
        var combined = DiscountPipeline.maxOf(
            DiscountPipeline.tierDiscount,
            DiscountPipeline.volumeDiscount
        );
        
        Invoice invoice = new Invoice(Tier.GOLD, 5000.0);
        double discount = combined.apply(invoice);
        
        assertEquals(750.0, discount, 0.01);
    }
    
    // ==================== COMPARISON TESTS ====================
    
    @Test
    @DisplayName("OOP and FP produce equivalent tier discounts")
    void testEquivalenceTierDiscounts() {
        Invoice goldInvoice = new Invoice(Tier.GOLD, 1000.0);
        Invoice silverInvoice = new Invoice(Tier.SILVER, 1000.0);
        
        DiscountEngine oopEngine = new DiscountEngine();
        
        assertEquals(
            oopEngine.applyDiscounts(goldInvoice),
            DiscountPipeline.applyMaxDiscount(goldInvoice),
            0.01
        );
        
        assertEquals(
            oopEngine.applyDiscounts(silverInvoice),
            DiscountPipeline.applyMaxDiscount(silverInvoice),
            0.01
        );
    }
    
    @ParameterizedTest
    @DisplayName("Parameterized discount tests")
    @CsvSource({
        "GOLD, 1000.0, 150.0",
        "SILVER, 1000.0, 100.0",
        "BRONZE, 1000.0, 50.0",   // Volume: 5% for > $1000
        "GOLD, 5000.0, 750.0",
        "BRONZE, 5000.0, 500.0"   // Volume: 10% for > $5000
    })
    void testParameterizedDiscounts(Tier tier, double total, double expectedDiscount) {
        Invoice invoice = new Invoice(tier, total);
        DiscountEngine engine = new DiscountEngine();
        
        double discount = engine.applyDiscounts(invoice);
        
        assertEquals(expectedDiscount, discount, 0.01);
    }
    
    @Test
    @DisplayName("Zero total produces zero discount")
    void testZeroTotal() {
        Invoice invoice = new Invoice(Tier.GOLD, 0.0);

        double oopDiscount = new DiscountEngine().applyDiscounts(invoice);
        double fpDiscount = DiscountPipeline.applyMaxDiscount(invoice);

        assertEquals(0.0, oopDiscount, 0.01);
        assertEquals(0.0, fpDiscount, 0.01);
    }

    @Test
    @DisplayName("OOP: Small order below volume threshold gets tier discount only")
    void testSmallOrderTierOnly() {
        Invoice invoice = new Invoice(Tier.SILVER, 500.0);
        DiscountEngine engine = new DiscountEngine();

        double discount = engine.applyDiscounts(invoice);

        // Silver 10% of $500 = $50, no volume discount
        assertEquals(50.0, discount, 0.01);
    }

    @Test
    @DisplayName("FP: Negative total handled gracefully")
    void testNegativeTotal() {
        Invoice invoice = new Invoice(Tier.GOLD, -100.0);

        double discount = DiscountPipeline.applyMaxDiscount(invoice);

        // Should handle gracefully (negative discount or zero)
        assertTrue(discount <= 0);
    }
}
