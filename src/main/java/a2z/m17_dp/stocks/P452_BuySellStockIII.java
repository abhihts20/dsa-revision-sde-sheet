package a2z.m17_dp.stocks;

import java.util.Arrays;

/**
 * =====================================================================================
 * #452 Best time to buy and sell stock III (at most 2 transactions)
 * https://takeuforward.org/practice/dsa/best-time-to-buy-and-sell-stock-iii
 * =====================================================================================
 *
 * PROBLEM
 *   At most two transactions (one share at a time).
 *     [3, 3, 5, 0, 0, 3, 1, 4]  ->  6   (0 -> 3, 1 -> 4)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Add a third state dimension: cap = transactions left. A transaction completes on SELL,
 *  so selling decrements cap.
 *    f(i, buy, cap): cap == 0 or i == n -> 0
 *      buy: max(-a[i] + f(i+1, 0, cap), f(i+1, 1, cap))
 *      sell: max(a[i] + f(i+1, 1, cap-1), f(i+1, 0, cap))
 *  States n*2*3: O(6n) time; space-optimised to O(1) (2x3 table).
 *  Elegant O(1) version: 4 running variables buy1, sell1, buy2, sell2."
 * =====================================================================================
 */
public class P452_BuySellStockIII {

    // =================================================================================
    // * APPROACH 1 — Memoisation f(i, buy, cap)
    //
    // * DRY RUN (prices = [3, 3, 5, 0, 0, 3, 1, 4], at most 2 transactions)
    //   A third state joins (day, buy): cap, the transactions still available. cap is
    //   decremented on the SELL, not the buy, so a half-finished transaction cannot be
    //   counted — that choice is what makes cap == 0 a clean base case.
    //   The state table, by day (buy2 = free to buy with 2 left, sell1 = holding with 1
    //   left, and so on); "." means never reached:
    //    i | price | buy/cap2 | buy/cap1 | sell/cap2 | sell/cap1
    //    0 |   3   |    6     |    .     |     .     |     .
    //    1 |   3   |    6     |    .     |     9     |     .
    //    2 |   5   |    6     |    4     |     9     |     .
    //    3 |   0   |    6     |    4     |     6     |     4
    //   -> dp[0][1][2] = 6: buy at 0 (index 3) sell at 3 (index 5), then buy at 1
    //   (index 6) sell at 4 (index 7), i.e. 3 + 3.
    //   26 of the 8 * 2 * 3 = 48 slots were filled; the top-left corner stays empty
    //   because day 0 can only ever be entered with both transactions intact.
    //   Both base cases return 0 and both are needed: i == a.length (out of days) and
    //   cap == 0 (out of transactions).
    //
    // =================================================================================
    static int memo(int[] a) {
        int[][][] dp = new int[a.length][2][3];
        for (int[][] x : dp) for (int[] y : x) Arrays.fill(y, -1);
        return f(0, 1, 2, a, dp);
    }

    private static int f(int i, int buy, int cap, int[] a, int[][][] dp) {
        if (i == a.length || cap == 0) return 0;
        if (dp[i][buy][cap] != -1) return dp[i][buy][cap];
        int res;
        if (buy == 1) res = Math.max(-a[i] + f(i + 1, 0, cap, a, dp), f(i + 1, 1, cap, a, dp));
        else res = Math.max(a[i] + f(i + 1, 1, cap - 1, a, dp), f(i + 1, 0, cap, a, dp));
        return dp[i][buy][cap] = res;
    }

    // =================================================================================
    // * APPROACH 2 — Tabulation with two 2x3 layers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Iterate i from n-1 down, cap from 1..2, and buy in {0,1},
    // ?   reading from 'ahead'. cap = 0 stays 0. O(6n) time, O(1) space."
    //
    // * DRY RUN (prices = [3, 3, 5, 0, 0, 3, 1, 4])
    //   Two 2x3 layers (buy in {0,1} by cap in {0,1,2}), filled from the last day back.
    //   The cap = 0 column stays 0 throughout and is never written.
    //    i | price | buy/cap2 | buy/cap1 | sell/cap2 | sell/cap1
    //    7 |   4   |    0     |    0     |     4     |     4
    //    6 |   1   |    3     |    3     |     4     |     4
    //    5 |   3   |    3     |    3     |     6     |     4
    //    4 |   0   |    6     |    4     |     6     |     4
    //    3 |   0   |    6     |    4     |     6     |     4
    //    2 |   5   |    6     |    4     |     9     |     5
    //    1 |   3   |    6     |    4     |     9     |     5
    //    0 |   3   |    6     |    4     |     9     |     5
    //   -> cur[1][2] = 6.
    //   Unlike the memo table every slot is filled, including the ones top-down never
    //   asked about — compare sell/cap2 = 9 at day 0, a state that cannot actually
    //   arise (you cannot be holding a share on day 0 with both transactions unused).
    //   Harmless, but it is why the answer must be read from [1][2] specifically.
    //   The sell row reads ahead[1][cap-1], so cap must ascend within each day while
    //   i descends across days.
    //
    // =================================================================================
    static int tabulation(int[] a) {
        int[][] ahead = new int[2][3];
        for (int i = a.length - 1; i >= 0; i--) {
            int[][] cur = new int[2][3];
            for (int cap = 1; cap <= 2; cap++) {
                cur[1][cap] = Math.max(-a[i] + ahead[0][cap], ahead[1][cap]);
                cur[0][cap] = Math.max(a[i] + ahead[1][cap - 1], ahead[0][cap]);
            }
            ahead = cur;
        }
        return ahead[1][2];
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: four running states
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "buy1 = best balance after the 1st buy, sell1 after the 1st sell, buy2 after the 2nd
    // ?    buy (funded by sell1), sell2 after the 2nd sell. Each day:
    // ?      buy1 = max(buy1, -p)     sell1 = max(sell1, buy1 + p)
    // ?      buy2 = max(buy2, sell1 - p)   sell2 = max(sell2, buy2 + p)
    // ?    The answer is sell2. O(n), O(1)."
    //
    // * DRY RUN (abridged): after the 0 at day 3: buy1 = 0 ; at 3 -> sell1 = 3, buy2 = 3 - 1 = 2
    //   at day 6 (price 1) ; at 4 -> sell2 = 2 + 4 = 6
    // =================================================================================
    static int optimal(int[] a) {
        int buy1 = Integer.MIN_VALUE, sell1 = 0, buy2 = Integer.MIN_VALUE, sell2 = 0;
        for (int p : a) {
            buy1 = Math.max(buy1, -p);
            sell1 = Math.max(sell1, buy1 + p);
            buy2 = Math.max(buy2, sell1 - p);
            sell2 = Math.max(sell2, buy2 + p);
        }
        return sell2;
    }

    public static void main(String[] args) {
        int[] a = {3, 3, 5, 0, 0, 3, 1, 4};
        System.out.println(memo(a) + " " + tabulation(a) + " " + optimal(a));   // 6 6 6
    }
}
