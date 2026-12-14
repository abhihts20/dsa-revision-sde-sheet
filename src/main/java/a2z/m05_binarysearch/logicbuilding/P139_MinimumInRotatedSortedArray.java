package a2z.m05_binarysearch.logicbuilding;

/**
 * =====================================================================================
 * #139 Find minimum in Rotated Sorted Array
 * https://takeuforward.org/practice/dsa/find-minimum-in-rotated-sorted-array
 * =====================================================================================
 *
 * PROBLEM
 *   Return the minimum of a rotated sorted array of DISTINCT values.
 *     Input : [5, 6, 7, 2, 3]  ->  Output: 2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT (Striver's version): "In the SORTED half, the smallest element is its
 *    first element. Record it as a candidate and discard that half. Also, if the whole
 *    range [low..high] is already sorted, nums[low] is the minimum of the range, so stop."
 * 2. Alternate insight: "Compare nums[mid] with nums[high]: if nums[mid] > nums[high],
 *    the drop (and the minimum) is to the right of mid; otherwise the minimum is at mid
 *    or to its left."
 * 3. Approaches at a glance:
 *    | Approach                         | Time     | Space |
 *    |----------------------------------|----------|-------|
 *    | Linear min                       | O(n)     | O(1)  |
 *    | Sorted-half candidate (Striver)  | O(log n) | O(1)  |
 *    | Compare with nums[high]          | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P139_MinimumInRotatedSortedArray {

    // =================================================================================
    // * APPROACH 1 — BRUTE: linear minimum
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Take the minimum over all elements: O(n)."
    //
    // * DRY RUN (nums = [5, 6, 7, 2, 3])
    //    x | min(min, x)      | min after
    //    5 | min(+INF, 5) = 5 |   5
    //    6 | min(5, 6)    = 5 |   5
    //    7 | min(5, 7)    = 5 |   5
    //    2 | min(5, 2)    = 2 |   2   <- the rotation point
    //    3 | min(2, 3)    = 2 |   2
    //   -> 2, after touching all 5 cells. The sorted-half test finds the same cell in
    //   O(log n) by discarding whichever half is already known to be in order.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int findMinLinear(int[] nums) {
        int min = Integer.MAX_VALUE;
        for (int x : nums) min = Math.min(min, x);
        return min;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL #1: pick the min of the sorted half, discard it
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "At each step, if the whole range is sorted (nums[low] <= nums[high]), nums[low] is
    // ?    the smallest there, so I take it and stop. Otherwise I find which half is sorted.
    // ?    If the left half is sorted, its minimum is nums[low]; I record it and search the
    // ?    right half. If the right half is sorted, its minimum is nums[mid]; I record it and
    // ?    search the left half. O(log n)."
    //
    // * DRY RUN (nums = [5, 6, 7, 2, 3])        ans = +inf
    //   low high mid | sorted? / half         | ans | move
    //    0    4   2  | 5 > 3 no; left [5,6,7] sorted -> ans=min(inf,5)=5 | low = 3
    //    3    4   3  | nums[3]=2 <= nums[4]=3 -> range sorted -> ans=min(5,2)=2 -> stop
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int findMin(int[] nums) {
        int low = 0, high = nums.length - 1, ans = Integer.MAX_VALUE;
        while (low <= high) {
            if (nums[low] <= nums[high]) {           // the whole range is sorted
                ans = Math.min(ans, nums[low]);
                break;
            }
            int mid = low + (high - low) / 2;
            if (nums[low] <= nums[mid]) {            // left half sorted -> its min is nums[low]
                ans = Math.min(ans, nums[low]);
                low = mid + 1;
            } else {                                 // right half sorted -> its min is nums[mid]
                ans = Math.min(ans, nums[mid]);
                high = mid - 1;
            }
        }
        return ans;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL #2: compare nums[mid] with nums[high]
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Another clean version: if nums[mid] > nums[high], the drop is to the right of mid,
    // ?    so the minimum is in (mid, high]: low = mid + 1. Otherwise mid..high is sorted and
    // ?    the minimum is mid or something to its left: high = mid. When low == high, that's
    // ?    the minimum."
    //
    // * DRY RUN ([5,6,7,2,3]): (0,4,2) 7 > 3 -> low=3 ; (3,4,3) 2 <= 3 -> high=3 -> nums[3]=2
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int findMinCompareHigh(int[] nums) {
        int low = 0, high = nums.length - 1;
        while (low < high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] > nums[high]) low = mid + 1;   // minimum is strictly right of mid
            else high = mid;                              // minimum is mid or to its left
        }
        return nums[low];
    }

    public static void main(String[] args) {
        int[] a = {5, 6, 7, 2, 3};
        System.out.println("Linear     : " + findMinLinear(a));       // 2
        System.out.println("Sorted half: " + findMin(a));             // 2
        System.out.println("vs high    : " + findMinCompareHigh(a));  // 2
    }
}
