package a2z.m05_binarysearch.onanswers;

/**
 * =====================================================================================
 * #145 Find the smallest divisor
 * https://takeuforward.org/practice/dsa/find-the-smallest-divisor
 * =====================================================================================
 *
 * PROBLEM
 *   Find the smallest positive divisor d such that sum(ceil(nums[i] / d)) <= limit.
 *     Input : nums = [1, 2, 5, 9], limit = 6  ->  Output: 5
 *       d = 5: 1 + 1 + 1 + 2 = 5 <= 6 ✓ ;  d = 4: 1 + 1 + 2 + 3 = 7 > 6 ✗
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Recognise the pattern: "Answer d lies in [1, max(nums)] (with d = max every term is
 *    1, the smallest possible sum). As d increases the sum never increases, so
 *    'sum(d) <= limit' is false...false, true...true. I want the FIRST true."
 * 2. Clarify: "Is limit >= n?" (Otherwise impossible: the minimum sum is n.)
 * 3. ceil(a / d) in integers = (a + d - 1) / d.
 * 4. Approaches at a glance:
 *    | Approach                | Time               | Space |
 *    |-------------------------|--------------------|-------|
 *    | Try d = 1..max          | O(max * n)         | O(1)  |
 *    | Binary search on d      | O(n * log max)     | O(1)  |
 * =====================================================================================
 */
public class P145_SmallestDivisor {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every divisor from 1 upward
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I try d = 1, 2, ... up to max(nums), compute the sum of ceilings, and return the
    // ?    first d whose sum is within the limit. That's O(max * n)."
    //
    // * DRY RUN (nums = [1, 2, 5, 9], limit = 6)
    //    d | ceil(1/d)+ceil(2/d)+ceil(5/d)+ceil(9/d) | sum | sum <= 6 ?
    //    1 |        1 + 2 + 5 + 9                    |  17 | no
    //    2 |        1 + 1 + 3 + 5                    |  10 | no
    //    3 |        1 + 1 + 2 + 3                    |   7 | no
    //    4 |        1 + 1 + 2 + 3                    |   7 | no
    //    5 |        1 + 1 + 1 + 2                    |   5 | YES -> return 5
    //   The sum only ever falls as d grows, and that monotonicity is exactly the
    //   property that lets binary search replace this upward walk.
    //
    // * COMPLEXITY: Time O(max * n), Space O(1).
    // =================================================================================
    static int smallestDivisorLinear(int[] nums, int limit) {
        int max = 0;
        for (int x : nums) max = Math.max(max, x);
        for (int d = 1; d <= max; d++) {
            if (sumOfCeil(nums, d) <= limit) return d;
        }
        return -1;                                   // impossible (limit < n)
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on the divisor
    // =================================================================================
    // ? INTUITION
    // ?   sumOfCeil(d) is non-increasing in d. So once some d satisfies the limit, all larger
    // ?   d do too. Find the smallest such d: on success record and go LEFT.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The divisor's range is 1 to max(nums). The bigger the divisor, the smaller the
    // ?    sum, so the condition 'sum <= limit' is monotonic. I binary search: if mid
    // ?    satisfies it, it's a candidate and I try smaller divisors; if not, I need a bigger
    // ?    divisor. Each check is O(n), so O(n log max) overall."
    //
    // * DRY RUN (nums = [1, 2, 5, 9], limit = 6)       ans = -1
    //   low high mid | sum of ceil               | <= 6? | action
    //    1    9   5  | 1+1+1+2 = 5               | yes   | ans=5, high=4
    //    1    4   2  | 1+1+3+5 = 10              | no    | low=3
    //    3    4   3  | 1+1+2+3 = 7               | no    | low=4
    //    4    4   4  | 1+1+2+3 = 7               | no    | low=5
    //   return 5
    //
    // * COMPLEXITY: Time O(n log max), Space O(1).
    // =================================================================================
    static int smallestDivisor(int[] nums, int limit) {
        if (nums.length > limit) return -1;          // even d = max gives sum n > limit
        int max = 0;
        for (int x : nums) max = Math.max(max, x);
        int low = 1, high = max, ans = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sumOfCeil(nums, mid) <= limit) {
                ans = mid;                           // works; try a smaller divisor
                high = mid - 1;
            } else {
                low = mid + 1;                       // sum too big; need a bigger divisor
            }
        }
        return ans;
    }

    private static long sumOfCeil(int[] nums, int d) {
        long sum = 0;
        for (int x : nums) sum += (x + d - 1) / d;   // integer ceil(x / d)
        return sum;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 5, 9};
        System.out.println("Linear: " + smallestDivisorLinear(a, 6)); // 5
        System.out.println("Binary: " + smallestDivisor(a, 6));       // 5
    }
}
