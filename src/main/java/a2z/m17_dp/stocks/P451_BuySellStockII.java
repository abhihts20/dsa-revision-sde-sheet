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
    //
    // * DRY RUN (prices = [7, 1, 5, 3, 6, 4], unlimited transactions)
    //   State is (day, buy) where buy = 1 means "free to buy" and buy = 0 means
    //   "holding a share, free to sell". Buying subtracts the price, selling adds it.
    //   States completed, working back from the last day:
    //    (i, buy) | price | choice taken                        | dp
    //    (5, 0)   |   4   | sell: 4 + 0 vs skip 0               |  4
    //    (5, 1)   |   4   | buy: -4 + 0 vs skip 0 -> skip       |  0
    //    (4, 1)   |   6   | buy: -6 + 4 = -2 vs skip 0 -> skip  |  0
    //    (4, 0)   |   6   | sell: 6 + 0 = 6 vs skip 4           |  6
    //    (3, 0)   |   3   | sell: 3 + 0 vs skip 6 -> skip       |  6
    //    (3, 1)   |   3   | buy: -3 + 6 = 3 vs skip 0           |  3
    //    (2, 1)   |   5   | buy: -5 + 6 = 1 vs skip 3 -> skip   |  3
    //    (2, 0)   |   5   | sell: 5 + 3 = 8 vs skip 6           |  8
    //    (1, 0)   |   1   | sell: 1 + 3 = 4 vs skip 8 -> skip   |  8
    //    (1, 1)   |   1   | buy: -1 + 8 = 7 vs skip 3           |  7
    //    (0, 1)   |   7   | buy: -7 + 8 = 1 vs skip 7 -> skip   |  7
    //   -> 7, from dp[0][1]: buy at 1 sell at 5 (+4), buy at 3 sell at 6 (+3).
    //   All 12 states are filled here. The i == a.length base returns 0: no days left,
    //   so no profit either way — note it does NOT forbid still holding a share, which
    //   is fine because a held share contributes nothing and is never optimal to keep.
    //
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
    //
    // * DRY RUN (prices = [7, 1, 5, 3, 6, 4])
    //   Same recurrence, filled from the back, with row n left as zeros to stand in for
    //   the "no days left" base case.
    //    i | price | dp[i][1] (free to buy)        | dp[i][0] (holding)
    //    5 |   4   | max(-4 + 0, 0) = 0            | max(4 + 0, 0) = 4
    //    4 |   6   | max(-6 + 4, 0) = 0            | max(6 + 0, 4) = 6
    //    3 |   3   | max(-3 + 6, 0) = 3            | max(3 + 0, 6) = 6
    //    2 |   5   | max(-5 + 6, 3) = 3            | max(5 + 3, 6) = 8
    //    1 |   1   | max(-1 + 8, 3) = 7            | max(1 + 3, 8) = 8
    //    0 |   7   | max(-7 + 8, 7) = 7            | max(7 + 7, 8) = 14
    //   -> dp[0][1] = 7.
    //   dp[0][0] = 14 is deliberately NOT the answer: it assumes a share is already
    //   held on day 0, which the problem does not grant. Reading the wrong one of the
    //   two columns is the classic slip here.
    //   The order within each iteration matters too: dp[i][1] reads dp[i+1][0], so the
    //   row below must be complete before this row starts — which is what the
    //   descending loop guarantees.
    //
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
    //
    // * DRY RUN (prices = [7, 1, 5, 3, 6, 4])
    //   Each row reads only the row one day AHEAD, so two scalars replace the table:
    //   aheadBuy = dp[i+1][1] and aheadSell = dp[i+1][0], both starting at 0.
    //    i | price | curBuy = max(-p + aheadSell, aheadBuy) | curSell = max(p + aheadBuy, aheadSell)
    //    5 |   4   | max(-4 + 0, 0) = 0                     | max(4 + 0, 0) = 4
    //    4 |   6   | max(-6 + 4, 0) = 0                     | max(6 + 0, 4) = 6
    //    3 |   3   | max(-3 + 6, 0) = 3                     | max(3 + 0, 6) = 6
    //    2 |   5   | max(-5 + 6, 3) = 3                     | max(5 + 3, 6) = 8
    //    1 |   1   | max(-1 + 8, 3) = 7                     | max(1 + 3, 8) = 8
    //    0 |   7   | max(-7 + 8, 7) = 7                     | max(7 + 7, 8) = 14
    //   -> aheadBuy = 7 after the loop.
    //   Both new values are computed into temporaries BEFORE either scalar is
    //   reassigned: curSell needs the old aheadBuy, so overwriting aheadBuy first
    //   would feed this day's value back into itself. Space O(1) instead of O(n).
    //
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
