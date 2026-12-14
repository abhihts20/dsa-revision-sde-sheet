package a2z.m05_binarysearch.fundamentals;

/**
 * =====================================================================================
 * #133 Upper Bound
 * https://takeuforward.org/practice/dsa/upper-bound
 * =====================================================================================
 *
 * PROBLEM
 *   Return the FIRST index i such that nums[i] > x (strictly) in a sorted array; return n
 *   if no such index exists.
 *     Input : nums = [1, 3, 3, 5, 8], x = 3  ->  Output: 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Difference from lower bound: ">= x" becomes "> x". Everything else is identical.
 * 2. Useful identity: count of x in a sorted array = upperBound(x) - lowerBound(x).
 *    lastOccurrence(x) = upperBound(x) - 1 (if it holds x).
 * 3. Approaches at a glance:
 *    | Approach        | Time     | Space |
 *    |-----------------|----------|-------|
 *    | Linear scan     | O(n)     | O(1)  |
 *    | Binary search   | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P133_UpperBound {

    // =================================================================================
    // * APPROACH 1 — BRUTE: linear scan for the first nums[i] > x
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Return the first index whose value exceeds x, else n. O(n)."
    //
    // * DRY RUN (nums = [1, 3, 3, 5, 8], x = 3)
    //    i | nums[i] | nums[i] > 3 ?
    //    0 |    1    | no  -> keep scanning
    //    1 |    3    | no  -> equal is NOT greater, so a duplicate does not stop us
    //    2 |    3    | no  -> keep scanning
    //    3 |    5    | YES -> return 3
    //   The '>' instead of '>=' is the only difference from lower bound: it walks past
    //   the whole run of 3s instead of stopping at its first element.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int upperBoundLinear(int[] nums, int x) {
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] > x) return i;
        }
        return nums.length;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search with an answer variable
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same template as lower bound with a strict comparison. If nums[mid] > x, it's a
    // ?    candidate: I store it and move left. Otherwise, when nums[mid] <= x, the answer is
    // ?    to the right. O(log n) time, O(1) space."
    //
    // * DRY RUN (nums = [1, 3, 3, 5, 8], x = 3)          ans = 5
    //   low high mid | nums[mid] | > 3? | action
    //    0    4   2  |    3      |  no  | low = 3
    //    3    4   3  |    5      |  yes | ans = 3, high = 2
    //   return 3
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int upperBound(int[] nums, int x) {
        int low = 0, high = nums.length - 1;
        int ans = nums.length;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] > x) {
                ans = mid;                           // candidate; try to find an earlier one
                high = mid - 1;
            } else {
                low = mid + 1;                       // nums[mid] <= x: go right
            }
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 3, 5, 8};
        System.out.println("Linear: " + upperBoundLinear(a, 3)); // 3
        System.out.println("Binary: " + upperBound(a, 3) + " " + upperBound(a, 8) + " " + upperBound(a, 0)); // 3 5 0
    }
}
