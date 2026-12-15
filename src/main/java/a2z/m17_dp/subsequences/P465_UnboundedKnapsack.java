package a2z.m17_dp.subsequences;

import java.util.Arrays;

/**
 * =====================================================================================
 * #465 Unbounded knapsack
 * https://takeuforward.org/practice/dsa/unbounded-knapsack
 * =====================================================================================
 *
 * PROBLEM
 *   Items reusable any number of times; maximise the value within weight W.
 *     val = [5,11,13], wt = [2,4,6], W = 10  ->  27   (11 + 11 + 5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Same as 0/1 knapsack but taking an item keeps me at the same index:
 *    take = val[i] + f(i, w - wt[i])
 *  base i == 0: (w / wt[0]) * val[0]
 *  1D version iterates w ASCENDING (reuse allowed). O(n*W) time, O(W) space."
 * =====================================================================================
 */
public class P465_UnboundedKnapsack {

    // =================================================================================
    // * APPROACH 1 — Memoisation
    //
    // * DRY RUN (val = [5, 11, 13], wt = [2, 4, 6], W = 10)
    //   Unbounded: the take branch recurses on the same i, so an item can be reused.
    //   States completed:
    //    (i, w)   | notTake      | take = val[i] + f(i, w - wt[i]) | dp
    //    (1, 2)   | f(0,2) = 5   | 4 > 2 -> 0                      |  5
    //    (1, 6)   | f(0,6) = 15  | 11 + dp(1,2) = 16               | 16
    //    (1, 10)  | f(0,10) = 25 | 11 + dp(1,6) = 27               | 27
    //    (1, 0)   | 0            | 0                               |  0
    //    (1, 4)   | f(0,4) = 10  | 11 + dp(1,0) = 11               | 11
    //    (2, 4)   | dp(1,4) = 11 | 6 > 4 -> 0                      | 11
    //    (2, 10)  | dp(1,10) = 27| 13 + dp(2,4) = 24               | 27
    //   -> 27, from two of item 1 (weight 4 each, value 11) plus one of item 0
    //   (weight 2, value 5): 4 + 4 + 2 = 10 and 11 + 11 + 5 = 27.
    //   Taking item 2 is a trap the table rejects: 13 + 11 = 24 < 27 even though
    //   item 2 has the highest single value. The i == 0 base packs item 0 as many
    //   times as fit, (w / wt[0]) * val[0], rather than once.
    //
    // =================================================================================
    static int memo(int[] val, int[] wt, int W) {
        int[][] dp = new int[val.length][W + 1];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(val.length - 1, W, val, wt, dp);
    }

    private static int f(int i, int w, int[] val, int[] wt, int[][] dp) {
        if (i == 0) return (w / wt[0]) * val[0];     // fill with item 0 as much as possible
        if (dp[i][w] != -1) return dp[i][w];
        int notTake = f(i - 1, w, val, wt, dp);
        int take = wt[i] <= w ? val[i] + f(i, w - wt[i], val, wt, dp) : 0;
        return dp[i][w] = Math.max(notTake, take);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: 1D, capacity ascending
    // =================================================================================
    // * DRY RUN (W=10): item(2,5): dp[w] = 5*(w/2) -> dp[10]=25 ; item(4,11): dp[4]=11, dp[6]=16,
    //   dp[8]=22, dp[10]=max(25, 11+dp[6]=27)=27 ; item(6,13): dp[10]=max(27, 13+dp[4]=24)=27
    // =================================================================================
    static int optimal(int[] val, int[] wt, int W) {
        int[] dp = new int[W + 1];
        for (int i = 0; i < val.length; i++)
            for (int w = wt[i]; w <= W; w++) dp[w] = Math.max(dp[w], val[i] + dp[w - wt[i]]);
        return dp[W];
    }

    public static void main(String[] args) {
        int[] val = {5, 11, 13}, wt = {2, 4, 6};
        System.out.println(memo(val, wt, 10) + " " + optimal(val, wt, 10));   // 27 27
    }
}
