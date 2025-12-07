# OOP vs FP Java Comparison Study

## CSCI 5448 Graduate Research Project

**Authors:** Zachary Malen and Kushagra Sinha  
**Institution:** University of Colorado Boulder  
**Course:** CSCI 5448 — Object-Oriented Analysis & Design

---

## Project Overview

This repository contains the code artifacts for our research paper: *"Comparative Study between Object-Oriented Programming and Functional Programming in Java"*.

The project implements three case studies comparing OOP and FP paradigms:
1. **Validation Pipeline** - Input validation using Chain-of-Responsibility (OOP) vs. Function Composition (FP)
2. **Discount Engine** - Business rules using Strategy Pattern (OOP) vs. Composable Functions (FP)
3. **Concurrency Aggregation** - Thread-safe operations using Synchronized Blocks (OOP) vs. Atomic Operations (FP)

---

## Dependencies

| Dependency | Version | Purpose |
|------------|---------|---------|
| Java | 21+ (tested on OpenJDK 24.0.2) | Runtime |
| Maven | 3.9+ | Build tool |
| JUnit 5 | 5.10.0 | Unit testing |
| JMH | 1.37 | Microbenchmarking |

### System Requirements

- **OS:** macOS, Linux, or Windows
- **RAM:** 8GB minimum (16GB+ recommended for benchmarks)
- **Disk:** 500MB for dependencies

---

## Build Instructions

### Prerequisites

1. Install Java 21 or later:
   ```bash
   # macOS (Homebrew)
   brew install openjdk@21
   
   # Ubuntu/Debian
   sudo apt install openjdk-21-jdk
   
   # Verify installation
   java -version
   ```

2. Install Maven:
   ```bash
   # macOS (Homebrew)
   brew install maven
   
   # Ubuntu/Debian
   sudo apt install maven
   
   # Verify installation
   mvn -version
   ```

### Building the Project

```bash
# Clone the repository
git clone https://github.com/<your-username>/oop-fp-comparison.git
cd oop-fp-comparison

# Compile the project
mvn clean compile

# Package into JAR (includes benchmark runner)
mvn package -DskipTests
```

---

## Test Instructions

### Run All Tests

```bash
# Run all unit tests
mvn test

# Run with verbose output
mvn test -Dtest=*Test -X
```

### Run Specific Test Classes

```bash
# Case Study 1: Validation Pipeline
mvn test -Dtest=ValidationPipelineTest

# Case Study 2: Discount Engine
mvn test -Dtest=DiscountEngineTest

# Case Study 3: Concurrency Aggregation
mvn test -Dtest=AggregationConcurrencyTest
```

### Expected Test Output

```
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0 - ValidationPipelineTest
[INFO] Tests run: 21, Failures: 0, Errors: 0, Skipped: 0 - DiscountEngineTest
[INFO] Tests run: 20, Failures: 0, Errors: 0, Skipped: 0 - AggregationConcurrencyTest
```

---

## Running Benchmarks

### Quick Benchmark Run

```bash
# Build the benchmark JAR
mvn package -DskipTests

# Run all benchmarks (takes ~10 minutes)
java -jar target/benchmarks.jar
```

### Custom Benchmark Options

```bash
# Run with specific iterations
java -jar target/benchmarks.jar -wi 5 -i 10 -f 1

# Run only validation benchmarks
java -jar target/benchmarks.jar ValidationBenchmark

# Output results to file
java -jar target/benchmarks.jar -rf json -rff results.json
```

### Benchmark Parameters

| Flag | Description | Default |
|------|-------------|---------|
| `-wi` | Warmup iterations | 5 |
| `-i` | Measurement iterations | 10 |
| `-f` | Forks (JVM restarts) | 1 |
| `-p datasetSize` | Dataset size | 100, 10000, 1000000 |

---

## Project Structure

```
oop-fp-comparison/
├── pom.xml                           # Maven configuration
├── README.md                         # This file
├── OOAD_Graduate_Project_Final_Paper.pdf  # Research paper
│
├── src/
│   ├── main/java/
│   │   ├── model/                    # Shared data models
│   │   │   ├── User.java
│   │   │   ├── ValidationResult.java
│   │   │   ├── Invoice.java
│   │   │   └── Tier.java
│   │   │
│   │   ├── validation/
│   │   │   ├── oop/                  # Chain-of-Responsibility pattern
│   │   │   │   ├── Validator.java
│   │   │   │   ├── EmailValidator.java
│   │   │   │   ├── AgeValidator.java
│   │   │   │   ├── PasswordValidator.java
│   │   │   │   └── UserValidator.java
│   │   │   └── fp/                   # Function composition
│   │   │       └── ValidationPipeline.java
│   │   │
│   │   ├── discount/
│   │   │   ├── oop/                  # Strategy pattern
│   │   │   │   ├── DiscountStrategy.java
│   │   │   │   ├── TierDiscount.java
│   │   │   │   ├── VolumeDiscount.java
│   │   │   │   └── DiscountEngine.java
│   │   │   └── fp/                   # Composable functions
│   │   │       └── DiscountPipeline.java
│   │   │
│   │   ├── concurrency/
│   │   │   ├── oop/                  # Synchronized blocks
│   │   │   │   └── SynchronizedAggregator.java
│   │   │   └── fp/                   # Atomic operations
│   │   │       └── AtomicAggregator.java
│   │   │
│   │   └── benchmarks/
│   │       └── ValidationBenchmark.java
│   │
│   └── test/java/
│       ├── ValidationPipelineTest.java
│       ├── DiscountEngineTest.java
│       └── AggregationConcurrencyTest.java
```

---

## Case Study Implementations

### Case Study 1: Validation Pipeline

**OOP Approach (Chain-of-Responsibility):**
```java
public class UserValidator implements Validator {
    private final List<Validator> validators = List.of(
        new EmailValidator(),
        new AgeValidator(),
        new PasswordValidator()
    );
    
    public ValidationResult validate(User user) {
        List<String> errors = new ArrayList<>();
        for (Validator v : validators) {
            ValidationResult result = v.validate(user);
            if (!result.isValid()) {
                errors.addAll(result.errors());
            }
        }
        return errors.isEmpty() ? ValidationResult.valid() : ValidationResult.errors(errors);
    }
}
```

**FP Approach (Function Composition):**
```java
public static ValidationResult validate(User user) {
    return allValidators.stream()
        .map(v -> v.apply(user))
        .filter(r -> !r.isValid())
        .flatMap(r -> r.errors().stream())
        .collect(toValidationResult());
}
```

### Case Study 2: Discount Engine

**OOP Approach (Strategy Pattern):**
```java
interface DiscountStrategy {
    double calculate(Invoice invoice);
}

class TierDiscount implements DiscountStrategy {
    public double calculate(Invoice inv) {
        return switch (inv.getTier()) {
            case GOLD -> inv.getTotal() * 0.15;
            case SILVER -> inv.getTotal() * 0.10;
            default -> 0;
        };
    }
}
```

**FP Approach (Composable Functions):**
```java
Function<Invoice, Double> tierDiscount = inv -> 
    switch(inv.getTier()) {
        case GOLD -> inv.getTotal() * 0.15;
        case SILVER -> inv.getTotal() * 0.10;
        default -> 0.0;
    };

Function<Invoice, Double> combined = maxOf(tierDiscount, volumeDiscount);
```

### Case Study 3: Concurrency Aggregation

**OOP Approach (Synchronized):**
```java
class SynchronizedAggregator {
    private int count = 0;
    public synchronized void increment() { count++; }
    public synchronized int get() { return count; }
}
```

**FP Approach (Atomic Operations):**
```java
AtomicInteger counter = new AtomicInteger(0);
counter.incrementAndGet(); // Lock-free CAS operation
```

---

## Benchmark Results

Tested on MacBook Air M4 (24GB RAM, macOS Tahoe 26.1, OpenJDK 24.0.2):

### Validation Pipeline Performance (ms)

| Dataset | OOP | FP Sequential | FP Parallel |
|---------|-----|---------------|-------------|
| 100 users | 0.001 ± 0.001 | 0.004 ± 0.001 | 0.014 ± 0.001 |
| 10K users | 0.126 ± 0.003 | 0.350 ± 0.013 | 0.146 ± 0.011 |
| 1M users | 13.458 ± 0.673 | 33.998 ± 0.515 | 34.212 ± 5.824 |

### Concurrency Scalability (ops/sec)

| Threads | OOP Synchronized | FP Atomic |
|---------|------------------|-----------|
| 1 | 8.1M | 7.9M |
| 4 | 5.3M | 11.2M |
| 8 | 2.7M | 14.5M |
| 16 | 1.9M | 13.4M |

---

## References

See the accompanying research paper (`OOAD_Graduate_Project_Final_Paper.pdf`) for complete citations. Key references:

- Gamma, E. et al. (1994). *Design Patterns*
- Goetz, B. et al. (2006). *Java Concurrency in Practice*
- Urma, R. et al. (2014). *Java 8 in Action*
- Mazinanian, D. et al. (2017). Understanding Lambda Expressions in Java (OOPSLA)
- Nanz, S. & Furia, C. (2015). Comparative Study in Rosetta Code (ICSE)

---

## License

This project is submitted as part of CSCI 5448 coursework at the University of Colorado Boulder.

© 2025 Zachary Malen and Kushagra Sinha. All rights reserved.
