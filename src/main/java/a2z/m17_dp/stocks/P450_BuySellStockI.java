package a2z.m17_dp.stocks;

/**
 * =====================================================================================
 * #450 Best time to buy and sell stock
 * https://takeuforward.org/practice/dsa/best-time-to-buy-and-sell-stock
 * =====================================================================================
 *
 * PROBLEM
 *   Buy once and sell once later. Max profit (0 if none).
 *     [7, 1, 5, 3, 6, 4]  ->  5   (buy 1, sell 6)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: all pairs i < j: O(n^2).
 * OPTIMAL (DP thinking): "If I sell on day i, the best buy is the MINIMUM price before i.
 *   So carry minSoFar (the DP state 'cheapest buy up to now') and maximise
 *   price - minSoFar. O(n), O(1)."
 * This is the base case for the whole stock series: later problems add states
 * (holding / not holding, transactions left, cooldown, fee).
 * =====================================================================================
 */
public class P450_BuySellStockI {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every buy/sell pair
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Two loops, track the max of a[j] - a[i]. O(n^2)."
    //
    // * DRY RUN (prices = [7, 1, 5, 3, 6, 4])
    //   Every (buy, sell) pair with buy before sell is tried; `best` starts at 0, so a
    //   loss is never reported — doing nothing is always allowed.
    //    i (buy) | a[i] | j values tried and a[j] - a[i]            | best after
    //      0     |  7   | -6, -2, -4, -1, -3  (all losses)          |  0
    //      1     |  1   | 4, 2, 5, 3                                |  5   <- the answer
    //      2     |  5   | -2, 1, -1                                 |  5
    //      3     |  3   | 3, 1                                      |  5
    //      4     |  6   | -2                                        |  5
    //      5     |  4   | (nothing to its right)                    |  5
    //   -> 5, buying at index 1 (price 1) and selling at index 4 (price 6).
    //   All 15 pairs are examined. The one-pass version keeps the minimum price seen
    //   so far instead, since the best sale on day j is always against the cheapest
    //   earlier day — no pair needs revisiting.
    //
    // =================================================================================
    static int brute(int[] a) {
        int best = 0;
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++) best = Math.max(best, a[j] - a[i]);
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: running minimum
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I scan once, keeping the cheapest price seen so far. For each day, the profit if
    // ?    I sell today is price - minSoFar; I keep the max. Then I update minSoFar. O(n), O(1)."
    //
    // * DRY RUN: 7 (min 7) ; 1 (min 1) ; 5 -> 4 ; 3 -> 2 ; 6 -> 5 ; 4 -> 3 => 5
    // =================================================================================
    static int maxProfit(int[] a) {
        int minSoFar = Integer.MAX_VALUE, best = 0;
        for (int p : a) {
            minSoFar = Math.min(minSoFar, p);        // best buy day up to today
            best = Math.max(best, p - minSoFar);     // sell today
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {7, 1, 5, 3, 6, 4};
        System.out.println(brute(a) + " " + maxProfit(a));   // 5 5
    }
}
