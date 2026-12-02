package a2z.m17_dp.oned;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * #440 Frog jump with K distances
 * https://takeuforward.org/practice/dsa/frog-jump-with-k-distances
 * =====================================================================================
 *
 * PROBLEM
 *   Like Frog Jump, but from i you may jump to any of i+1 .. i+k.
 *     [10, 30, 40, 50, 20], k = 3  ->  30   (0 -> 1 -> 4: 20 + 10)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * f(i) = min over j in 1..k with i-j >= 0 of f(i-j) + |h[i] - h[i-j]|
 * Recursion O(k^n) -> memo/tabulation O(n*k) time, O(n) space.
 * Space optimisation to O(k) is possible (a ring buffer of the last k values), but the
 * standard answer is O(n*k) / O(n).
 * (Note: a monotonic-deque speedup does NOT apply directly, because the cost depends on
 * both i and j through |h[i]-h[j]|.)
 * =====================================================================================
 */
public class P440_FrogJumpK {

    // =================================================================================
    // * APPROACH 1 — Recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Try all k previous positions; O(k^n)."
    // =================================================================================
    static int recursion(int[] h, int k) {
        return rec(h.length - 1, h, k);
    }

    private static int rec(int i, int[] h, int k) {
        if (i == 0) return 0;
        int best = Integer.MAX_VALUE;
        for (int j = 1; j <= k && i - j >= 0; j++) best = Math.min(best, rec(i - j, h, k) + Math.abs(h[i] - h[i - j]));
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "n states, each loops k: O(n*k) time, O(n) space."
    // =================================================================================
    static int memo(int[] h, int k) {
        int[] dp = new int[h.length];
        Arrays.fill(dp, -1);
        return memo(h.length - 1, h, k, dp);
    }

    private static int memo(int i, int[] h, int k, int[] dp) {
        if (i == 0) return 0;
        if (dp[i] != -1) return dp[i];
        int best = Integer.MAX_VALUE;
        for (int j = 1; j <= k && i - j >= 0; j++) best = Math.min(best, memo(i - j, h, k, dp) + Math.abs(h[i] - h[i - j]));
        return dp[i] = best;
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "dp[0] = 0; for i, dp[i] = min over the last k. O(n*k)."
    // * DRY RUN: dp0=0, dp1=20, dp2=min(20+10, 0+30)=30, dp3=min(30+10,20+20,0+40)=40,
    //          dp4=min(40+30, 30+20, 20+10)=30 -> 30
    // * COMPLEXITY: Time O(n*k), Space O(n).
    // =================================================================================
    static int tabulation(int[] h, int k) {
        int n = h.length;
        int[] dp = new int[n];
        for (int i = 1; i < n; i++) {
            dp[i] = Integer.MAX_VALUE;
            for (int j = 1; j <= k && i - j >= 0; j++) dp[i] = Math.min(dp[i], dp[i - j] + Math.abs(h[i] - h[i - j]));
        }
        return dp[n - 1];
    }

    // =================================================================================
    // * APPROACH 4 — O(k) space with a window of the last k dp values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "dp[i] uses only dp[i-k..i-1], so I keep a deque of
    // ?   (index, value) for the last k states. O(n*k) time, O(k) space."
    // =================================================================================
    static int spaceOptimised(int[] h, int k) {
        Deque<int[]> window = new ArrayDeque<>();    // (index, dp) of the last k states
        window.addLast(new int[]{0, 0});
        int cur = 0;
        for (int i = 1; i < h.length; i++) {
            cur = Integer.MAX_VALUE;
            for (int[] st : window) cur = Math.min(cur, st[1] + Math.abs(h[i] - h[st[0]]));
            window.addLast(new int[]{i, cur});
            if (window.size() > k) window.pollFirst();
        }
        return cur;
    }

    public static void main(String[] args) {
        int[] h = {10, 30, 40, 50, 20};
        System.out.println(recursion(h, 3) + " " + memo(h, 3) + " " + tabulation(h, 3) + " " + spaceOptimised(h, 3));   // 30 x4
    }
}
