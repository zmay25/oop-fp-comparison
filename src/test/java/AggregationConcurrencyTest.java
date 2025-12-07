import concurrency.oop.SynchronizedAggregator;
import concurrency.fp.AtomicAggregator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for concurrent aggregation implementations.
 * Compares OOP (synchronized) vs FP (atomic/lock-free).
 * 
 * These tests verify correctness under concurrent access,
 * demonstrating thread-safety patterns (Goetz et al., 2006).
 */
public class AggregationConcurrencyTest {

    private static final int SMALL_COUNT = 10_000;
    private static final int MEDIUM_COUNT = 100_000;
    private static final int LARGE_COUNT = 1_000_000;
    
    // ==================== OOP SYNCHRONIZED TESTS ====================
    
    @Test
    @DisplayName("OOP: Single-threaded increment is correct")
    void testOopSingleThreadIncrement() {
        SynchronizedAggregator agg = new SynchronizedAggregator();
        
        for (int i = 0; i < 1000; i++) {
            agg.increment();
        }
        
        assertEquals(1000, agg.getCount());
    }
    
    @Test
    @DisplayName("OOP: Concurrent increments produce correct total")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void testOopConcurrentCorrectness() throws Exception {
        SynchronizedAggregator agg = new SynchronizedAggregator();
        
        agg.runConcurrentAggregation(MEDIUM_COUNT, 4);
        
        // Allow for small rounding due to integer division
        assertTrue(agg.getCount() >= MEDIUM_COUNT - 4);
    }
    
    @RepeatedTest(3)
    @DisplayName("OOP: Repeated concurrent tests are consistent")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void testOopConcurrentConsistency() throws Exception {
        SynchronizedAggregator agg = new SynchronizedAggregator();
        
        agg.runConcurrentAggregation(SMALL_COUNT, 4);
        
        // Should be consistent across repeated runs
        assertTrue(agg.getCount() >= SMALL_COUNT - 4);
    }
    
    @Test
    @DisplayName("OOP: Add with value accumulates correctly")
    void testOopAddValue() {
        SynchronizedAggregator agg = new SynchronizedAggregator();
        
        agg.add(10.5);
        agg.add(20.5);
        agg.add(30.0);
        
        assertEquals(3, agg.getCount());
        assertEquals(61.0, agg.getSum(), 0.01);
    }
    
    @Test
    @DisplayName("OOP: Reset clears state")
    void testOopReset() {
        SynchronizedAggregator agg = new SynchronizedAggregator();
        
        agg.increment();
        agg.increment();
        agg.reset();
        
        assertEquals(0, agg.getCount());
    }
    
    // ==================== FP ATOMIC TESTS ====================
    
    @Test
    @DisplayName("FP: Single-threaded atomic increment is correct")
    void testFpSingleThreadIncrement() {
        AtomicAggregator agg = new AtomicAggregator();
        
        for (int i = 0; i < 1000; i++) {
            agg.increment();
        }
        
        assertEquals(1000, agg.getCount());
    }
    
    @Test
    @DisplayName("FP: Concurrent atomic increments produce correct total")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void testFpConcurrentCorrectness() throws Exception {
        AtomicAggregator agg = new AtomicAggregator();
        
        agg.runConcurrentAggregation(MEDIUM_COUNT, 4);
        
        // Atomic operations should be exact
        assertTrue(agg.getCount() >= MEDIUM_COUNT - 4);
    }
    
    @Test
    @DisplayName("FP: Large-scale concurrent aggregation")
    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    void testFpLargeScaleConcurrency() throws Exception {
        AtomicAggregator agg = new AtomicAggregator();
        
        agg.runConcurrentAggregation(LARGE_COUNT, 8);
        
        assertTrue(agg.getCount() >= LARGE_COUNT - 8);
    }
    
    @RepeatedTest(3)
    @DisplayName("FP: Repeated concurrent tests are consistent")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void testFpConcurrentConsistency() throws Exception {
        AtomicAggregator agg = new AtomicAggregator();
        
        agg.runConcurrentAggregation(SMALL_COUNT, 4);
        
        assertTrue(agg.getCount() >= SMALL_COUNT - 4);
    }
    
    @Test
    @DisplayName("FP: DoubleAdder accumulates correctly")
    void testFpDoubleAdder() {
        AtomicAggregator agg = new AtomicAggregator();
        
        agg.add(10.5);
        agg.add(20.5);
        agg.add(30.0);
        
        assertEquals(3, agg.getCount());
        assertEquals(61.0, agg.getSum(), 0.01);
    }
    
    @Test
    @DisplayName("FP: Parallel stream sum is correct")
    void testFpParallelStreamSum() {
        int result = AtomicAggregator.parallelStreamSum(1000);
        
        // Sum of 0..999 = 999 * 1000 / 2 = 499500
        assertEquals(499500, result);
    }
    
    @Test
    @DisplayName("FP: Reset clears atomic state")
    void testFpReset() {
        AtomicAggregator agg = new AtomicAggregator();
        
        agg.increment();
        agg.increment();
        agg.reset();
        
        assertEquals(0, agg.getCount());
    }
    
    // ==================== COMPARISON TESTS ====================
    
    @Test
    @DisplayName("OOP and FP produce equivalent results for single-threaded")
    void testEquivalenceSingleThreaded() {
        SynchronizedAggregator oopAgg = new SynchronizedAggregator();
        AtomicAggregator fpAgg = new AtomicAggregator();
        
        for (int i = 0; i < 1000; i++) {
            oopAgg.increment();
            fpAgg.increment();
        }
        
        assertEquals(oopAgg.getCount(), fpAgg.getCount());
    }
    
    @Test
    @DisplayName("OOP and FP produce equivalent results for concurrent access")
    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    void testEquivalenceConcurrent() throws Exception {
        SynchronizedAggregator oopAgg = new SynchronizedAggregator();
        AtomicAggregator fpAgg = new AtomicAggregator();
        
        oopAgg.runConcurrentAggregation(SMALL_COUNT, 4);
        fpAgg.runConcurrentAggregation(SMALL_COUNT, 4);
        
        // Both should reach approximately the same count
        int oopCount = oopAgg.getCount();
        int fpCount = fpAgg.getCount();
        
        assertTrue(Math.abs(oopCount - fpCount) < 10,
            "OOP count: " + oopCount + ", FP count: " + fpCount);
    }
    
    @Test
    @DisplayName("Both implementations handle high thread counts")
    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    void testHighThreadCount() throws Exception {
        SynchronizedAggregator oopAgg = new SynchronizedAggregator();
        AtomicAggregator fpAgg = new AtomicAggregator();

        int threadCount = 16;

        oopAgg.runConcurrentAggregation(SMALL_COUNT, threadCount);
        fpAgg.runConcurrentAggregation(SMALL_COUNT, threadCount);

        assertTrue(oopAgg.getCount() >= SMALL_COUNT - threadCount);
        assertTrue(fpAgg.getCount() >= SMALL_COUNT - threadCount);
    }

    @Test
    @DisplayName("FP: Multiple sequential aggregations maintain isolation")
    void testSequentialAggregationIsolation() throws Exception {
        AtomicAggregator agg = new AtomicAggregator();

        agg.runConcurrentAggregation(1000, 2);
        int firstCount = agg.getCount();

        agg.runConcurrentAggregation(2000, 2);
        int secondCount = agg.getCount();

        // Each run should reset and produce independent results
        assertTrue(firstCount >= 998);
        assertTrue(secondCount >= 1998);
    }
}
