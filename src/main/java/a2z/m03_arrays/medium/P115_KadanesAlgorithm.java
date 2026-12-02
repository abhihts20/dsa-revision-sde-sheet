package a2z.m03_arrays.medium;

import java.util.Arrays;

/**
 * =====================================================================================
 * #115 Kadane's Algorithm (Maximum Subarray Sum)
 * https://takeuforward.org/practice/dsa/kadane's-algorithm
 * =====================================================================================
 *
 * PROBLEM
 *   Given an integer array nums, return the largest possible sum of a NON-EMPTY
 *   CONTIGUOUS subarray.
 *     Input : [-2, 1, -3, 4, -1, 2, 1, -5, 4]
 *     Output: 6   (subarray [4, -1, 2, 1])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions to ask first:
 *    - "Can the array contain negative numbers? Can ALL of them be negative?"
 *      (Yes -> the answer is then the largest single element, NOT 0.)
 *    - "Is an empty subarray allowed?" (No -> answer can be negative.)
 *    - "Do you also want the subarray itself, or just the sum?"
 *    - "What are the value ranges?" (Large values -> use long for sums.)
 *
 * 2. Say the progression out loud:
 *    "A subarray is defined by a start i and an end j, so the naive idea is to try
 *     all (i, j) pairs and sum each one -> O(n^3). I can drop the innermost loop by
 *     extending a running sum -> O(n^2). Finally, I notice that a negative running
 *     sum can never help a future subarray, so one pass is enough -> Kadane's, O(n)."
 *
 * 3. The ONE key insight to communicate:
 *    "If the sum of the subarray I'm currently building ever drops below zero, I throw
 *     it away and start fresh from the next element, because carrying a negative
 *     prefix only makes every future sum smaller."
 *
 * 4. Pattern recognition (say this — interviewers love it):
 *    "Maximum/minimum over all CONTIGUOUS subarrays + one pass + 'should I extend or
 *     restart?'" is the Kadane pattern. The same idea solves: Maximum Product Subarray
 *     (track max AND min), Best Time to Buy and Sell Stock (min-so-far), Maximum
 *     Circular Subarray (total - min subarray), and max-sum rectangle in a 2D matrix.
 *
 * 5. Approaches at a glance:
 *    | Approach              | Time   | Space |
 *    |-----------------------|--------|-------|
 *    | Brute (3 loops)       | O(n^3) | O(1)  |
 *    | Better (running sum)  | O(n^2) | O(1)  |
 *    | Optimal (Kadane)      | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P115_KadanesAlgorithm {

    // =================================================================================
    // * APPROACH 1 — BRUTE FORCE: try every subarray, sum it from scratch
    // =================================================================================
    // ? INTUITION
    // ?   Every contiguous subarray is identified by a start index i and an end index j
    // ?   (i <= j). If I list ALL such pairs and compute each sum, the maximum of those
    // ?   sums is by definition the answer. This is the "say the definition as code"
    // ?   solution — always correct, used as the baseline.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Let me start with the straightforward solution. A subarray is fixed by a start
    // ?    index i and an end index j. I'll loop i from 0 to n-1, and for each i loop j
    // ?    from i to n-1. For every pair I'll add up nums[i..j] with a third loop and
    // ?    keep the maximum sum I see. It checks every subarray, so it's clearly correct,
    // ?    but it is O(n^3). Let me see what work is repeated."
    //
    // * ALGORITHM
    //   1. best = smallest possible value.
    //   2. For every start i, for every end j >= i:
    //        a. sum the elements nums[i..j] with a third loop.
    //        b. best = max(best, sum).
    //   3. Return best.
    //
    // * DRY RUN  (nums = [-2, 1, -3, 4])
    //   i=0: [-2]=-2, [-2,1]=-1, [-2,1,-3]=-4, [-2,1,-3,4]=0
    //   i=1: [1]=1, [1,-3]=-2, [1,-3,4]=2
    //   i=2: [-3]=-3, [-3,4]=1
    //   i=3: [4]=4                 -> best = 4
    //
    // * COMPLEXITY
    //   Time : O(n^3) — O(n^2) (i, j) pairs, and each sum costs up to O(n).
    //   Space: O(1)   — only a few variables.
    //
    // ! BOTTLENECK -> NEXT STEP
    // !   For a fixed i, sum(i..j) and sum(i..j+1) differ by just nums[j+1], yet we
    // !   recompute the whole thing. Reusing the previous sum removes the third loop.
    // =================================================================================
    static long maxSubarrayBrute(int[] nums) {
        long best = Long.MIN_VALUE;                 // no subarray seen yet
        for (int i = 0; i < nums.length; i++) {     // choose the start of the subarray
            for (int j = i; j < nums.length; j++) { // choose the end of the subarray
                long sum = 0;                       // sum of nums[i..j], computed fresh
                for (int k = i; k <= j; k++) {
                    sum += nums[k];                 // add every element in the window
                }
                best = Math.max(best, sum);         // keep the largest sum seen so far
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: fix the start, grow the end with a running sum
    // =================================================================================
    // ? INTUITION
    // ?   sum(i..j) = sum(i..j-1) + nums[j]. So for a fixed start i, as j moves right I
    // ?   just add the new element to the sum I already have. Every subarray is still
    // ?   checked, but each costs O(1) instead of O(n).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In the brute force, when j moves from 5 to 6 I re-add elements i..5, which I
    // ?    had just added. Instead, for a fixed start i, I'll keep a running sum and just
    // ?    add nums[j] each time j moves right. That gives me the sum of every subarray
    // ?    in O(1), so the total drops to O(n^2) with O(1) space."
    //
    // * ALGORITHM
    //   1. For every start i: sum = 0.
    //   2.   For j from i to n-1: sum += nums[j]; best = max(best, sum).
    //   3. Return best.
    //
    // * DRY RUN  (nums = [-2, 1, -3, 4])
    //   i=0: sum -> -2, -1, -4, 0
    //   i=1: sum -> 1, -2, 2
    //   i=2: sum -> -3, 1
    //   i=3: sum -> 4               -> best = 4
    //
    // * COMPLEXITY
    //   Time : O(n^2) — two nested loops, O(1) work inside.
    //   Space: O(1).
    //
    // ! BOTTLENECK -> NEXT STEP
    // !   We still restart from scratch at every i. Look at i=0 above: the prefix [-2]
    // !   is negative, so EVERY subarray starting at 0 is worse than the same subarray
    // !   starting at 1. Starting over is only worth it when the running sum turns
    // !   negative. That observation gives one pass: Kadane's algorithm.
    // =================================================================================
    static long maxSubarrayBetter(int[] nums) {
        long best = Long.MIN_VALUE;
        for (int i = 0; i < nums.length; i++) {     // start of the subarray
            long sum = 0;                           // running sum of nums[i..j]
            for (int j = i; j < nums.length; j++) {
                sum += nums[j];                     // extend the window by one element: O(1)
                best = Math.max(best, sum);         // every (i, j) window is a candidate
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: Kadane's Algorithm
    // =================================================================================
    // ? INTUITION
    // ?   Walk left to right, keeping `sum` = the best sum of a subarray that ENDS at the
    // ?   current index. At each element there are only two choices:
    // ?     (a) extend the previous subarray: sum + nums[i]
    // ?     (b) start a new subarray here:    nums[i]
    // ?   (a) beats (b) exactly when the previous sum is positive. So: if the running sum
    // ?   becomes negative, reset it to 0. The next element then starts a fresh subarray,
    // ?   because adding a negative carry-over can only make it smaller.
    // ?   The global answer is the maximum `sum` seen at any index.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Can I do it in one pass? Suppose I'm walking left to right and I hold the sum
    // ?    of the subarray I'm currently building. If that sum is positive, it's worth
    // ?    carrying forward, since it adds to whatever comes next. If it goes negative,
    // ?    any subarray that keeps it will be smaller than the same subarray without it.
    // ?    So whenever my running sum drops below zero, I reset it to zero and start a
    // ?    new subarray from the next element. At every step I compare the running sum
    // ?    with my best answer. I update the answer BEFORE resetting, so an all-negative
    // ?    array still returns its largest element. That's Kadane's algorithm: O(n) time,
    // ?    O(1) space."
    //
    // * ALGORITHM
    //   1. sum = 0, best = -infinity.
    //   2. For each x in nums:
    //        a. sum += x            (extend the current subarray)
    //        b. best = max(best, sum)
    //        c. if sum < 0: sum = 0 (drop the useless negative prefix)
    //   3. Return best.
    //   Step (b) runs BEFORE step (c). That way an all-negative array still returns
    //   its largest element instead of 0.
    //
    // * DRY RUN  (nums = [-2, 1, -3, 4, -1, 2, 1, -5, 4])
    //   x  | sum after add | best | reset?
    //   -2 |      -2       |  -2  | yes -> sum = 0
    //    1 |       1       |   1  |
    //   -3 |      -2       |   1  | yes -> sum = 0
    //    4 |       4       |   4  |
    //   -1 |       3       |   4  |
    //    2 |       5       |   5  |
    //    1 |       6       |   6  |   <- subarray [4, -1, 2, 1]
    //   -5 |       1       |   6  |
    //    4 |       5       |   6  |
    //   Answer = 6.
    //
    // WHY IT WORKS (one-liner for the interviewer)
    //   Every optimal subarray starts right after a point where the running sum went
    //   negative (or at index 0). If it included a negative-sum prefix, removing that
    //   prefix would give a larger sum, which is a contradiction. Kadane's resets at
    //   exactly those points, so it considers every candidate that could be optimal.
    //   (DP view: dp[i] = max(nums[i], dp[i-1] + nums[i]), with dp kept in one variable.)
    //
    // * COMPLEXITY
    //   Time : O(n) — a single pass, O(1) work per element.
    //   Space: O(1) — two variables.
    //
    // ! EDGE CASES
    // !   - All negative [-3, -1, -2] -> -1 (works because best is updated before reset).
    // !   - Single element -> that element.
    // !   - Large values -> long avoids int overflow.
    // =================================================================================
    static long maxSubarray(int[] nums) {
        long sum = 0;                               // best sum of a subarray ending at the current index
        long best = Long.MIN_VALUE;                 // best sum seen anywhere so far
        for (int x : nums) {
            sum += x;                               // choice (a): extend the current subarray
            best = Math.max(best, sum);             // record BEFORE resetting (handles all-negative input)
            if (sum < 0) {
                sum = 0;                            // a negative prefix only hurts -> start fresh next time
            }
        }
        return best;
    }

    // =================================================================================
    // FOLLOW-UP — "Can you also return the subarray?"  (very commonly asked)
    // =================================================================================
    // ? INTUITION
    // ?   A new subarray starts whenever `sum` is 0 just before we add an element. That
    // ?   happens at the very start or right after a reset. Remember that index as
    // ?   `start`. Whenever `best` improves, the best subarray is [start, i].
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To return the subarray I only need to track where the current subarray began.
    // ?    A new one begins whenever my running sum is 0 before I add the element,
    // ?    which happens at the start and right after every reset. When my best answer
    // ?    improves, I record that start and the current index as the answer's range."
    //
    // * DRY RUN (same input): reset after -3 means start = 3 at x=4. best improves at
    //   i=3 (4), i=5 (5), i=6 (6) -> answer range [3, 6] = [4, -1, 2, 1].
    //
    // * COMPLEXITY: Time O(n), Space O(1) (plus the returned copy).
    // =================================================================================
    static int[] maxSubarrayWithRange(int[] nums) {
        long sum = 0, best = Long.MIN_VALUE;
        int start = 0;                              // where the CURRENT subarray started
        int ansStart = -1, ansEnd = -1;             // where the BEST subarray starts/ends
        for (int i = 0; i < nums.length; i++) {
            if (sum == 0) start = i;                // fresh subarray begins at i
            sum += nums[i];                         // extend it
            if (sum > best) {                       // found a better subarray
                best = sum;
                ansStart = start;                   // remember its boundaries
                ansEnd = i;
            }
            if (sum < 0) sum = 0;                   // discard negative prefix
        }
        return Arrays.copyOfRange(nums, ansStart, ansEnd + 1);
    }

    public static void main(String[] args) {
        int[] a = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        System.out.println("Brute  : " + maxSubarrayBrute(a));   // 6
        System.out.println("Better : " + maxSubarrayBetter(a));  // 6
        System.out.println("Kadane : " + maxSubarray(a));        // 6
        System.out.println("Range  : " + Arrays.toString(maxSubarrayWithRange(a))); // [4, -1, 2, 1]
        System.out.println("All negative: " + maxSubarray(new int[]{-3, -1, -2}));  // -1
    }
}
