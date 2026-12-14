package a2z.m05_binarysearch.logicbuilding;

/**
 * =====================================================================================
 * #142 Count Occurrences in a Sorted Array
 * https://takeuforward.org/practice/dsa/count-occurrences-in-a-sorted-array
 * =====================================================================================
 *
 * PROBLEM
 *   Return how many times target appears in a sorted array.
 *     Input : arr = [2, 4, 4, 4, 7, 9], target = 4  ->  Output: 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "count = lastOccurrence - firstOccurrence + 1, or equivalently
 *    upperBound(target) - lowerBound(target). Two binary searches."
 * 2. Approaches at a glance:
 *    | Approach              | Time     | Space |
 *    |-----------------------|----------|-------|
 *    | Linear count          | O(n)     | O(1)  |
 *    | upper - lower bound   | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P142_CountOccurrences {

    // =================================================================================
    // * APPROACH 1 — BRUTE: linear count
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Count matches in one pass: O(n)."
    //
    // * DRY RUN (arr = [2, 4, 4, 4, 7, 9], target = 4)
    //    x | x == 4 ? | c after
    //    2 | no       |   0
    //    4 | YES      |   1
    //    4 | YES      |   2
    //    4 | YES      |   3
    //    7 | no       |   3
    //    9 | no       |   3
    //   -> 3. Because the array is sorted the matches form one contiguous run, so the
    //   count is (last index - first index + 1) = 3 - 1 + 1 = 3, which two binary
    //   searches give without touching the other cells.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int countLinear(int[] arr, int target) {
        int c = 0;
        for (int x : arr) if (x == target) c++;
        return c;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: upperBound - lowerBound
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "All copies of the target are contiguous. The block starts at the lower bound,
    // ?    the first index >= target, and ends right before the upper bound, the first
    // ?    index > target. So the count is upperBound minus lowerBound, which is 0
    // ?    automatically if the target is absent. Two binary searches: O(log n)."
    //
    // * DRY RUN ([2,4,4,4,7,9], 4): lowerBound = 1, upperBound = 4 -> 4 - 1 = 3
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int count(int[] arr, int target) {
        return firstIndex(arr, target, true) - firstIndex(arr, target, false);
    }

    // strict = true -> first index with arr[i] > x ; strict = false -> first index with arr[i] >= x
    private static int firstIndex(int[] arr, int x, boolean strict) {
        int low = 0, high = arr.length - 1, ans = arr.length;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (strict ? arr[mid] > x : arr[mid] >= x) {
                ans = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] a = {2, 4, 4, 4, 7, 9};
        System.out.println("Linear: " + countLinear(a, 4));            // 3
        System.out.println("Binary: " + count(a, 4) + " " + count(a, 5)); // 3 0
    }
}
