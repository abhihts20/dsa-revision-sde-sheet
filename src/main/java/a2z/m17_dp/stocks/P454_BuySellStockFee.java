package a2z.m17_dp.stocks;

import java.util.Arrays;

/**
 * =====================================================================================
 * #454 Best time to buy and sell stock with transaction fee
 * https://takeuforward.org/practice/dsa/best-time-to-buy-and-sell-stock-with-cooldown-and-transaction-fees
 * =====================================================================================
 *
 * PROBLEM
 *   Unlimited transactions; each completed transaction pays 'fee'.
 *     [1, 3, 2, 8, 4, 9], fee = 2  ->  8   ((8-1-2) + (9-4-2))
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Stock II with one change: subtract the fee when SELLING. (The greedy 'sum of
 *  differences' no longer works, because merging rises saves fees.)
 *    buy:  max(-a[i] + f(i+1, 0), f(i+1, 1))
 *    sell: max(a[i] - fee + f(i+1, 1), f(i+1, 0))
 *  O(n) with O(1) space (two variables)."
 * =====================================================================================
 */
public class P454_BuySellStockFee {

    // =================================================================================
    // * APPROACH 1 — Memoisation
    //
    // * DRY RUN (prices = [1, 3, 2, 8, 4, 9], fee = 2)
    //   Same two states as unlimited trading, with the fee charged once per completed
    //   transaction — here deducted on the SELL (a - fee). Charging it on the buy would
    //   work equally well; charging it on both would double-count.
    //   The forward equivalent makes the progression easiest to read:
    //    price | free = max(free, hold + p - fee) | hold = max(hold, free - p)
    //      1   | 0                                | -1
    //      3   | max(0, -1 + 3 - 2) = 0           | -1
    //      2   | max(0, -1 + 2 - 2) = 0           | -1
    //      8   | max(0, -1 + 8 - 2) = 5           | -1
    //      4   | max(5, -1 + 4 - 2) = 5           | max(-1, 5 - 4) = 1
    //      9   | max(5, 1 + 9 - 2) = 8            | 1
    //   -> 8: buy at 1 sell at 8 (profit 7, minus fee 2 = 5), then buy at 4 sell at 9
    //   (profit 5, minus fee 2 = 3), total 8.
    //   Note the fee suppresses the small 1 -> 3 and 2 -> 8 style churn that unlimited
    //   trading would take: a 2-point gain is worth nothing once a 2-point fee is paid.
    //   dp here is pre-filled with Integer.MIN_VALUE rather than -1, because a profit of
    //   -1 is representable and -1 as "unknown" would be ambiguous.
    //
    // =================================================================================
    static int memo(int[] a, int fee) {
        int[][] dp = new int[a.length][2];
        for (int[] r : dp) Arrays.fill(r, Integer.MIN_VALUE);
        return f(0, 1, a, fee, dp);
    }

    private static int f(int i, int buy, int[] a, int fee, int[][] dp) {
        if (i == a.length) return 0;
        if (dp[i][buy] != Integer.MIN_VALUE) return dp[i][buy];
        if (buy == 1) return dp[i][buy] = Math.max(-a[i] + f(i + 1, 0, a, fee, dp), f(i + 1, 1, a, fee, dp));
        return dp[i][buy] = Math.max(a[i] - fee + f(i + 1, 1, a, fee, dp), f(i + 1, 0, a, fee, dp));
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: forward 2-state (hold / free)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "free = best profit holding nothing, hold = best profit holding a share. Each day:
    // ?    newFree = max(free, hold + p - fee) ; newHold = max(hold, free - p). The answer is
    // ?    free. O(n), O(1)."
    //
    // * DRY RUN: start free 0, hold -1 ; p3: free 0 ; p2: hold -1 ; p8: free 5 ;
    //   p4: hold max(-1, 5-4)=1 ; p9: free max(5, 1+9-2)=8 -> 8
    // =================================================================================
    static int optimal(int[] a, int fee) {
        int free = 0, hold = -a[0];
        for (int i = 1; i < a.length; i++) {
            int nf = Math.max(free, hold + a[i] - fee);
            int nh = Math.max(hold, free - a[i]);
            free = nf;
            hold = nh;
        }
        return free;
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 2, 8, 4, 9};
        System.out.println(memo(a, 2) + " " + optimal(a, 2));   // 8 8
    }
}
