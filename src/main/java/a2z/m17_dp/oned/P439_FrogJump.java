package a2z.m17_dp.oned;

import java.util.Arrays;

/**
 * =====================================================================================
 * #439 Frog Jump
 * https://takeuforward.org/practice/dsa/frog-jump
 * =====================================================================================
 *
 * PROBLEM
 *   From step 0, jump 1 or 2 steps; a jump i -> j costs |h[i] - h[j]|. Minimum total cost
 *   to reach the last step.
 *     [10, 20, 30, 10]  ->  20   (0 -> 1 -> 3: 10 + 10)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * WHY NOT GREEDY? "Always taking the cheaper next jump can be wrong. In [30,10,60,10,60,50]
 * greedy goes 0->1 (20) and later pays more. We must try BOTH options, which means
 * recursion and then DP."
 *
 * f(i) = minimum cost to reach i from 0
 *      = min( f(i-1) + |h[i]-h[i-1]| , f(i-2) + |h[i]-h[i-2]| (if i > 1) ),  f(0) = 0
 * Recursion O(2^n) -> memo O(n)/O(n) -> tabulation O(n)/O(n) -> two variables O(n)/O(1).
 * =====================================================================================
 */
public class P439_FrogJump {

    // =================================================================================
    // * APPROACH 1 — Recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "f(i) tries arriving from i-1 and from i-2 and takes the
    // ?   min. O(2^n)."
    //
    // * DRY RUN (h = [10, 20, 30, 10], called as rec(3))
    //   Each call asks "did I arrive from one step back or two?" and takes the cheaper.
    //     rec(3): one = rec(2) + |10-30| = rec(2) + 20
    //             two = rec(1) + |10-20| = rec(1) + 10
    //      |- rec(2): one = rec(1) + |30-20| = rec(1) + 10
    //      |          two = rec(0) + |30-10| = 0 + 20 = 20
    //      |   |- rec(1): one = rec(0) + |20-10| = 10
    //      |   |          two = i > 1 fails -> MAX_VALUE
    //      |   |          -> 10
    //      |   +- rec(2) = min(10 + 10, 20) = 20
    //      +- rec(1) = 10                    <- RECOMPUTED, second time
    //     rec(3) = min(20 + 20, 10 + 10) = min(40, 20) = 20
    //   -> 20, via index 0 -> 1 -> 3. rec(1) was evaluated twice even on four stones;
    //   the duplication compounds exponentially as n grows.
    //   The i > 1 guard matters: without it, h[i-2] would read off the front.
    //
    // =================================================================================
    static int recursion(int[] h) {
        return rec(h.length - 1, h);
    }

    private static int rec(int i, int[] h) {
        if (i == 0) return 0;
        int one = rec(i - 1, h) + Math.abs(h[i] - h[i - 1]);
        int two = i > 1 ? rec(i - 2, h) + Math.abs(h[i] - h[i - 2]) : Integer.MAX_VALUE;
        return Math.min(one, two);
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Cache f(i) in dp[i]; n states x O(1) = O(n)."
    //
    // * DRY RUN (h = [10, 20, 30, 10], dp = [-1, -1, -1, -1])
    //    call   | dp[i] on entry | work done                        | dp after
    //   memo(3) |      -1        | needs memo(2) and memo(1)        |
    //   memo(2) |      -1        | needs memo(1) and memo(0)        |
    //   memo(1) |      -1        | one = 0 + 10, two = MAX -> 10    | dp[1] = 10
    //   memo(0) |   base case    | returns 0, never stored          |
    //   memo(2) |  resumes       | min(10 + 10, 0 + 20) = 20        | dp[2] = 20
    //   memo(1) |      10        | CACHE HIT -> 10, no recursion    | unchanged
    //   memo(3) |  resumes       | min(20 + 20, 10 + 10) = 20       | dp[3] = 20
    //   -> 20, with dp = [-1, 10, 20, 20] at the end.
    //   dp[0] stays -1 because index 0 is the base case and returns before the store;
    //   that is harmless here, but it is why the table is read as "-1 means unsolved"
    //   rather than "-1 means unreachable".
    //
    // =================================================================================
    static int memo(int[] h) {
        int[] dp = new int[h.length];
        Arrays.fill(dp, -1);
        return memo(h.length - 1, h, dp);
    }

    private static int memo(int i, int[] h, int[] dp) {
        if (i == 0) return 0;
        if (dp[i] != -1) return dp[i];
        int one = memo(i - 1, h, dp) + Math.abs(h[i] - h[i - 1]);
        int two = i > 1 ? memo(i - 2, h, dp) + Math.abs(h[i] - h[i - 2]) : Integer.MAX_VALUE;
        return dp[i] = Math.min(one, two);
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "dp[0] = 0; for i = 1..n-1 apply the recurrence. O(n)."
    // * DRY RUN ([10,20,30,10]): dp0=0, dp1=10, dp2=min(10+10, 0+20)=20, dp3=min(20+20, 10+10)=20
    // =================================================================================
    static int tabulation(int[] h) {
        int n = h.length;
        int[] dp = new int[n];
        for (int i = 1; i < n; i++) {
            int one = dp[i - 1] + Math.abs(h[i] - h[i - 1]);
            int two = i > 1 ? dp[i - 2] + Math.abs(h[i] - h[i - 2]) : Integer.MAX_VALUE;
            dp[i] = Math.min(one, two);
        }
        return dp[n - 1];
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: O(1) space
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Only dp[i-1] and dp[i-2] are used, so keep two variables."
    //
    // * DRY RUN (h = [10, 20, 30, 10])
    //   dp[i] reads only dp[i-1] and dp[i-2], so prev holds dp[i-1], prev2 dp[i-2];
    //   both start at 0 because dp[0] = 0 (the frog starts on stone 0 for free).
    //    i | prev2 | prev | one = prev + |h[i]-h[i-1]| | two = prev2 + |h[i]-h[i-2]| | cur
    //    1 |   0   |  0   | 0 + |20-10| = 10           | i > 1 fails -> MAX          | 10
    //    2 |   0   | 10   | 10 + |30-20| = 20          | 0 + |30-10| = 20            | 20
    //    3 |  10   | 20   | 20 + |10-30| = 40          | 10 + |10-20| = 20           | 20
    //   -> prev = 20.
    //   At i = 3 the two-step jump wins (20 against 40), which is the path
    //   0 -> 1 -> 3. Same O(n) time as the table, O(1) space instead of O(n).
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(int[] h) {
        int prev = 0, prev2 = 0;                     // dp[i-1], dp[i-2]
        for (int i = 1; i < h.length; i++) {
            int one = prev + Math.abs(h[i] - h[i - 1]);
            int two = i > 1 ? prev2 + Math.abs(h[i] - h[i - 2]) : Integer.MAX_VALUE;
            int cur = Math.min(one, two);
            prev2 = prev;
            prev = cur;
        }
        return prev;
    }

    public static void main(String[] args) {
        int[] h = {10, 20, 30, 10};
        System.out.println(recursion(h) + " " + memo(h) + " " + tabulation(h) + " " + optimal(h));   // 20 x4
    }
}
