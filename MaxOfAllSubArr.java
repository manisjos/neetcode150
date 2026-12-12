import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;

public class MaxOfAllSubArr {
    public static void main(String[] args) {
        int arr[] = {1, 2, 3, 1, 4, 5, 2, 3, 5};
        int k = 3;

        System.out.println("Max of all SubArray : " + maxOfAllSubArrNaive(arr, k));
//        System.out.println("Max of all SubArray : " + maxOfAllSubArrDqOptimized(arr, k));
    }

//    private static ArrayList<Integer> maxOfAllSubArrDqOptimized(int[] arr, int k) {
//
//        ArrayList<Integer> result = new ArrayList<>();
//        Deque<Integer> dq = new ArrayDeque<>();
//    }


    static ArrayList<Integer> maxOfAllSubArrNaive(int arr[], int k) {
        int n = arr.length;
        ArrayList<Integer> result = new ArrayList<>();

        for (int i = 0; i < n - k; i++) {
            int max = arr[i];
            for (int j = 1; j < k; j++) {
                if (arr[i + j] > max) {
                    max = arr[i + j];
                }
            }
            result.add(max);
        }
        return result;
    }
}
