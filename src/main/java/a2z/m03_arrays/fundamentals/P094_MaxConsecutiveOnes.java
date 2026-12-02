package a2z.m03_arrays.fundamentals;

/**
 * =====================================================================================
 * #94 Maximum Consecutive Ones
 * https://takeuforward.org/practice/dsa/maximum-consecutive-ones
 * =====================================================================================
 *
 * PROBLEM
 *   In a binary array, return the length of the longest run of consecutive 1s.
 *     Input : [1, 0, 1, 1, 1, 0, 1]
 *     Output: 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "Only 0s and 1s?" "Empty array -> 0?"
 *
 * 2. Progression: "Brute: from every index extend while I see 1s, which is O(n^2) on
 *    an all-ones array. Optimal: one running counter that resets at every 0, O(n)."
 *
 * 3. KEY INSIGHT: "The length of the current streak ending at i only depends on the
 *    streak ending at i-1: +1 if nums[i] is 1, else 0."
 *
 * 4. Pattern recognition: the follow-up "you may flip up to k zeros" is Max
 *    Consecutive Ones III (#277), solved with a sliding window.
 *
 * 5. Approaches at a glance:
 *    | Approach                     | Time   | Space |
 *    |------------------------------|--------|-------|
 *    | Extend from every start      | O(n^2) | O(1)  |
 *    | Running counter              | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P094_MaxConsecutiveOnes {

    // =================================================================================
    // * APPROACH 1 — BRUTE: from every start, count how far the 1s go
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each index i I count how many consecutive 1s start there, by walking right
    // ?    until I hit a 0 or the end, and keep the maximum. On an all-ones array, that's
    // ?    n + (n-1) + ... = O(n^2). The waste is that a streak starting at i+1 is just
    // ?    the streak at i minus one; I'm recounting the same ones."
    //
    // * DRY RUN  ([1,0,1,1,1,0,1])
    //   i=0 -> 1 ; i=1 -> 0 ; i=2 -> 3 ; i=3 -> 2 ; i=4 -> 1 ; i=5 -> 0 ; i=6 -> 1  => 3
    //
    // * COMPLEXITY: Time O(n^2) worst, Space O(1).
    // =================================================================================
    static int maxOnesBrute(int[] nums) {
        int best = 0;
        for (int i = 0; i < nums.length; i++) {
            int len = 0;
            for (int j = i; j < nums.length && nums[j] == 1; j++) {
                len++;                              // extend the streak starting at i
            }
            best = Math.max(best, len);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: one running counter
    // =================================================================================
    // ? INTUITION
    // ?   count = length of the streak of 1s ENDING at the current index.
    // ?   A 1 extends the streak (count + 1). A 0 breaks it (count = 0).
    // ?   The answer is the largest count ever reached.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll keep a counter for the current run of ones. Walking through the array, if
    // ?    I see a 1, I increment the counter and update the maximum. If I see a 0, the
    // ?    run is broken, so I reset the counter to zero. Each element is processed once:
    // ?    O(n) time, O(1) space."
    //
    // * DRY RUN  ([1, 0, 1, 1, 1, 0, 1])
    //   i | x | count | best
    //   0 | 1 |   1   |  1
    //   1 | 0 |   0   |  1
    //   2 | 1 |   1   |  1
    //   3 | 1 |   2   |  2
    //   4 | 1 |   3   |  3
    //   5 | 0 |   0   |  3
    //   6 | 1 |   1   |  3   -> answer 3
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // ! EDGE CASES: all zeros -> 0; all ones -> n; empty -> 0.
    // =================================================================================
    static int maxOnes(int[] nums) {
        int count = 0;                              // current streak length
        int best = 0;                               // longest streak seen
        for (int x : nums) {
            if (x == 1) {
                count++;                            // streak continues
                best = Math.max(best, count);
            } else {
                count = 0;                          // a 0 breaks the streak
            }
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {1, 0, 1, 1, 1, 0, 1};
        System.out.println("Brute  : " + maxOnesBrute(a)); // 3
        System.out.println("Optimal: " + maxOnes(a));      // 3
    }
}
