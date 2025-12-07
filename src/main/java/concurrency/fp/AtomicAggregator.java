package concurrency.fp;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.DoubleAdder;
import java.util.stream.IntStream;

/**
 * Functional Programming approach to concurrent aggregation.
 * Uses atomic operations and immutable patterns.
 * 
 * Lock-free algorithms scale better than synchronized blocks
 * at high thread counts (Goetz et al., 2006).
 */
public class AtomicAggregator {
    
    private final AtomicInteger count = new AtomicInteger(0);
    private final DoubleAdder sum = new DoubleAdder();
    
    /**
     * Lock-free increment using atomic CAS operation.
     */
    public void increment() {
        count.incrementAndGet();
    }
    
    /**
     * Lock-free add using DoubleAdder.
     */
    public void add(double value) {
        sum.add(value);
        count.incrementAndGet();
    }
    
    /**
     * Get current count.
     */
    public int getCount() {
        return count.get();
    }
    
    /**
     * Get current sum.
     */
    public double getSum() {
        return sum.sum();
    }
    
    /**
     * Reset state.
     */
    public void reset() {
        count.set(0);
        sum.reset();
    }
    
    /**
     * Run concurrent aggregation with specified thread count.
     */
    public void runConcurrentAggregation(int totalIncrements, int threadCount) throws InterruptedException {
        reset();
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        
        int incrementsPerThread = totalIncrements / threadCount;
        
        for (int t = 0; t < threadCount; t++) {
            executor.submit(() -> {
                for (int i = 0; i < incrementsPerThread; i++) {
                    increment();
                }
            });
        }
        
        executor.shutdown();
        executor.awaitTermination(60, TimeUnit.SECONDS);
    }
    
    /**
     * Parallel stream aggregation - pure FP approach.
     */
    public static int parallelStreamSum(int count) {
        return IntStream.range(0, count)
            .parallel()
            .reduce(0, Integer::sum);
    }
    
    /**
     * Convenience method matching expected interface.
     */
    public void runConcurrentAggregation(int totalIncrements) throws InterruptedException {
        runConcurrentAggregation(totalIncrements, Runtime.getRuntime().availableProcessors());
    }
}
