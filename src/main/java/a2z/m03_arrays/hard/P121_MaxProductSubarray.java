package a2z.m03_arrays.hard;

/**
 * =====================================================================================
 * #121 Maximum Product Subarray in an Array
 * https://takeuforward.org/practice/dsa/maximum-product-subarray-in-an-array
 * =====================================================================================
 *
 * PROBLEM
 *   Return the largest product of any non-empty contiguous subarray.
 *     Input : [2, 3, -2, 4]   ->  Output: 6    ([2, 3])
 *     Input : [-2, 3, -4]     ->  Output: 24   (the whole array: two negatives cancel)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Zeros and negatives present?" (Yes. That's the whole difficulty.)
 *    "Does the product fit in a long?" (Usually guaranteed to fit in 32 bits.)
 *
 * 2. Why plain Kadane fails (say this):
 *    "With sums, a negative prefix is always useless. With products, a negative prefix
 *     can become HUGE after multiplying by another negative. So I can't just drop it."
 *
 * 3. Progression:
 *    "Brute: all subarrays, O(n^3) or O(n^2) with a running product. Optimal #1: prefix
 *     and suffix products, O(n). Optimal #2: Kadane-style DP tracking BOTH the max and
 *     the min product ending at each index, O(n)."
 *
 * 4. KEY INSIGHTS:
 *    - Prefix/suffix: "Without zeros, the best subarray is a prefix or a suffix. With an
 *      even count of negatives it's the whole array; with an odd count, you drop
 *      everything up to the first negative or from the last negative. Zeros split the
 *      array into independent pieces, so restart the product at 1 after a zero."
 *    - DP: "The min product so far may become the max after multiplying by a negative,
 *      so track both."
 *
 * 5. Approaches at a glance:
 *    | Approach                    | Time   | Space |
 *    |-----------------------------|--------|-------|
 *    | All subarrays (3 loops)     | O(n^3) | O(1)  |
 *    | All subarrays, running prod | O(n^2) | O(1)  |
 *    | Prefix & suffix products    | O(n)   | O(1)  |
 *    | Track max & min (Kadane)    | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P121_MaxProductSubarray {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every subarray, product computed from scratch
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Try every start i and end j, multiply nums[i..j] with a third loop, and keep the
    // ?    maximum. O(n^3)."
    // * COMPLEXITY: Time O(n^3), Space O(1).
    // =================================================================================
    static long maxProductBrute(int[] nums) {
        long best = Long.MIN_VALUE;
        for (int i = 0; i < nums.length; i++) {
            for (int j = i; j < nums.length; j++) {
                long prod = 1;
                for (int k = i; k <= j; k++) prod *= nums[k];
                best = Math.max(best, prod);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: every subarray, running product
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For a fixed start i, product(i..j) = product(i..j-1) * nums[j], so I extend a
    // ?    running product instead of recomputing. O(n^2)."
    //
    // * DRY RUN ([2, 3, -2, 4])
    //   i=0: 2, 6, -12, -48
    //   i=1: 3, -6, -24
    //   i=2: -2, -8
    //   i=3: 4                -> best 6
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static long maxProductBetter(int[] nums) {
        long best = Long.MIN_VALUE;
        for (int i = 0; i < nums.length; i++) {
            long prod = 1;
            for (int j = i; j < nums.length; j++) {
                prod *= nums[j];                     // extend the subarray by one element
                best = Math.max(best, prod);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL #1: prefix and suffix products (Striver's observation)
    // =================================================================================
    // ? INTUITION
    // ?   Case analysis for a segment with no zeros:
    // ?     - All positive or an EVEN number of negatives -> whole segment is best.
    // ?     - ODD number of negatives -> one negative must be excluded. The best subarray
    // ?       then either ends just before the LAST negative (a prefix) or starts just
    // ?       after the FIRST negative (a suffix).
    // ?   So the answer is always some prefix product or suffix product of a zero-free
    // ?   segment. Scan from both ends simultaneously; when a running product hits 0,
    // ?   reset it to 1 (a zero splits the array into independent segments). Answer = max
    // ?   of all prefix and suffix products seen (and 0 if a zero exists; covered because
    // ?   the product of the zero itself is checked before resetting).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Think about a stretch with no zeros. If it has an even number of negatives, the
    // ?    whole stretch has a positive product and that's best. If it has an odd number,
    // ?    I must drop one negative, and the best choice is either everything before the
    // ?    last negative or everything after the first negative. Those are a prefix and a
    // ?    suffix. Zeros just cut the array into stretches. So I compute prefix products
    // ?    from the left and suffix products from the right at the same time, reset each
    // ?    to 1 after it hits zero, and take the maximum of all of them. O(n) time and O(1)
    // ?    space."
    //
    // * DRY RUN ([2, 3, -2, 4])
    //   i | pre (left→)     | suf (←right)     | best
    //   0 | 2               | 4                | 4
    //   1 | 6               | -8               | 6
    //   2 | -12             | -24              | 6
    //   3 | -48             | -48              | 6     -> 6
    //
    // * DRY RUN ([-2, 3, -4]): pre: -2, -6, 24 ; suf: -4, -12, 24 -> 24
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static long maxProductPrefixSuffix(int[] nums) {
        int n = nums.length;
        long pre = 1, suf = 1, best = Long.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            if (pre == 0) pre = 1;                   // previous element was 0 -> new segment
            if (suf == 0) suf = 1;
            pre *= nums[i];                          // product of prefix ending at i
            suf *= nums[n - 1 - i];                  // product of suffix starting at n-1-i
            best = Math.max(best, Math.max(pre, suf));
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL #2: Kadane-style DP with max AND min
    // =================================================================================
    // ? INTUITION
    // ?   Let maxEnd = largest product of a subarray ending at i, minEnd = smallest one.
    // ?   For the next element x, the best subarray ending at it is one of:
    // ?     x alone, maxEnd * x, or minEnd * x.
    // ?   If x is negative, the old minimum (most negative) times x becomes the new
    // ?   maximum, so swapping max and min first keeps the formulas simple.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "This is Kadane's idea adapted to products. At each index I track the maximum and
    // ?    the minimum product of a subarray ending there. I need the minimum because a very
    // ?    negative product times a negative number becomes a very large positive one. For
    // ?    each element: if it's negative I swap max and min, then max = max(x, max * x) and
    // ?    min = min(x, min * x). Choosing x alone means starting fresh, which also handles
    // ?    zeros. The answer is the largest max seen. O(n) time, O(1) space."
    //
    // * DRY RUN ([2, 3, -2, 4])
    //   x  | swap? | maxEnd           | minEnd           | best
    //   2  |       | 2                | 2                | 2
    //   3  |       | max(3, 6) = 6    | min(3, 6) = 3    | 6
    //   -2 | yes   | max(-2, 3*-2=-6) = -2 | min(-2, 6*-2=-12) = -12 | 6
    //   4  |       | max(4, -8) = 4   | min(4, -48) = -48| 6     -> 6
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static long maxProductDp(int[] nums) {
        long maxEnd = nums[0], minEnd = nums[0], best = nums[0];
        for (int i = 1; i < nums.length; i++) {
            long x = nums[i];
            if (x < 0) {                             // a negative flips which one is larger
                long t = maxEnd;
                maxEnd = minEnd;
                minEnd = t;
            }
            maxEnd = Math.max(x, maxEnd * x);        // extend or restart at x
            minEnd = Math.min(x, minEnd * x);
            best = Math.max(best, maxEnd);
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {2, 3, -2, 4}, b = {-2, 3, -4}, c = {-2, 0, -1}, d = {3, -1, 4, 0, -5, -2};
        for (int[] t : new int[][]{a, b, c, d}) {
            System.out.println(java.util.Arrays.toString(t) + " -> brute=" + maxProductBrute(t)
                    + " better=" + maxProductBetter(t) + " preSuf=" + maxProductPrefixSuffix(t)
                    + " dp=" + maxProductDp(t));
        }
    }
}
