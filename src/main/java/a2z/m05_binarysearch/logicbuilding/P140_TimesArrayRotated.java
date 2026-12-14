package a2z.m05_binarysearch.logicbuilding;

/**
 * =====================================================================================
 * #140 Find out how many times the array is rotated
 * https://takeuforward.org/practice/dsa/find-out-how-many-times-the-array-is-rotated
 * =====================================================================================
 *
 * PROBLEM
 *   A sorted array of distinct values was RIGHT-rotated some number of times. Return
 *   that number, which equals the INDEX of the minimum element.
 *     Input : [15, 18, 2, 3, 6, 12]  ->  Output: 2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "After r right-rotations, the original first (smallest) element sits at
 *    index r. So: number of rotations = index of the minimum. This is #139 but
 *    returning the index instead of the value."
 * 2. Approaches at a glance:
 *    | Approach              | Time     | Space |
 *    |-----------------------|----------|-------|
 *    | Linear argmin         | O(n)     | O(1)  |
 *    | Binary search argmin  | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P140_TimesArrayRotated {

    // =================================================================================
    // * APPROACH 1 — BRUTE: index of the minimum by linear scan
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Scan for the index of the minimum value: O(n)."
    //
    // * DRY RUN (nums = [15, 18, 2, 3, 6, 12])
    //    i | nums[i] | nums[i] < nums[idx] ? | idx after
    //    1 |   18    | 18 < 15 ? no          |   0
    //    2 |    2    |  2 < 15 ? YES         |   2   <- new minimum
    //    3 |    3    |  3 < 2  ? no          |   2
    //    4 |    6    |  6 < 2  ? no          |   2
    //    5 |   12    | 12 < 2  ? no          |   2
    //   -> 2. The index of the minimum IS the rotation count: the array was rotated
    //   left by exactly as many places as the minimum has moved from position 0.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int rotationsLinear(int[] nums) {
        int idx = 0;
        for (int i = 1; i < nums.length; i++) if (nums[i] < nums[idx]) idx = i;
        return idx;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search for the minimum, tracking its index
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same algorithm as finding the minimum of a rotated array, but whenever I update
    // ?    the minimum value I also store its index. If the current range is sorted, its
    // ?    first element is the candidate; otherwise I take the sorted half's first element
    // ?    as a candidate and move to the other half. O(log n)."
    //
    // * DRY RUN (nums = [15, 18, 2, 3, 6, 12])
    //   (0,5) 15 > 12 not sorted ; mid=2 ; nums[0]=15 <= nums[2]=2? no -> right half sorted:
    //         candidate nums[2]=2 at idx 2 ; high = 1
    //   (0,1) 15 <= 18 range sorted -> candidate 15 (not smaller) -> stop
    //   answer idx 2
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int rotations(int[] nums) {
        int low = 0, high = nums.length - 1;
        int min = Integer.MAX_VALUE, idx = -1;
        while (low <= high) {
            if (nums[low] <= nums[high]) {           // sorted range: nums[low] is its min
                if (nums[low] < min) { min = nums[low]; idx = low; }
                break;
            }
            int mid = low + (high - low) / 2;
            if (nums[low] <= nums[mid]) {            // left half sorted
                if (nums[low] < min) { min = nums[low]; idx = low; }
                low = mid + 1;
            } else {                                 // right half sorted
                if (nums[mid] < min) { min = nums[mid]; idx = mid; }
                high = mid - 1;
            }
        }
        return idx;
    }

    public static void main(String[] args) {
        int[] a = {15, 18, 2, 3, 6, 12};
        System.out.println("Linear: " + rotationsLinear(a));                     // 2
        System.out.println("Binary: " + rotations(a) + " " + rotations(new int[]{1, 2, 3})); // 2 0
    }
}
