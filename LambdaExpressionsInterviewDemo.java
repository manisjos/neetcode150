import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Java 8 Lambda Expressions — interview reference and runnable demo.
 *
 * Run with Java 8:
 *   javac LambdaExpressionsInterviewDemo.java
 *   java LambdaExpressionsInterviewDemo
 *
 * A lambda expression is an anonymous function that provides an implementation
 * for a functional interface (an interface with exactly one abstract method).
 * The target functional-interface type tells the compiler the lambda's
 * parameter and return types.
 *
 * Lambdas let us pass behaviour as data, reducing boilerplate compared with
 * anonymous inner classes. They are commonly used with Streams and callbacks.
 *
 * Implementation note:
 * The Java compiler typically emits invokedynamic linkage for lambdas. At
 * runtime, the JVM links the call site using LambdaMetafactory. A lambda is
 * therefore not simply an anonymous inner class written with shorter syntax.
 * Allocation/caching details are JVM implementation choices; do not assume
 * every lambda always creates a new object or is always reused.
 *
 * Functional-interface rules:
 * - Exactly one abstract method (SAM: Single Abstract Method).
 * - Any number of default and static methods are allowed.
 * - Methods matching public methods of Object do not add another SAM.
 * - @FunctionalInterface is optional, but asks the compiler to verify the rule.
 *
 * Captured local variables must be final or effectively final. The reference
 * cannot be reassigned, although the referenced object may still be mutable.
 * That does NOT make a mutable object thread-safe.
 *
 * `this` inside a lambda refers to the enclosing instance; a lambda does not
 * introduce a new `this` scope as an anonymous inner class does.
 */
public class LambdaExpressionsInterviewDemo {

    public static void main(String[] args) {
        demonstratePredicate();
        demonstrateFunction();
        demonstrateConsumer();
        demonstrateSupplier();
        demonstrateCompositionAndMethodReferences();
        demonstrateVariableCapture();
        demonstrateEmployeeUseCases();
    }

    /*
     * 1. PREDICATE<T>
     *
     * Abstract method: boolean test(T value)
     * Input: one value of type T
     * Output: boolean
     * Typical use: filtering and validation conditions.
     */
    private static void demonstratePredicate() {
        System.out.println("\n--- Predicate<T> ---");

        Predicate<Integer> isEven = number -> number % 2 == 0;

        System.out.println("10 is even: " + isEven.test(10)); // true
        System.out.println("7 is even: " + isEven.test(7));   // false

        // Predicate composition: and(), or(), negate().
        Predicate<Integer> isPositive = number -> number > 0;
        Predicate<Integer> isPositiveAndEven = isPositive.and(isEven);

        System.out.println("8 is positive and even: "
                + isPositiveAndEven.test(8)); // true
        System.out.println("8 is not positive: "
                + isPositive.negate().test(8)); // false

        // BiPredicate accepts two input values and returns a boolean.
        BiPredicate<String, Integer> nameHasLength =
                (name, minimumLength) -> name.length() >= minimumLength;

        System.out.println("Nationwide has at least 5 chars: "
                + nameHasLength.test("Nationwide", 5)); // true
    }

    /*
     * 2. FUNCTION<T, R>
     *
     * Abstract method: R apply(T value)
     * Input: T
     * Output: R
     * Typical use: transforming one value into another (mapping).
     */
    private static void demonstrateFunction() {
        System.out.println("\n--- Function<T, R> ---");

        Function<String, Integer> stringLength = value -> value.length();
        System.out.println("Length of Java: "
                + stringLength.apply("Java")); // 4

        // A function can be composed with andThen() and compose().
        Function<Integer, Integer> multiplyByTwo = number -> number * 2;
        Function<Integer, Integer> addTen = number -> number + 10;

        // andThen: this function first, then the supplied function.
        System.out.println("andThen result: "
                + multiplyByTwo.andThen(addTen).apply(5)); // (5*2)+10 = 20

        // compose: supplied function first, then this function.
        System.out.println("compose result: "
                + multiplyByTwo.compose(addTen).apply(5)); // (5+10)*2 = 30

        // BiFunction accepts two inputs and returns a result.
        BiFunction<Integer, Integer, Integer> add = (left, right) -> left + right;
        System.out.println("10 + 20 = " + add.apply(10, 20)); // 30
    }

    /*
     * 3. CONSUMER<T>
     *
     * Abstract method: void accept(T value)
     * Input: T
     * Output: none (void)
     * Typical use: performing an action, such as logging or sending a message.
     */
    private static void demonstrateConsumer() {
        System.out.println("\n--- Consumer<T> ---");

        Consumer<String> printMessage =
                message -> System.out.println("Message: " + message);

        printMessage.accept("Lambda consumer example");

        // Consumer composition: andThen() runs the first consumer, then the next.
        Consumer<String> printUppercase =
                value -> System.out.println("Uppercase: " + value.toUpperCase());

        printMessage.andThen(printUppercase).accept("Nationwide");

        // BiConsumer accepts two inputs and returns nothing.
        // Example: Map.forEach() uses a BiConsumer for key and value.
        Map<Integer, String> employees = Map.of(
                101, "Asha",
                102, "Ravi"
        );
        employees.forEach((id, name) ->
                System.out.println("Employee " + id + ": " + name));
    }

    /*
     * 4. SUPPLIER<T>
     *
     * Abstract method: T get()
     * Input: none
     * Output: T
     * Typical use: supplying a value lazily, generating a value, or providing
     * an object when requested. Calling get() invokes the supplier.
     */
    private static void demonstrateSupplier() {
        System.out.println("\n--- Supplier<T> ---");

        Supplier<String> greeting = () -> "Hello from Supplier";
        System.out.println(greeting.get());

        // The value is generated when get() is called, not when the supplier
        // variable is declared.
        Supplier<Long> currentTime = () -> System.currentTimeMillis();
        System.out.println("Current time: " + currentTime.get());

        // Supplier is also useful with APIs such as Optional.orElseGet().
        String configuredName = null;
        String name = configuredName != null
                ? configuredName
                : greeting.get();
        System.out.println("Fallback value: " + name);
    }

    /*
     * Method references are shorthand for lambdas that call an existing method.
     * Four common forms:
     * 1. Static method:             Integer::parseInt
     * 2. Particular object method:  System.out::println
     * 3. Arbitrary object method:   String::toUpperCase
     * 4. Constructor:               ArrayList::new
     */
    private static void demonstrateCompositionAndMethodReferences() {
        System.out.println("\n--- Method references ---");

        // Static method reference.
        Function<String, Integer> parseInteger = Integer::parseInt;
        System.out.println("Parsed value: " + parseInteger.apply("42"));

        // Particular object instance method reference.
        Consumer<String> printer = System.out::println;
        printer.accept("Printed through System.out::println");

        // Arbitrary instance method on an object of the given type.
        Function<String, String> uppercase = String::toUpperCase;
        System.out.println(uppercase.apply("java"));

        // Constructor reference.
        Supplier<List<String>> listFactory = ArrayList::new;
        List<String> names = listFactory.get();
        names.add("Asha");
        System.out.println("Created list: " + names);
    }

    /*
     * Variable capture:
     * A lambda may capture a local variable only if it is final or effectively
     * final (assigned once and not reassigned).
     *
     * The reference must not change, but the referenced object can be mutable.
     * This example is legal, but a mutable ArrayList is not automatically
     * thread-safe if multiple threads access it.
     */
    private static void demonstrateVariableCapture() {
        System.out.println("\n--- Variable capture ---");

        int multiplier = 3; // effectively final

        Function<Integer, Integer> multiply =
                number -> number * multiplier;

        System.out.println("4 * 3 = " + multiply.apply(4));

        List<String> capturedNames = new ArrayList<>();
        Consumer<String> addName = capturedNames::add;
        addName.accept("Asha");
        addName.accept("Ravi");
        System.out.println("Captured mutable object: " + capturedNames);

        // Uncommenting the following line would cause a compilation error:
        // multiplier = 5;
        // because multiplier is captured by the lambda and is not effectively final.
    }

    /*
     * Enterprise-style example:
     * Predicate filters employees, Function maps/transforms values,
     * Consumer performs an action, and Supplier supplies a fallback value.
     */
    private static void demonstrateEmployeeUseCases() {
        System.out.println("\n--- Employee / enterprise example ---");

        List<Employee> employees = Arrays.asList(
                new Employee(101L, "Asha", "Technology", 1200000, true),
                new Employee(102L, "Ravi", "Finance", 900000, true),
                new Employee(103L, "Meera", "Technology", 1500000, false),
                new Employee(104L, "Kabir", "Finance", 1300000, true)
        );

        // Predicate: keep active employees.
        Predicate<Employee> isActive = Employee::isActive;

        // Predicate composition: active employees earning over 10 lakh.
        Predicate<Employee> highSalary = employee -> employee.getSalary() > 1000000;
        Predicate<Employee> eligible = isActive.and(highSalary);

        // Function: transform Employee into employee name.
        Function<Employee, String> employeeName = Employee::getName;

        List<String> eligibleNames = employees.stream()
                .filter(eligible)
                .map(employeeName)
                .collect(Collectors.toList()); // Java 8 compatible

        System.out.println("Eligible employees: " + eligibleNames);

        // Consumer: perform an action for every matching employee.
        Consumer<Employee> printEmployee =
                employee -> System.out.println(employee.getName()
                        + " | " + employee.getDepartment()
                        + " | " + employee.getSalary());

        employees.stream()
                .filter(Employee::isActive)
                .forEach(printEmployee);

        // Supplier: provide a default value when no matching employee exists.
        Supplier<String> noEmployeeMessage =
                () -> "No matching employee found";

        String firstTechnologyEmployee = employees.stream()
                .filter(Employee::isActive)
                .filter(employee -> "Technology".equals(employee.getDepartment()))
                .map(Employee::getName)
                .findFirst()
                .orElseGet(noEmployeeMessage);

        System.out.println("First active Technology employee: "
                + firstTechnologyEmployee);
    }

    static class Employee {
        private final Long id;
        private final String name;
        private final String department;
        private final double salary;
        private final boolean active;

        Employee(Long id, String name, String department,
                 double salary, boolean active) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.salary = salary;
            this.active = active;
        }

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getDepartment() {
            return department;
        }

        public double getSalary() {
            return salary;
        }

        public boolean isActive() {
            return active;
        }
    }
}
