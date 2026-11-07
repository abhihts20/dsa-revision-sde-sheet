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
    // APPROACH 1 — Memoisation f(i, tranNo) with 2k transaction steps
    // =================================================================================
    // INTERVIEW SCRIPT (say this)
    //   "Every buy and every sell is one 'step'; there are 2k steps. At step t: even -> buy
    //    or skip; odd -> sell or skip; taking an action advances t. When t == 2k or i == n,
    //    return 0. O(n * 2k)."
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
    // APPROACH 2 — OPTIMAL: running buy[j]/sell[j] arrays
    // =================================================================================
    // INTERVIEW SCRIPT (say this)
    //   "Generalise the four variables of Stock III: for j = 1..k, buy[j] = max(buy[j],
    //    sell[j-1] - p), sell[j] = max(sell[j], buy[j] + p). The answer is sell[k].
    //    If k >= n/2, use the greedy sum. O(n*k) time, O(k) space."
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
