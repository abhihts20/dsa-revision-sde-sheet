package a2z.m05_binarysearch.fundamentals;

/**
 * =====================================================================================
 * #132 Lower Bound
 * https://takeuforward.org/practice/dsa/lower-bound-
 * =====================================================================================
 *
 * PROBLEM
 *   Return the FIRST index i such that nums[i] >= x in a sorted array; return n if no
 *   such index exists.
 *     Input : nums = [1, 3, 3, 5, 8], x = 4  ->  Output: 3
 *     Input : nums = [1, 3, 3, 5, 8], x = 3  ->  Output: 1
 *     Input : nums = [1, 3, 3, 5, 8], x = 9  ->  Output: 5 (n)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Why this matters: lower bound is the building block for Search Insert Position,
 *    Floor/Ceil, First Occurrence, Count Occurrences, and "binary search on answers".
 *
 * 2. The "answer variable" template (Striver's style), say it:
 *    "I keep ans = n. Whenever nums[mid] satisfies the condition (>= x), it's a POSSIBLE
 *     answer, so I store it and look LEFT for a smaller index. Otherwise I go right."
 *
 * 3. Monotonic predicate view:
 *    The predicate P(i) = (nums[i] >= x) looks like F F F T T T in a sorted array.
 *    Lower bound = the first T. Binary search finds that boundary in O(log n).
 *
 * 4. Approaches at a glance:
 *    | Approach        | Time     | Space |
 *    |-----------------|----------|-------|
 *    | Linear scan     | O(n)     | O(1)  |
 *    | Binary search   | O(log n) | O(1)  |
 * =====================================================================================
 */
public class P132_LowerBound {

    // =================================================================================
    // * APPROACH 1 — BRUTE: linear scan for the first nums[i] >= x
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Scan from left to right and return the first index whose value is at least x;
    // ?    if none, return n. O(n)."
    //
    // * DRY RUN (nums = [1, 3, 3, 5, 8], x = 4)
    //    i | nums[i] | nums[i] >= 4 ?
    //    0 |    1    | no  -> keep scanning
    //    1 |    3    | no  -> keep scanning
    //    2 |    3    | no  -> keep scanning
    //    3 |    5    | YES -> return 3
    //   (x = 9 never satisfies the test, so the loop ends and we return n = 5)
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int lowerBoundLinear(int[] nums, int x) {
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] >= x) return i;
        }
        return nums.length;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search with an answer variable
    // =================================================================================
    // ? INTUITION
    // ?   If nums[mid] >= x, mid could be the answer, but an even earlier index might also
    // ?   satisfy it, so record mid and search left (high = mid - 1).
    // ?   If nums[mid] < x, mid and everything to its left are too small, so search right.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I binary search with ans initialised to n, meaning 'not found'. At each mid, if
    // ?    nums[mid] >= x, mid is a candidate, so I set ans = mid and continue searching on
    // ?    the left for an even earlier one. If nums[mid] < x, the answer must be to the
    // ?    right. When the loop ends, ans holds the first index with value >= x. O(log n)
    // ?    time, O(1) space."
    //
    // * DRY RUN (nums = [1, 3, 3, 5, 8], x = 4)          ans = 5
    //   low high mid | nums[mid] | >= 4? | action
    //    0    4   2  |    3      |  no   | low = 3
    //    3    4   3  |    5      |  yes  | ans = 3, high = 2
    //   low > high -> return 3
    //
    // * DRY RUN (x = 3): (0,4,2) 3>=3 ans=2 high=1 ; (0,1,0) 1<3 low=1 ; (1,1,1) 3>=3 ans=1
    //   high=0 -> return 1  (the FIRST 3)
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static int lowerBound(int[] nums, int x) {
        int low = 0, high = nums.length - 1;
        int ans = nums.length;                       // default: no element >= x
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (nums[mid] >= x) {
                ans = mid;                           // possible answer...
                high = mid - 1;                      // ...but look for an earlier one
            } else {
                low = mid + 1;                       // too small: go right
            }
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 3, 5, 8};
        System.out.println("Linear: " + lowerBoundLinear(a, 4));                                     // 3
        System.out.println("Binary: " + lowerBound(a, 4) + " " + lowerBound(a, 3) + " " + lowerBound(a, 9)); // 3 1 5
    }
}
