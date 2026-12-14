package a2z.m05_binarysearch.logicbuilding;

/**
 * =====================================================================================
 * #138 Search in rotated sorted array-II  (duplicates allowed)
 * https://takeuforward.org/practice/dsa/search-in-rotated-sorted-array-2
 * =====================================================================================
 *
 * PROBLEM
 *   A sorted array that MAY CONTAIN DUPLICATES was rotated. Return true if k is present.
 *     Input : nums = [2, 2, 3, 1, 2], k = 1  ->  Output: true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. What breaks from #137 (say it): "With duplicates, nums[low] == nums[mid] ==
 *    nums[high] can happen, e.g. [3, 1, 2, 3, 3, 3, 3]. Then I can't tell which half is
 *    sorted."
 * 2. The fix: "In that exact case, nums[low] and nums[high] are equal to nums[mid], which
 *    isn't k, so neither can be k. Shrink both ends by one and continue."
 * 3. Complexity caveat: average O(log n), but worst case O(n) (e.g. all equal values
 *    except one). No algorithm can beat O(n) in the worst case here; say this.
 * 4. Approaches at a glance:
 *    | Approach                      | Time                    | Space |
 *    |-------------------------------|-------------------------|-------|
 *    | Linear search                 | O(n)                    | O(1)  |
 *    | Sorted-half BS + shrink ends  | O(log n) avg, O(n) worst| O(1)  |
 * =====================================================================================
 */
public class P138_SearchRotatedSortedArrayII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: linear search
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Linear scan, O(n). It's actually the worst-case bound too."
    //
    // * DRY RUN (nums = [2, 2, 3, 1, 2], k = 1)
    //    x | action
    //    2 | != 1 -> keep scanning
    //    2 | != 1 -> keep scanning
    //    3 | != 1 -> keep scanning
    //    1 | match -> return true
    //   Duplicates cost the linear scan nothing, which is why it stays the safe
    //   fallback for the worst case the binary version degrades to.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean searchLinear(int[] nums, int k) {
        for (int x : nums) if (x == k) return true;
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: #137's logic + trim when the ends equal mid
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I use the same 'one half is sorted' binary search as before. The only new case is
    // ?    when nums[low], nums[mid] and nums[high] are all equal; then I can't identify the
    // ?    sorted half. Since nums[mid] isn't k, the two ends aren't k either, so I do low++
    // ?    and high-- and continue. Typically that's O(log n), but in the worst case, with
    // ?    many duplicates, it degrades to O(n)."
    //
    // * DRY RUN (nums = [3, 1, 2, 3, 3, 3, 3], k = 1)
    //   low high mid | values low,mid,high | action
    //    0    6   3  |   3, 3, 3           | all equal -> low=1, high=5
    //    1    5   3  |   1, 3, 3           | left sorted [1..3], 1 in [1,3) -> high=2
    //    1    2   1  |   nums[1]==1 -> true
    //
    // * COMPLEXITY: Time O(log n) average, O(n) worst; Space O(1).
    // =================================================================================
    static boolean search(int[] nums, int k) {
        int low = 0, high = nums.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] == k) return true;
            if (nums[low] == nums[mid] && nums[mid] == nums[high]) {
                low++;                               // ambiguous: ends equal mid (and != k)
                high--;
                continue;
            }
            if (nums[low] <= nums[mid]) {            // left half sorted
                if (nums[low] <= k && k < nums[mid]) high = mid - 1;
                else low = mid + 1;
            } else {                                 // right half sorted
                if (nums[mid] < k && k <= nums[high]) low = mid + 1;
                else high = mid - 1;
            }
        }
        return false;
    }

    public static void main(String[] args) {
        System.out.println("Linear: " + searchLinear(new int[]{2, 2, 3, 1, 2}, 1));     // true
        System.out.println("Binary: " + search(new int[]{2, 2, 3, 1, 2}, 1) + " "
                + search(new int[]{3, 1, 2, 3, 3, 3, 3}, 1) + " " + search(new int[]{2, 5, 6, 0, 0, 1, 2}, 3)); // true true false
    }
}
