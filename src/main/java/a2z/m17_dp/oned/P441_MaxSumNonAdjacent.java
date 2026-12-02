package a2z.m17_dp.oned;

import java.util.Arrays;

/**
 * =====================================================================================
 * #441 Maximum sum of non adjacent elements
 * https://takeuforward.org/practice/dsa/maximum-sum-of-non-adjacent-elements
 * =====================================================================================
 *
 * PROBLEM
 *   Max sum of a subsequence with no two picked elements adjacent.
 *     [2, 1, 4, 9]  ->  11   (2 + 9)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "This is the 'pick / not pick' pattern on subsequences. At index i:
 *    pick:     nums[i] + f(i-2)    (can't take i-1)
 *    not pick: f(i-1)
 *  f(i) = max(pick, notPick), f(0) = nums[0], f(negative) = 0.
 *  Recursion O(2^n) -> memo O(n) -> tabulation O(n) -> two variables O(1) space."
 * WHY NOT GREEDY (take the biggest, skip neighbours)? [5, 6, 5] -> greedy takes 6, but
 * 5 + 5 = 10 is better.
 * =====================================================================================
 */
public class P441_MaxSumNonAdjacent {

    // =================================================================================
    // * APPROACH 1 — Recursion (pick / not pick)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "f(i) = max(nums[i] + f(i-2), f(i-1)). O(2^n)."
    // =================================================================================
    static int recursion(int[] a) {
        return rec(a.length - 1, a);
    }

    private static int rec(int i, int[] a) {
        if (i < 0) return 0;
        if (i == 0) return a[0];                     // only element left: take it
        return Math.max(a[i] + rec(i - 2, a), rec(i - 1, a));
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Cache f(i). O(n) time, O(n) space + stack."
    // =================================================================================
    static int memo(int[] a) {
        int[] dp = new int[a.length];
        Arrays.fill(dp, -1);
        return memo(a.length - 1, a, dp);
    }

    private static int memo(int i, int[] a, int[] dp) {
        if (i < 0) return 0;
        if (i == 0) return a[0];
        if (dp[i] != -1) return dp[i];
        return dp[i] = Math.max(a[i] + memo(i - 2, a, dp), memo(i - 1, a, dp));
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation
    // =================================================================================
    // * DRY RUN ([2,1,4,9]): dp0=2, dp1=max(1+0, 2)=2, dp2=max(4+2, 2)=6, dp3=max(9+2, 6)=11
    // =================================================================================
    static int tabulation(int[] a) {
        int n = a.length;
        int[] dp = new int[n];
        dp[0] = a[0];
        for (int i = 1; i < n; i++) {
            int pick = a[i] + (i > 1 ? dp[i - 2] : 0);
            int notPick = dp[i - 1];
            dp[i] = Math.max(pick, notPick);
        }
        return dp[n - 1];
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: O(1) space
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Keep prev = dp[i-1], prev2 = dp[i-2]. O(n) time, O(1) space."
    // =================================================================================
    static int optimal(int[] a) {
        int prev = a[0], prev2 = 0;
        for (int i = 1; i < a.length; i++) {
            int cur = Math.max(a[i] + prev2, prev);
            prev2 = prev;
            prev = cur;
        }
        return prev;
    }

    public static void main(String[] args) {
        int[] a = {2, 1, 4, 9};
        System.out.println(recursion(a) + " " + memo(a) + " " + tabulation(a) + " " + optimal(a));   // 11 x4
    }
}
