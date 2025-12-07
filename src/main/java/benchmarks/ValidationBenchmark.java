package benchmarks;

import model.User;
import model.Invoice;
import model.Tier;
import model.ValidationResult;
import validation.oop.UserValidator;
import validation.fp.ValidationPipeline;
import discount.oop.DiscountEngine;
import discount.fp.DiscountPipeline;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

/**
 * JMH Benchmarks for OOP vs FP comparison.
 * 
 * Measures performance differences between paradigms
 * following JMH best practices (Oracle, 2023).
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 10, time = 1)
@Fork(1)
public class ValidationBenchmark {

    @Param({"100", "10000", "1000000"})
    private int datasetSize;

    private List<User> users;
    private List<Invoice> invoices;
    private UserValidator oopValidator;
    private DiscountEngine oopDiscountEngine;

    @Setup
    public void setup() {
        Random rand = new Random(42); // Fixed seed for reproducibility
        
        // Generate mixed dataset: 70% valid, 30% invalid
        users = IntStream.range(0, datasetSize)
            .mapToObj(i -> {
                boolean valid = rand.nextDouble() < 0.7;
                if (valid) {
                    return new User(
                        "user" + i + "@example.com",
                        "ValidPass" + i + "!",
                        18 + rand.nextInt(50)
                    );
                } else {
                    return new User(
                        "invalid" + i,
                        "weak",
                        5 + rand.nextInt(10)
                    );
                }
            })
            .toList();

        invoices = IntStream.range(0, datasetSize)
            .mapToObj(i -> {
                Tier tier = Tier.values()[rand.nextInt(3)];
                double total = 100 + rand.nextDouble() * 10000;
                return new Invoice(tier, total);
            })
            .toList();

        oopValidator = new UserValidator();
        oopDiscountEngine = new DiscountEngine();
    }

    // ==================== VALIDATION BENCHMARKS ====================

    @Benchmark
    public List<ValidationResult> oopValidation() {
        return users.stream()
            .map(oopValidator::validate)
            .toList();
    }

    @Benchmark
    public List<ValidationResult> fpValidationSequential() {
        return ValidationPipeline.validateBatch(users);
    }

    @Benchmark
    public List<ValidationResult> fpValidationParallel() {
        return ValidationPipeline.validateBatchParallel(users);
    }

    // ==================== DISCOUNT BENCHMARKS ====================

    @Benchmark
    public List<Double> oopDiscount() {
        return invoices.stream()
            .map(oopDiscountEngine::applyDiscounts)
            .toList();
    }

    @Benchmark
    public List<Double> fpDiscountSequential() {
        return invoices.stream()
            .map(DiscountPipeline::applyMaxDiscount)
            .toList();
    }

    @Benchmark
    public List<Double> fpDiscountParallel() {
        return invoices.parallelStream()
            .map(DiscountPipeline::applyMaxDiscountParallel)
            .toList();
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
            .include(ValidationBenchmark.class.getSimpleName())
            .build();

        new Runner(opt).run();
    }
}
