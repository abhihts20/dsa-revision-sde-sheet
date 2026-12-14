package a2z.m05_binarysearch.logicbuilding;

/**
 * =====================================================================================
 * #134 Search insert position
 * https://takeuforward.org/practice/dsa/search-insert-position
 * =====================================================================================
 *
 * PROBLEM
 *   Sorted array of DISTINCT values: return the index of target, or the index where it
 *   would be inserted to keep the order.
 *     Input : nums = [1, 4, 6, 9], target = 7  ->  Output: 3
 *     Input : nums = [1, 4, 6, 9], target = 6  ->  Output: 2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "If target exists, its index is the first index with value >= target.
 *    If it doesn't, the insert position is ALSO the first index with value >= target.
 *    Both cases are exactly the LOWER BOUND."
 * 2. Approaches at a glance:
 *    | Approach        | Time     | Space |
 *    |-----------------|----------|-------|
 *    | Linear scan     | O(n)     | O(1)  |
 *    | Lower bound     | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P134_SearchInsertPosition {

    // =================================================================================
    // * APPROACH 1 — BRUTE: first index with nums[i] >= target
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Walk until I find the first element that's at least the target; that's either
    // ?    the target's index or where it belongs. If none, it goes at the end. O(n)."
    //
    // * DRY RUN (nums = [1, 4, 6, 9], target = 7)
    //    i | nums[i] | nums[i] >= 7 ?
    //    0 |    1    | no  -> keep scanning
    //    1 |    4    | no  -> keep scanning
    //    2 |    6    | no  -> keep scanning
    //    3 |    9    | YES -> return 3
    //   (target = 6 stops at i = 2 and returns 2, the index 6 already occupies)
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int searchInsertLinear(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] >= target) return i;
        }
        return nums.length;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: lower bound by binary search
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "This is precisely the lower bound: the first index where nums[i] >= target. If
    // ?    the target is present, that's its index; if not, it's where the target should be
    // ?    inserted. Standard binary search with an answer variable initialised to n.
    // ?    O(log n)."
    //
    // * DRY RUN (nums = [1, 4, 6, 9], target = 7)        ans = 4
    //   low high mid | nums[mid] | >= 7? | action
    //    0    3   1  |    4      |  no   | low = 2
    //    2    3   2  |    6      |  no   | low = 3
    //    3    3   3  |    9      |  yes  | ans = 3, high = 2
    //   return 3
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int searchInsert(int[] nums, int target) {
        int low = 0, high = nums.length - 1, ans = nums.length;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] >= target) {
                ans = mid;                           // target fits at or before mid
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] a = {1, 4, 6, 9};
        System.out.println("Linear: " + searchInsertLinear(a, 7));                            // 3
        System.out.println("Binary: " + searchInsert(a, 7) + " " + searchInsert(a, 6) + " " + searchInsert(a, 10)); // 3 2 4
    }
}
