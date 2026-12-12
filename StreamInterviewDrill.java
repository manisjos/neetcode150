import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public class StreamInterviewDrill {

    record Employee(String name, String dept, double salary) {}

    public static void main(String[] args) {

        /*
         * 1. Even Numbers:
         * Given List<Integer> nums = Arrays.asList(10, 15, 8, 49, 25, 98, 32),
         * return a list of all even numbers.
         */
        List<Integer> nums1 = Arrays.asList(10, 15, 8, 49, 25, 98, 32);
        List<Integer> evens = nums1.stream()
                .filter(n -> n % 2 == 0)
                .collect(Collectors.toList());
        System.out.println("1. Evens: " + evens);


        /*
         * 2. First Non-Repeated Character:
         * Given String input = "Java articles are Awesome",
         * find the first non-repeated character (case-insensitive) using Streams.
         */
        String input2 = "Java articles are Awesome";
        Character firstNonRepeated = input2.toLowerCase().chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .filter(e -> e.getValue() == 1L)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        System.out.println("2. First Non-Repeated Char: " + firstNonRepeated);


        /*
         * 3. First Repeated Character:
         * Given String input = "Java Articles are Awesome",
         * find the first repeated character using Streams.
         */
        String input3 = "Java Articles are Awesome";
        Character firstRepeated = input3.toLowerCase().chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .filter(e -> e.getValue() > 1L)
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
        System.out.println("3. First Repeated Char: " + firstRepeated);


        /*
         * 4. Max & Min Values:
         * Given List<Integer> nums = Arrays.asList(10, 15, 8, 49, 25, 98, 98, 32),
         * find the maximum and minimum values without throwing NoSuchElementException.
         */
        List<Integer> nums4 = Arrays.asList(10, 15, 8, 49, 25, 98, 98, 32);
        int max = nums4.stream().max(Integer::compareTo).orElseThrow();
        int min = nums4.stream().min(Integer::compareTo).orElseThrow();
        System.out.println("4. Max: " + max + ", Min: " + min);


        /*
         * 5. Check Duplicates in Array:
         * Given int[] nums = {1, 2, 3, 1},
         * return true if any value appears at least twice, otherwise false.
         */
        int[] nums5 = {1, 2, 3, 1};
        boolean hasDuplicates = Arrays.stream(nums5).distinct().count() != nums5.length;
        System.out.println("5. Has Duplicates: " + hasDuplicates);


        /*
         * 6. Character Frequency:
         * Given String s = "communication",
         * count the frequency of each character into a Map<Character, Long>.
         */
        String s6 = "communication";
        Map<Character, Long> charFreq = s6.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        System.out.println("6. Character Frequency: " + charFreq);


        /*
         * 7. Find Duplicate Elements (Set/List):
         * Given List<Integer> nums = Arrays.asList(10, 15, 8, 49, 25, 98, 98, 32, 15),
         * return only the duplicate numbers (without counts).
         */
        List<Integer> nums7 = Arrays.asList(10, 15, 8, 49, 25, 98, 98, 32, 15);
        Set<Integer> seen = new HashSet<>();
        Set<Integer> duplicates = nums7.stream()
                .filter(n -> !seen.add(n))
                .collect(Collectors.toSet());
        System.out.println("7. Duplicates: " + duplicates);


        /*
         * 8. Unique Elements Only:
         * Given List<String> items = Arrays.asList("apple", "banana", "apple", "orange", "banana", "grape"),
         * return elements that appear exactly once.
         */
        List<String> items8 = Arrays.asList("apple", "banana", "apple", "orange", "banana", "grape");
        List<String> uniques = items8.stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .filter(e -> e.getValue() == 1L)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        System.out.println("8. Unique Elements: " + uniques);


        // Sample Employee dataset for questions 9, 10, and 12
        List<Employee> employees = Arrays.asList(
                new Employee("Alice", "Engineering", 120000),
                new Employee("Bob", "Engineering", 145000),
                new Employee("Charlie", "Finance", 110000),
                new Employee("Diana", "Finance", 110000),
                new Employee("Eve", "HR", 95000)
        );


        /*
         * 9. Group Employees by Department & Count:
         * Given List<Employee> employees,
         * create a Map<String, Long> mapping each department name to its headcount.
         */
        Map<String, Long> deptCounts = employees.stream()
                .collect(Collectors.groupingBy(Employee::dept, Collectors.counting()));
        System.out.println("9. Department Counts: " + deptCounts);


        /*
         * 10. Highest Paid Employee per Department:
         * Given List<Employee> employees,
         * create a Map<String, Optional<Employee>> mapping each department to its highest-salaried employee.
         */
        Map<String, Optional<Employee>> topByDept = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::dept,
                        Collectors.maxBy(Comparator.comparingDouble(Employee::salary))
                ));
        System.out.println("10. Top Paid by Dept: " + topByDept);


        /*
         * 11. Second Highest Number:
         * Given List<Integer> nums = Arrays.asList(10, 15, 8, 49, 25, 98, 98, 32),
         * find the second highest unique number.
         */
        List<Integer> nums11 = Arrays.asList(10, 15, 8, 49, 25, 98, 98, 32);
        Integer secondHighest = nums11.stream()
                .distinct()
                .sorted(Comparator.reverseOrder())
                .skip(1)
                .findFirst()
                .orElse(null);

        System.out.println("11. Second Highest Unique: " + secondHighest);


        /*
         * 12. Multi-Field Sorting:
         * Sort a List<Employee> by salary descending, and then by name ascending for ties.
         */
        List<Employee> sortedEmployees = employees.stream()
                .sorted(Comparator.comparingDouble(Employee::salary).reversed()
                        .thenComparing(Employee::name))
                .collect(Collectors.toList());
        System.out.println("12. Sorted Employees: " + sortedEmployees);


        /*
         * 13. Flatten Nested Lists & Deduplicate:
         * Given List<List<String>> nested = Arrays.asList(Arrays.asList("a", "b"), Arrays.asList("b", "c"), Arrays.asList("a", "d")),
         * flatten into a sorted list of distinct strings.
         */
        List<List<String>> nested13 = Arrays.asList(
                Arrays.asList("a", "b"),
                Arrays.asList("b", "c"),
                Arrays.asList("a", "d")
        );
        List<String> flatDistinct = nested13.stream()
                .flatMap(Collection::stream)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        System.out.println("13. Flattened & Distinct: " + flatDistinct);


        /*
         * 14. Partition Even & Odd:
         * Given List<Integer> nums = Arrays.asList(1, 2, 3, 4, 5, 6),
         * split them into a Map<Boolean, List<Integer>> where true holds even numbers and false holds odd numbers.
         */
        List<Integer> nums14 = Arrays.asList(1, 2, 3, 4, 5, 6);
        Map<Boolean, List<Integer>> partitioned = nums14.stream()
                .collect(Collectors.partitioningBy(n -> n % 2 == 0));
        System.out.println("14. Partitioned Even/Odd: " + partitioned);


        /*
         * 15. Join Strings with Delimiter, Prefix & Suffix:
         * Given List<String> words = Arrays.asList("Java", "Spring", "AWS"),
         * produce the single string "[Java, Spring, AWS]" using Streams.
         */
        List<String> words15 = Arrays.asList("Java", "Spring", "AWS");
        String joined = words15.stream()
                .collect(Collectors.joining(", ", "[", "]"));
        System.out.println("15. Joined String: " + joined);

//        ConcurrentHashMap<>
    }
}