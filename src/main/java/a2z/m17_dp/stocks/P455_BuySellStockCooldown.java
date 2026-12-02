package a2z.m17_dp.stocks;

import java.util.Arrays;

/**
 * =====================================================================================
 * #455 Best Time to Buy and Sell Stock with Cooldown
 * https://takeuforward.org/practice/dsa/best-time-to-buy-and-sell-stock-with-cooldown
 * =====================================================================================
 *
 * PROBLEM
 *   Unlimited transactions, but after selling you must wait one day before buying again.
 *     [1, 2, 3, 0, 2]  ->  3   (buy 1, sell 2, cooldown, buy 0, sell 2... = 1 + 2)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Stock II with one change: after SELLING on day i, the next state jumps to day i+2
 *  (skipping the cooldown day).
 *    buy:  max(-a[i] + f(i+1, 0), f(i+1, 1))
 *    sell: max(a[i] + f(i+2, 1), f(i+1, 0))
 *  Tabulation needs rows i+1 and i+2, so space-optimised it keeps 3 rows of 2 values:
 *  O(n) time, O(1) space."
 * =====================================================================================
 */
public class P455_BuySellStockCooldown {

    // =================================================================================
    // * APPROACH 1 — Memoisation
    // =================================================================================
    static int memo(int[] a) {
        int[][] dp = new int[a.length][2];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(0, 1, a, dp);
    }

    private static int f(int i, int buy, int[] a, int[][] dp) {
        if (i >= a.length) return 0;
        if (dp[i][buy] != -1) return dp[i][buy];
        if (buy == 1) return dp[i][buy] = Math.max(-a[i] + f(i + 1, 0, a, dp), f(i + 1, 1, a, dp));
        return dp[i][buy] = Math.max(a[i] + f(i + 2, 1, a, dp), f(i + 1, 0, a, dp));   // skip a day after selling
    }

    // =================================================================================
    // * APPROACH 2 — Tabulation
    // =================================================================================
    static int tabulation(int[] a) {
        int n = a.length;
        int[][] dp = new int[n + 2][2];
        for (int i = n - 1; i >= 0; i--) {
            dp[i][1] = Math.max(-a[i] + dp[i + 1][0], dp[i + 1][1]);
            dp[i][0] = Math.max(a[i] + dp[i + 2][1], dp[i + 1][0]);
        }
        return dp[0][1];
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: three-state forward DP (hold, sold, rest)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "hold = best while holding; sold = I sold today; rest = free and not in cooldown.
    // ?    Each day: hold' = max(hold, rest - p) ; sold' = hold + p ; rest' = max(rest, sold).
    // ?    The answer is max(sold, rest). O(n), O(1)."
    //
    // * DRY RUN: p1: hold -1, sold -inf, rest 0 ; p2: hold -1, sold 1, rest 0 ;
    //   p3: hold -1, sold 2, rest 1 ; p0: hold 1, sold -1, rest 2 ; p2: hold 1, sold 3, rest 2 -> 3
    // =================================================================================
    static int optimal(int[] a) {
        int hold = Integer.MIN_VALUE / 2, sold = Integer.MIN_VALUE / 2, rest = 0;
        for (int p : a) {
            int nh = Math.max(hold, rest - p);
            int ns = hold + p;
            int nr = Math.max(rest, sold);
            hold = nh;
            sold = ns;
            rest = nr;
        }
        return Math.max(sold, rest);
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 0, 2};
        System.out.println(memo(a) + " " + tabulation(a) + " " + optimal(a));   // 3 3 3
    }
}
