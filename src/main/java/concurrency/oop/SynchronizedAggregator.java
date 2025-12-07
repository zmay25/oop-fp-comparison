package concurrency.oop;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * OOP approach to concurrent aggregation using synchronized blocks.
 * Demonstrates traditional Java concurrency with locks.
 * 
 * This approach can suffer from lock contention at high thread counts
 * (Goetz et al., 2006).
 */
public class SynchronizedAggregator {
    
    private int count = 0;
    private double sum = 0.0;
    
    /**
     * Thread-safe increment using synchronized.
     */
    public synchronized void increment() {
        count++;
    }
    
    /**
     * Thread-safe add using synchronized.
     */
    public synchronized void add(double value) {
        sum += value;
        count++;
    }
    
    /**
     * Thread-safe getters.
     */
    public synchronized int getCount() {
        return count;
    }
    
    public synchronized double getSum() {
        return sum;
    }
    
    /**
     * Reset state.
     */
    public synchronized void reset() {
        count = 0;
        sum = 0.0;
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
     * Convenience method for single-threaded equivalent behavior.
     */
    public void runConcurrentAggregation(int totalIncrements) throws InterruptedException {
        runConcurrentAggregation(totalIncrements, Runtime.getRuntime().availableProcessors());
    }
}
