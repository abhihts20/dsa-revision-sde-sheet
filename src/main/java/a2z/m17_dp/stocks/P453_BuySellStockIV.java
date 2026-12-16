package a2z.m17_dp.stocks;

import java.util.Arrays;

/**
 * =====================================================================================
 * #453 Best time to buy and sell stock IV (at most k transactions)
 * https://takeuforward.org/practice/dsa/best-time-to-buy-and-sell-stock-iv
 * =====================================================================================
 *
 * PROBLEM
 *     [3, 2, 6, 5, 0, 3], k = 2  ->  7   (2 -> 6, 0 -> 3)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Exactly Stock III with cap = k. Two formulations:
 *  (a) f(i, buy, cap): O(n * 2 * k).
 *  (b) f(i, tranNo): tranNo in 0..2k-1; even = may buy, odd = may sell; one dimension
 *      fewer. Same complexity.
 *  Optimisation: if k >= n/2, the cap never binds, so solve it as unlimited (Stock II)."
 * =====================================================================================
 */
public class P453_BuySellStockIV {

    // =================================================================================
    // * APPROACH 1 — Memoisation f(i, tranNo) with 2k transaction steps
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every buy and every sell is one 'step'; there are 2k steps. At step t: even -> buy
    // ?    or skip; odd -> sell or skip; taking an action advances t. When t == 2k or i == n,
    // ?    return 0. O(n * 2k)."
    //
    // * DRY RUN (prices = [3, 2, 6, 5, 0, 3], k = 2)
    //   Instead of (buy, cap) this collapses to a single counter t running 0..2k-1:
    //   even t means the next action is a BUY, odd t means a SELL. t == 2k means all k
    //   transactions are done.
    //     act  = (t even ? -price : +price) + f(i+1, t+1)
    //     skip = f(i+1, t)
    //   -> 7, with 18 of the 6 * 4 = 24 states filled: buy at 2 (index 1) sell at 6
    //   (index 2) for +4, then buy at 0 (index 4) sell at 3 (index 5) for +3.
    //   The parity trick is the whole idea: one counter encodes both "how many
    //   transactions so far" and "am I holding", because those two always advance
    //   together. It halves the state space against a separate (buy, cap) pair and
    //   makes the base case a single comparison.
    //   ([3,3,5,0,0,3,1,4,2,7] gives 9 at k = 2 and 11 at k = 3 — more transactions
    //   never hurt, since extra capacity can always be left unused.)
    //
    // =================================================================================
    static int memo(int[] a, int k) {
        int[][] dp = new int[a.length][2 * k];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(0, 0, a, k, dp);
    }

    private static int f(int i, int t, int[] a, int k, int[][] dp) {
        if (i == a.length || t == 2 * k) return 0;
        if (dp[i][t] != -1) return dp[i][t];
        int act = (t % 2 == 0 ? -a[i] : a[i]) + f(i + 1, t + 1, a, k, dp);   // buy (even) / sell (odd)
        int skip = f(i + 1, t, a, k, dp);
        return dp[i][t] = Math.max(act, skip);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: running buy[j]/sell[j] arrays
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Generalise the four variables of Stock III. buy[j] = the best cash balance after
    // ?    making the j-th BUY (so it's usually negative), and sell[j] = the best balance
    // ?    after completing the j-th SELL, i.e. after j full transactions; sell[0] = 0 and
    // ?    buy[j] starts at -infinity. For each day's price p and each j = 1..k:
    // ?      buy[j]  = max(buy[j],  sell[j-1] - p)   // keep the old plan, or buy today using
    //                                              // the cash left after j-1 transactions
    //      sell[j] = max(sell[j], buy[j] + p)      // keep, or sell today the j-th share
    //    The answer is sell[k]. If k >= n/2, use the greedy sum. O(n*k) time, O(k) space.
    //    Example [3,2,6,5,0,3], k = 2: after day 3 (price 6) sell[1] = 6 - 2 = 4; at price
    //    0, buy[2] = sell[1] - 0 = 4; at price 3, sell[2] = 4 + 3 = 7, the answer."
    //
    // * DRY RUN (prices = [3, 2, 6, 5, 0, 3], k = 2)
    //   buy[j] is the best cash balance after making the j-th BUY (usually negative,
    //   since money has gone out), and sell[j] the best balance after completing the
    //   j-th SELL. Each price updates every j in one forward pass:
    //     buy[j]  = max(buy[j],  sell[j-1] - price)
    //     sell[j] = max(sell[j], buy[j]    + price)
    //    price | buy[1], buy[2] | sell[1], sell[2]
    //      3   |  -3, -3        |   0, 0
    //      2   |  -2, -2        |   0, 0
    //      6   |  -2, -2        |   4, 4
    //      5   |  -2, -1        |   4, 4
    //      0   |   0,  4        |   4, 4
    //      3   |   0,  4        |   4, 7
    //   -> sell[k] = sell[2] = 7.
    //   Updating buy[j] before sell[j] within the same price is deliberate and safe:
    //   sell[j] may then use a buy[j] made on the SAME day, which is a same-day
    //   buy-and-sell worth exactly 0 profit — never harmful, and it keeps the loop to
    //   one pass. buy[2] = 4 after price 0 reads oddly until you see it means
    //   "balance after the second buy", i.e. 4 banked from the first transaction minus
    //   a price of 0.
    //
    // =================================================================================
    static int optimal(int[] a, int k) {
        int n = a.length;
        if (k >= n / 2) {                            // unlimited effectively
            int p = 0;
            for (int i = 1; i < n; i++) p += Math.max(0, a[i] - a[i - 1]);
            return p;
        }
        int[] buy = new int[k + 1], sell = new int[k + 1];
        Arrays.fill(buy, Integer.MIN_VALUE);
        for (int p : a)
            for (int j = 1; j <= k; j++) {
                buy[j] = Math.max(buy[j], sell[j - 1] - p);
                sell[j] = Math.max(sell[j], buy[j] + p);
            }
        return sell[k];
    }

    public static void main(String[] args) {
        int[] a = {3, 2, 6, 5, 0, 3};
        System.out.println(memo(a, 2) + " " + optimal(a, 2));   // 7 7
        int[] b = {3, 3, 5, 0, 0, 3, 1, 4, 2, 7};
        System.out.println(memo(b, 2) + " " + optimal(b, 2) + " " + memo(b, 3) + " " + optimal(b, 3));   // 9 9 11 11
    }
}
