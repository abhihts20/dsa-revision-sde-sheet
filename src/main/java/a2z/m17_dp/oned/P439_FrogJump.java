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
