package a2z.m17_dp.subsequences;

import java.util.Arrays;

/**
 * =====================================================================================
 * #461 0 and 1 Knapsack
 * https://takeuforward.org/practice/dsa/0-and-1-knapsack
 * =====================================================================================
 *
 * PROBLEM
 *   Each item is taken whole or not at all. Maximise the value with total weight <= W.
 *     val = [60,100,120], wt = [10,20,30], W = 50  ->  220   (items 2 + 3)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * WHY NOT GREEDY BY value/weight? "Ratios 6, 5, 4 -> greedy takes items 1 and 2 = 160,
 * but 2 + 3 = 220. Greedy works only for FRACTIONAL knapsack."
 *
 * f(i, w) = best value using items 0..i with capacity w
 *   notTake = f(i-1, w) ; take = val[i] + f(i-1, w - wt[i]) if wt[i] <= w
 *   base i == 0: wt[0] <= w ? val[0] : 0
 * memo O(n*W) -> tabulation -> one row with w DESCENDING: O(W) space.
 * =====================================================================================
 */
public class P461_Knapsack01 {

    // =================================================================================
    // * APPROACH 1 — Recursion
    // =================================================================================
    static int recursion(int[] val, int[] wt, int W) {
        return rec(val.length - 1, W, val, wt);
    }

    private static int rec(int i, int w, int[] val, int[] wt) {
        if (i == 0) return wt[0] <= w ? val[0] : 0;
        int notTake = rec(i - 1, w, val, wt);
        int take = wt[i] <= w ? val[i] + rec(i - 1, w - wt[i], val, wt) : Integer.MIN_VALUE;
        return Math.max(notTake, take);
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation
    // =================================================================================
    static int memo(int[] val, int[] wt, int W) {
        int[][] dp = new int[val.length][W + 1];
        for (int[] r : dp) Arrays.fill(r, -1);
        return memo(val.length - 1, W, val, wt, dp);
    }

    private static int memo(int i, int w, int[] val, int[] wt, int[][] dp) {
        if (i == 0) return wt[0] <= w ? val[0] : 0;
        if (dp[i][w] != -1) return dp[i][w];
        int notTake = memo(i - 1, w, val, wt, dp);
        int take = wt[i] <= w ? val[i] + memo(i - 1, w - wt[i], val, wt, dp) : Integer.MIN_VALUE;
        return dp[i][w] = Math.max(notTake, take);
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation
    // =================================================================================
    static int tabulation(int[] val, int[] wt, int W) {
        int n = val.length;
        int[][] dp = new int[n][W + 1];
        for (int w = wt[0]; w <= W; w++) dp[0][w] = val[0];
        for (int i = 1; i < n; i++)
            for (int w = 0; w <= W; w++) {
                dp[i][w] = dp[i - 1][w];
                if (wt[i] <= w) dp[i][w] = Math.max(dp[i][w], val[i] + dp[i - 1][w - wt[i]]);
            }
        return dp[n - 1][W];
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: single row, capacity descending
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[w] = best value with capacity w. For each item, sweep w from W down to wt[i]:
    // ?    dp[w] = max(dp[w], val[i] + dp[w - wt[i]]). Going downward guarantees dp[w - wt]
    // ?    is from BEFORE this item, so each item is used at most once. O(n*W), O(W)."
    //
    // * DRY RUN (W = 50): item1 -> dp[10..50] = 60 ; item2 -> dp[30..50] = 160, dp[20..29] = 100 ;
    //   item3 -> dp[50] = max(160, 120 + dp[20] = 220) = 220
    // =================================================================================
    static int optimal(int[] val, int[] wt, int W) {
        int[] dp = new int[W + 1];
        for (int i = 0; i < val.length; i++)
            for (int w = W; w >= wt[i]; w--) dp[w] = Math.max(dp[w], val[i] + dp[w - wt[i]]);
        return dp[W];
    }

    public static void main(String[] args) {
        int[] val = {60, 100, 120}, wt = {10, 20, 30};
        System.out.println(recursion(val, wt, 50) + " " + memo(val, wt, 50) + " " + tabulation(val, wt, 50) + " " + optimal(val, wt, 50));   // 220 x4
    }
}
