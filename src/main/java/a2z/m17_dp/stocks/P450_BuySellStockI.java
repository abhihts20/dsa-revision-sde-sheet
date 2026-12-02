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
