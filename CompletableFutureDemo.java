
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class CompletableFutureDemo {

    // Dedicated executor instead of sharing commonPool
    private static final ExecutorService executor =
            Executors.newFixedThreadPool(5);

    public static void main(String[] args) {

        try {
            // 1. Creating CompletableFuture
            basicCreation();

            // 2. runAsync vs supplyAsync
            asyncMethods();

            // 3. thenApply, thenAccept, thenRun
            chainingMethods();

            // 4. Async variants
            asyncVariants();

            // 5. thenCompose - dependent operations
            composeExample();

            // 6. thenCombine - independent operations
            combineExample();

            // 7. allOf - wait for all futures
            allOfExample();

            // 8. anyOf - first completed future
            anyOfExample();

            // 9. Exception handling
            exceptionHandling();

            // 10. get vs join
            getVsJoin();

            // 11. Custom executor
            customExecutorExample();

            // 12. Manual completion
            manualCompletion();

            // 13. Cancellation
            cancellationExample();

            // 14. Timeout (Java 9+)
            timeoutExample();

            // 15. Java 8 stream integration
            streamExample();

        } finally {
            executor.shutdown();
        }
    }

    // --------------------------------------------------
    // 1. BASIC CREATION
    // --------------------------------------------------

    static void basicCreation() {

        System.out.println("\n--- BASIC CREATION ---");

        // Creates an already completed Future
        CompletableFuture<String> completed =
                CompletableFuture.completedFuture("Hello");

        System.out.println(completed.join());
    }

    // --------------------------------------------------
    // 2. runAsync vs supplyAsync
    // --------------------------------------------------

    static void asyncMethods() {

        System.out.println("\n--- ASYNC METHODS ---");

        // runAsync: No return value
        CompletableFuture<Void> task1 =
                CompletableFuture.runAsync(() -> {
                    System.out.println(
                            "Sending email: " +
                                    Thread.currentThread().getName()
                    );
                }, executor);

        // supplyAsync: Returns a value
        CompletableFuture<String> task2 =
                CompletableFuture.supplyAsync(() -> {
                    return "Customer details fetched";
                }, executor);

        task1.join();

        System.out.println(task2.join());
    }

    // --------------------------------------------------
    // 3. thenApply, thenAccept, thenRun
    // --------------------------------------------------

    static void chainingMethods() {

        System.out.println("\n--- CHAINING METHODS ---");

        // thenApply: Transform result (map)
        CompletableFuture<Integer> applyFuture =
                CompletableFuture.supplyAsync(() -> "Hello")
                        .thenApply(String::length);

        System.out.println("thenApply: " +
                applyFuture.join());

        // thenAccept: Consume result, no return
        CompletableFuture<Void> acceptFuture =
                CompletableFuture.supplyAsync(() -> "Manish")
                        .thenAccept(name ->
                                System.out.println(
                                        "thenAccept: " + name
                                )
                        );

        acceptFuture.join();

        // thenRun: Does not receive previous result
        CompletableFuture<Void> runFuture =
                CompletableFuture.supplyAsync(() -> "Hello")
                        .thenRun(() ->
                                System.out.println(
                                        "thenRun: Task completed"
                                )
                        );

        runFuture.join();
    }

    // --------------------------------------------------
    // 4. ASYNC VARIANTS
    // --------------------------------------------------

    static void asyncVariants() {

        System.out.println("\n--- ASYNC VARIANTS ---");

        CompletableFuture<String> future =
                CompletableFuture.supplyAsync(() -> {
                    System.out.println(
                            "Supplier: " +
                                    Thread.currentThread().getName()
                    );
                    return "Hello";
                }, executor);

        // Non-async: May execute on completing thread
        CompletableFuture<String> normal =
                future.thenApply(value -> {
                    System.out.println(
                            "thenApply: " +
                                    Thread.currentThread().getName()
                    );
                    return value + " World";
                });

        // Async: Scheduled using default async executor
        CompletableFuture<String> async =
                future.thenApplyAsync(value -> {
                    System.out.println(
                            "thenApplyAsync: " +
                                    Thread.currentThread().getName()
                    );
                    return value + " Java";
                });

        // Async with explicitly supplied executor
        CompletableFuture<String> custom =
                future.thenApplyAsync(
                        value -> value + " Custom Executor",
                        executor
                );

        System.out.println(normal.join());
        System.out.println(async.join());
        System.out.println(custom.join());
    }

    // --------------------------------------------------
    // 5. thenCompose - DEPENDENT OPERATIONS
    // --------------------------------------------------

    static void composeExample() {

        System.out.println("\n--- THEN COMPOSE ---");

        CompletableFuture<String> customerFuture =
                CompletableFuture.supplyAsync(
                        () -> fetchCustomer(),
                        executor
                );

        // Account fetch depends on customer result
        CompletableFuture<String> accountFuture =
                customerFuture.thenCompose(customer ->
                        CompletableFuture.supplyAsync(
                                () -> fetchAccount(customer),
                                executor
                        )
                );

        System.out.println(accountFuture.join());
    }

    static String fetchCustomer() {
        return "Customer-101";
    }

    static String fetchAccount(String customer) {
        return "Account for " + customer;
    }

    // --------------------------------------------------
    // 6. thenCombine - INDEPENDENT OPERATIONS
    // --------------------------------------------------

    static void combineExample() {

        System.out.println("\n--- THEN COMBINE ---");

        CompletableFuture<String> customer =
                CompletableFuture.supplyAsync(
                        () -> "Manish",
                        executor
                );

        CompletableFuture<String> account =
                CompletableFuture.supplyAsync(
                        () -> "ACC-123",
                        executor
                );

        CompletableFuture<String> combined =
                customer.thenCombine(
                        account,
                        (c, a) -> c + " : " + a
                );

        System.out.println(combined.join());
    }

    // --------------------------------------------------
    // 7. allOf - WAIT FOR ALL
    // --------------------------------------------------

    static void allOfExample() {

        System.out.println("\n--- ALLOF ---");

        CompletableFuture<String> f1 =
                CompletableFuture.supplyAsync(
                        () -> "Customer",
                        executor
                );

        CompletableFuture<String> f2 =
                CompletableFuture.supplyAsync(
                        () -> "Account",
                        executor
                );

        CompletableFuture<String> f3 =
                CompletableFuture.supplyAsync(
                        () -> "Transaction",
                        executor
                );

        // Returns CompletableFuture<Void>
        CompletableFuture<Void> all =
                CompletableFuture.allOf(f1, f2, f3);

        all.join();

        // Retrieve individual results
        List<String> results = Arrays.asList(
                f1.join(),
                f2.join(),
                f3.join()
        );

        System.out.println(results);
    }

    // --------------------------------------------------
    // 8. anyOf - FIRST COMPLETED
    // --------------------------------------------------

    static void anyOfExample() {

        System.out.println("\n--- ANYOF ---");

        CompletableFuture<String> f1 =
                CompletableFuture.supplyAsync(() -> {
                    sleep(2000);
                    return "Service 1";
                }, executor);

        CompletableFuture<String> f2 =
                CompletableFuture.supplyAsync(() -> {
                    sleep(500);
                    return "Service 2";
                }, executor);

        CompletableFuture<Object> first =
                CompletableFuture.anyOf(f1, f2);

        System.out.println(first.join());
    }

    // --------------------------------------------------
    // 9. EXCEPTION HANDLING
    // --------------------------------------------------

    static void exceptionHandling() {

        System.out.println("\n--- EXCEPTION HANDLING ---");

        // exceptionally: Recover from exception
        CompletableFuture<Object> future1 =
                CompletableFuture.supplyAsync(() -> {
                            throw new RuntimeException("API failed");
                        })
                        .exceptionally(ex -> {
                            System.out.println(
                                    "exceptionally: " + ex.getMessage()
                            );
                            return "Fallback response";
                        });

        System.out.println(future1.join());

        // handle: Handles both success and failure
        CompletableFuture<String> future2 =
                CompletableFuture.supplyAsync(() -> "Success")
                        .handle((result, ex) -> {
                            if (ex != null) {
                                return "Fallback";
                            }
                            return result;
                        });

        System.out.println("handle: " + future2.join());

        // whenComplete: Observe completion
        CompletableFuture<String> future3 =
                CompletableFuture.supplyAsync(() -> "Completed")
                        .whenComplete((result, ex) -> {
                            if (ex != null) {
                                System.out.println("Failed");
                            } else {
                                System.out.println(
                                        "whenComplete: " + result
                                );
                            }
                        });

        System.out.println(future3.join());
    }

    // --------------------------------------------------
    // 10. get() vs join()
    // --------------------------------------------------

    static void getVsJoin() {

        System.out.println("\n--- GET VS JOIN ---");

        CompletableFuture<String> future =
                CompletableFuture.supplyAsync(
                        () -> "Hello",
                        executor
                );

        try {
            // get(): Checked exceptions
            System.out.println("get: " + future.get());

            // join(): Unchecked CompletionException
            System.out.println("join: " + future.join());

            // get with timeout
            System.out.println(
                    "get with timeout: " +
                            future.get(2, TimeUnit.SECONDS)
            );

            // getNow: Return result if available,
            // otherwise return supplied fallback
            System.out.println(
                    "getNow: " + future.getNow("Not ready")
            );

        } catch (InterruptedException | ExecutionException |
                 TimeoutException ex) {
            Thread.currentThread().interrupt();
            ex.printStackTrace();
        }
    }

    // --------------------------------------------------
    // 11. CUSTOM EXECUTOR
    // --------------------------------------------------

    static void customExecutorExample() {

        System.out.println("\n--- CUSTOM EXECUTOR ---");

        ExecutorService customExecutor =
                Executors.newFixedThreadPool(2);

        try {
            CompletableFuture<String> future =
                    CompletableFuture.supplyAsync(() -> {
                        System.out.println(
                                Thread.currentThread().getName()
                        );
                        return "Custom executor result";
                    }, customExecutor);

            System.out.println(future.join());

        } finally {
            customExecutor.shutdown();
        }
    }

    // --------------------------------------------------
    // 12. MANUAL COMPLETION
    // --------------------------------------------------

    static void manualCompletion() {

        System.out.println("\n--- MANUAL COMPLETION ---");

        CompletableFuture<String> future =
                new CompletableFuture<>();

        // Manually complete the Future
        future.complete("Manually completed");

        System.out.println(future.join());

        // Complete exceptionally
        CompletableFuture<String> failed =
                new CompletableFuture<>();

        failed.completeExceptionally(
                new RuntimeException("Manual failure")
        );

        failed.exceptionally(ex -> "Recovered").join();
    }

    // --------------------------------------------------
    // 13. CANCELLATION
    // --------------------------------------------------

    static void cancellationExample() {

        System.out.println("\n--- CANCELLATION ---");

        CompletableFuture<String> future =
                new CompletableFuture<>();

        boolean cancelled = future.cancel(true);

        System.out.println("Cancelled: " + cancelled);
        System.out.println("Is cancelled: " + future.isCancelled());
        System.out.println("Is done: " + future.isDone());
    }

    // --------------------------------------------------
    // 14. TIMEOUT - JAVA 9+
    // --------------------------------------------------

    static void timeoutExample() {

        System.out.println("\n--- TIMEOUT (JAVA 9+) ---");

        // orTimeout: Complete exceptionally after timeout
        CompletableFuture<String> future1 =
                new CompletableFuture<>();

        future1.orTimeout(1, TimeUnit.SECONDS);

        future1.exceptionally(ex -> {
            System.out.println("Request timed out");
            return "Timeout fallback";
        }).join();

        // completeOnTimeout: Complete normally with fallback
        CompletableFuture<String> future2 =
                new CompletableFuture<>();

        future2.completeOnTimeout(
                "Default response",
                1,
                TimeUnit.SECONDS
        );

        System.out.println(future2.join());
    }

    // --------------------------------------------------
    // 15. JAVA STREAM INTEGRATION
    // --------------------------------------------------

    static void streamExample() {

        System.out.println("\n--- STREAM INTEGRATION ---");

        List<String> customers =
                Arrays.asList("John", "David", "Manish");

        List<CompletableFuture<String>> futures =
                customers.stream()
                        .map(customer ->
                                CompletableFuture.supplyAsync(
                                        () -> customer.toUpperCase(),
                                        executor
                                )
                        )
                        .collect(Collectors.toList());

        // Wait for all operations
        CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        ).join();

        // Collect results
        List<String> results =
                futures.stream()
                        .map(CompletableFuture::join)
                        .collect(Collectors.toList());

        System.out.println(results);
    }

    // --------------------------------------------------
    // UTILITY
    // --------------------------------------------------

    static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(ex);
        }
    }
}
