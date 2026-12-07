import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class StreamManipulationDec26 {


    public static void main(String[] args) {

        List<Integer> myList = Arrays.asList(10, 15, 23, 54, 55, 76);
        System.out.println(findingOnes(myList));

        List<String> names = Arrays.asList("AA","BB","NN","AA","NN","SA","BC");
        System.out.println(returnOnlyDuplicatingKV(names));
    }

    static Map<String,Long> returnOnlyDuplicatingKV(List<String> names){

        Map<String,Long> result =

                names.stream().
                        collect(Collectors.groupingBy(Function.identity(),
                                Collectors.counting()))
                        .entrySet()
                        .stream()
                        .filter(entry->entry.getValue()>1)
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                Map.Entry::getValue
                        ));


        return result;
    }

    static List<Integer> findingOnes(List<Integer> list) {

        List<Integer> resultingList =
                list.stream()
                        .map(String::valueOf) // convert Integer to String representation
                        .filter(x -> x.startsWith("1")) // using String Class's library method
                        .map(Integer::valueOf) // convert String back to Integer, this may still work find if commented out but it will return List<String> instead of List<Integer>
                        .toList();
//                .collect(Collectors.toList());  // either would work

        return resultingList;
    }
}
