package a2z.m17_dp.stocks;

import java.util.Arrays;

/**
 * =====================================================================================
 * #451 Best time to buy and sell stock II (unlimited transactions)
 * https://takeuforward.org/practice/dsa/best-time-to-buy-and-sell-stock-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Unlimited transactions, holding at most one share at a time.
 *     [7, 1, 5, 3, 6, 4]  ->  7   ((5-1) + (6-3))
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * STATE MACHINE DP (the template for the stock series):
 *   f(i, buy) = max profit from day i on, where buy = 1 means I'm allowed to buy (holding
 *   nothing) and buy = 0 means I hold a share and may sell.
 *     buy = 1: max( -a[i] + f(i+1, 0)   [buy] ,  f(i+1, 1)  [skip] )
 *     buy = 0: max( +a[i] + f(i+1, 1)   [sell],  f(i+1, 0)  [skip] )
 *     f(n, *) = 0
 *   memo O(2n) -> tabulation -> 4 variables O(1).
 * GREEDY ALTERNATIVE: sum every positive day-to-day difference (any rising run's profit
 * equals the sum of its daily gains). O(n), O(1).
 * =====================================================================================
 */
public class P451_BuySellStockII {

    // =================================================================================
    // * APPROACH 1 — Memoisation f(i, buy)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Two choices per state: transact or skip. 2n states. O(n)."
    // =================================================================================
    static int memo(int[] a) {
        int[][] dp = new int[a.length][2];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(0, 1, a, dp);
    }

    private static int f(int i, int buy, int[] a, int[][] dp) {
        if (i == a.length) return 0;
        if (dp[i][buy] != -1) return dp[i][buy];
        int res;
        if (buy == 1) res = Math.max(-a[i] + f(i + 1, 0, a, dp), f(i + 1, 1, a, dp));
        else res = Math.max(a[i] + f(i + 1, 1, a, dp), f(i + 1, 0, a, dp));
        return dp[i][buy] = res;
    }

    // =================================================================================
    // * APPROACH 2 — Tabulation (from the back)
    // =================================================================================
    static int tabulation(int[] a) {
        int n = a.length;
        int[][] dp = new int[n + 1][2];
        for (int i = n - 1; i >= 0; i--) {
            dp[i][1] = Math.max(-a[i] + dp[i + 1][0], dp[i + 1][1]);
            dp[i][0] = Math.max(a[i] + dp[i + 1][1], dp[i + 1][0]);
        }
        return dp[0][1];
    }

    // =================================================================================
    // * APPROACH 3 — Space-optimised (2 variables ahead)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Row i needs only row i+1: aheadBuy, aheadSell. O(1) space."
    // =================================================================================
    static int spaceOptimised(int[] a) {
        int aheadBuy = 0, aheadSell = 0;
        for (int i = a.length - 1; i >= 0; i--) {
            int curBuy = Math.max(-a[i] + aheadSell, aheadBuy);
            int curSell = Math.max(a[i] + aheadBuy, aheadSell);
            aheadBuy = curBuy;
            aheadSell = curSell;
        }
        return aheadBuy;
    }

    // =================================================================================
    // * APPROACH 4 — Greedy: collect every upward step
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Profit of buying at a valley and selling at the next peak
    //   = the sum of the positive daily differences in between. So just add each positive
    //   difference."
    // * DRY RUN: diffs -6, +4, -2, +3, -2 -> 4 + 3 = 7
    // =================================================================================
    static int greedy(int[] a) {
        int profit = 0;
        for (int i = 1; i < a.length; i++) if (a[i] > a[i - 1]) profit += a[i] - a[i - 1];
        return profit;
    }

    public static void main(String[] args) {
        int[] a = {7, 1, 5, 3, 6, 4};
        System.out.println(memo(a) + " " + tabulation(a) + " " + spaceOptimised(a) + " " + greedy(a));   // 7 x4
    }
}
