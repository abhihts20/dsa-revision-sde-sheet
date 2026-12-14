package a2z.m17_dp.oned;

import java.util.Arrays;

/**
 * =====================================================================================
 * #438 Climbing stairs   (+ #437 Introduction to DP)
 * https://takeuforward.org/practice/dsa/climbing-stairs
 * =====================================================================================
 *
 * PROBLEM
 *   Climb 1 or 2 steps at a time. Number of distinct ways to reach step n from step 0.
 *     n = 4  ->  5   (1111, 112, 121, 211, 22)
 *
 * -------------------------------------------------------------------------------------
 * DP INTRODUCTION (#437): THE FRAMEWORK I SAY FOR EVERY DP PROBLEM
 * -------------------------------------------------------------------------------------
 *   1. Express the problem in terms of an INDEX/STATE: f(i) = answer for the subproblem
 *      at i.
 *   2. Try ALL choices at that state and combine them (sum for counting, min/max for
 *      optimisation).
 *   3. Base cases.
 *   Then the 4-step evolution, which matches the brute -> better -> optimal story:
 *     a) Plain recursion: exponential, because overlapping subproblems recompute.
 *     b) MEMOISATION (top-down): cache f(i) in dp[i]. Time = #states * work per state.
 *     c) TABULATION (bottom-up): fill dp[] from the base cases upward, so no recursion
 *        stack.
 *     d) SPACE OPTIMISATION: if dp[i] depends only on the last few states, keep only
 *        those variables.
 *   DP applies when there are OVERLAPPING SUBPROBLEMS and OPTIMAL SUBSTRUCTURE.
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS PROBLEM
 * -------------------------------------------------------------------------------------
 * "To stand on step i, my last move was either from i - 1 (1 step) or from i - 2 (2 steps).
 *  Those two sets of ways are disjoint, so f(i) = f(i-1) + f(i-2), with f(0) = 1 (standing
 *  still) and f(1) = 1. It's Fibonacci."
 *
 * | Approach           | Time    | Space  |
 * |--------------------|---------|--------|
 * | Recursion          | O(2^n)  | O(n)   |
 * | Memoisation        | O(n)    | O(n)   |
 * | Tabulation         | O(n)    | O(n)   |
 * | Two variables      | O(n)    | O(1)   |
 * (Matrix exponentiation gives O(log n), as a bonus mention.)
 * =====================================================================================
 */
public class P438_ClimbingStairs {

    // =================================================================================
    // * APPROACH 1 — Plain recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "ways(i) = ways(i-1) + ways(i-2), with ways(0) = ways(1) = 1. The recursion tree
    // ?    branches twice per level, so O(2^n). Notice that ways(n-2) is computed both from
    // ?    ways(n) and from ways(n-1). That overlap is why DP helps."
    //
    // * DRY RUN (n = 4)
    //   Every call splits into n-1 and n-2, so the same subproblems recur:
    //     f(4)
    //      |- f(3)
    //      |   |- f(2)
    //      |   |   |- f(1) = 1
    //      |   |   +- f(0) = 1      -> f(2) = 2
    //      |   +- f(1) = 1          -> f(3) = 3
    //      +- f(2)                  <- RECOMPUTED from scratch
    //          |- f(1) = 1
    //          +- f(0) = 1          -> f(2) = 2
    //     -> f(4) = 3 + 2 = 5
    //   f(2) was computed twice and f(1) three times. The duplication doubles with
    //   every extra step: the call count follows the Fibonacci numbers themselves, so
    //   n = 45 already means over a billion calls. Memoising the repeats is the fix.
    //
    // =================================================================================
    static int recursion(int n) {
        if (n <= 1) return 1;                        // one way: do nothing / one single step
        return recursion(n - 1) + recursion(n - 2);
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation (top-down)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same recursion, but I store each ways(i) in dp[i] the first time and return it
    // ?    directly afterwards. There are n + 1 states, each O(1): O(n) time, O(n) dp plus
    // ?    O(n) stack."
    //
    // * DRY RUN (n = 4, dp filled with -1 and indexed 0..4)
    //   The recursion is unchanged; only the first visit to a state does any work.
    //    call  | dp[i] on entry | action                        | dp after
    //    f(4)  |      -1        | recurse into f(3) and f(2)    |
    //    f(3)  |      -1        | recurse into f(2) and f(1)    |
    //    f(2)  |      -1        | f(1) = 1, f(0) = 1 -> store 2 | dp[2] = 2
    //    f(1)  |   base case    | return 1 without storing      |
    //    f(3)  |  resumes       | 2 + 1 -> store 3              | dp[3] = 3
    //    f(2)  |       2        | CACHE HIT -> return 2 at once | unchanged
    //    f(4)  |  resumes       | 3 + 2 -> store 5              | dp[4] = 5
    //   -> 5. The second f(2) returned without recursing, which is the whole saving:
    //   each of the n + 1 states is computed once, so the call count falls from
    //   exponential to O(n). Bases i <= 1 return 1 directly and are never stored.
    //
    // =================================================================================
    static int memo(int n) {
        int[] dp = new int[n + 1];
        Arrays.fill(dp, -1);
        return memo(n, dp);
    }

    private static int memo(int i, int[] dp) {
        if (i <= 1) return 1;
        if (dp[i] != -1) return dp[i];               // already solved
        return dp[i] = memo(i - 1, dp) + memo(i - 2, dp);
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation (bottom-up)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Turn it inside out: dp[0] = dp[1] = 1, then for i = 2..n, dp[i] = dp[i-1] + dp[i-2].
    // ?    No recursion stack. O(n) time and space."
    //
    // * DRY RUN (n = 4): dp = [1, 1, 2, 3, 5] -> 5
    // =================================================================================
    static int tabulation(int n) {
        int[] dp = new int[Math.max(2, n + 1)];
        dp[0] = 1;
        dp[1] = 1;
        for (int i = 2; i <= n; i++) dp[i] = dp[i - 1] + dp[i - 2];
        return dp[n];
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: space-optimised (two variables)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[i] needs only the previous two values, so I keep prev2 = dp[i-2] and
    // ?    prev = dp[i-1], and slide them forward. O(n) time, O(1) space."
    //
    // * DRY RUN (n = 4)
    //   dp[i] only ever reads dp[i-1] and dp[i-2], so two variables suffice:
    //   prev stands for dp[i-1] and prev2 for dp[i-2].
    //    i | prev2 | prev | cur = prev + prev2 | after shifting
    //    2 |   1   |  1   |      1 + 1 = 2     | prev2 = 1, prev = 2
    //    3 |   1   |  2   |      2 + 1 = 3     | prev2 = 2, prev = 3
    //    4 |   2   |  3   |      3 + 2 = 5     | prev2 = 3, prev = 5
    //   -> prev = 5.
    //   The shift order matters: prev2 must take the OLD prev before prev is
    //   overwritten, which is why cur is computed into a temporary first.
    //   Same O(n) time as the table, but O(1) space instead of O(n).
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(int n) {
        int prev2 = 1, prev = 1;                     // dp[0], dp[1]
        for (int i = 2; i <= n; i++) {
            int cur = prev + prev2;
            prev2 = prev;
            prev = cur;
        }
        return prev;
    }

    public static void main(String[] args) {
        System.out.println(recursion(4) + " " + memo(4) + " " + tabulation(4) + " " + optimal(4));   // 5 5 5 5
    }
}
