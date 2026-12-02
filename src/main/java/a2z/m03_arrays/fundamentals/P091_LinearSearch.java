package a2z.m03_arrays.fundamentals;

/**
 * =====================================================================================
 * #91 Linear Search
 * https://takeuforward.org/practice/dsa/linear-search
 * =====================================================================================
 *
 * PROBLEM
 *   Return the FIRST (smallest) index where target appears in nums, or -1 if absent.
 *     Input : nums = [7, 4, 9, 4], target = 4
 *     Output: 1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Is the array sorted?" (If yes, binary search gives O(log n). Here: unsorted.)
 *    - "First occurrence or any occurrence?" (First.)
 *
 * 2. Lower-bound argument (say it, it shows maturity):
 *    "For an unsorted array, any algorithm that skips an element might miss the target
 *     there, so every element must be examined in the worst case. O(n) is optimal."
 *
 * 3. Approaches at a glance:
 *    | Approach              | Time  | Space | Note                          |
 *    |-----------------------|-------|-------|-------------------------------|
 *    | Plain scan            | O(n)  | O(1)  | optimal                       |
 *    | Sentinel scan         | O(n)  | O(1)  | ~half the comparisons per step|
 * =====================================================================================
 */
public class P091_LinearSearch {

    // =================================================================================
    // * APPROACH 1 — OPTIMAL: scan left to right, return at the first match
    // =================================================================================
    // ? INTUITION
    // ?   Look at elements in index order. The first time one equals target, that index
    // ?   is the smallest index containing target, so return immediately.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since the array is unsorted, I can't skip anything. I loop from index 0
    // ?    upwards and return the index as soon as I see the target. Scanning left to
    // ?    right guarantees it's the first occurrence. If the loop finishes, the target
    // ?    isn't there, so I return -1. Worst case O(n), best case O(1) if it's at the
    // ?    front, and O(1) space."
    //
    // * DRY RUN  (nums = [7, 4, 9, 4], target = 4)
    //   i=0: 7 != 4
    //   i=1: 4 == 4 -> return 1     (index 3 is never reached)
    //
    // * COMPLEXITY: Time O(n) worst / O(1) best, Space O(1).
    // ! EDGE CASES: empty array -> -1; target absent -> -1; duplicates -> first index.
    // =================================================================================
    static int linearSearch(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++) {     // visit indices in increasing order
            if (nums[i] == target) {
                return i;                           // first match = smallest index
            }
        }
        return -1;                                  // scanned everything, not found
    }

    // =================================================================================
    // * APPROACH 2 — SENTINEL LINEAR SEARCH (micro-optimisation talking point)
    // =================================================================================
    // ? INTUITION
    // ?   The plain loop does TWO comparisons per step: "i < n?" and "nums[i] == target?".
    // ?   If I temporarily put target into the last slot, the scan is guaranteed to stop,
    // ?   so the bounds check can be dropped. Afterwards restore the last element and
    // ?   check whether the match was real or just the sentinel.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A known constant-factor optimisation is the sentinel search. I save the last
    // ?    element and overwrite it with the target. Now the while loop only compares
    // ?    values, with no index bound check, because it must stop at the last slot at
    // ?    the latest. Then I restore the last element. If the stop index is before the
    // ?    end, or the original last element was the target, I found it; otherwise -1.
    // ?    Asymptotically it's still O(n)."
    //
    // * DRY RUN  (nums = [7, 4, 9, 4], target = 5)
    //   last = 4, nums -> [7, 4, 9, 5]
    //   i=0: 7 != 5, i=1: 4 != 5, i=2: 9 != 5, i=3: 5 == 5 stop
    //   restore -> [7, 4, 9, 4]; i == n-1 and last(4) != 5 -> return -1
    //
    // * COMPLEXITY: Time O(n), Space O(1). (Temporarily mutates the array.)
    // =================================================================================
    static int sentinelSearch(int[] nums, int target) {
        int n = nums.length;
        if (n == 0) return -1;
        int last = nums[n - 1];                     // save real last element
        nums[n - 1] = target;                       // sentinel guarantees the loop stops
        int i = 0;
        while (nums[i] != target) i++;              // only ONE comparison per step
        nums[n - 1] = last;                         // restore the array
        if (i < n - 1 || last == target) return i;  // a genuine match
        return -1;                                  // stopped only because of the sentinel
    }

    public static void main(String[] args) {
        int[] a = {7, 4, 9, 4};
        System.out.println("Linear  : " + linearSearch(a, 4));       // 1
        System.out.println("Sentinel: " + sentinelSearch(a, 4));     // 1
        System.out.println("Missing : " + sentinelSearch(a, 5));     // -1
    }
}
