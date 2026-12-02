package a2z.m10_greedy;

import java.util.Arrays;

/**
 * =====================================================================================
 * #261 Fractional Knapsack
 * https://takeuforward.org/practice/dsa/fractional-knapsack
 * =====================================================================================
 *
 * PROBLEM
 *   Items have values and weights; you may take FRACTIONS of items. Return the maximum
 *   total value that fits in the capacity.
 *     val = [100, 60], wt = [20, 10], capacity = 25
 *     -> take all of item 2 (60, w10), then 15/20 of item 1 (75) -> 135.000000
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "Because items are divisible, take items in decreasing VALUE PER UNIT
 *    WEIGHT. Fill completely while possible, then take a fraction of the next item."
 * 2. Contrast (common follow-up): "0/1 knapsack, where items can't be split, is NOT
 *    greedy. You need DP (#461). Greedy by ratio fails there: e.g. cap 50, items
 *    (60,10), (100,20), (120,30)."
 * 3. Approaches at a glance:
 *    | Approach                    | Time       | Space |
 *    |-----------------------------|------------|-------|
 *    | Repeatedly pick best ratio  | O(n^2)     | O(n)  |
 *    | Sort by ratio, one pass     | O(n log n) | O(n)  |
 * =====================================================================================
 */
public class P261_FractionalKnapsack {

    // =================================================================================
    // * APPROACH 1 — BRUTE-ish: repeatedly pick the unused item with the best ratio
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "While capacity remains, I scan all unused items for the highest value per weight,
    // ?    take as much of it as fits, and mark it used. Each pick is O(n), so O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static double knapsackBrute(int[] val, int[] wt, int cap) {
        boolean[] used = new boolean[val.length];
        double total = 0;
        double remaining = cap;
        while (remaining > 0) {
            int best = -1;
            for (int i = 0; i < val.length; i++) {
                if (!used[i] && (best == -1 || (double) val[i] / wt[i] > (double) val[best] / wt[best])) best = i;
            }
            if (best == -1) break;                   // no items left
            used[best] = true;
            double take = Math.min(wt[best], remaining);
            total += take * val[best] / wt[best];
            remaining -= take;
        }
        return total;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sort by value/weight descending, fill greedily
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort item indices by value-per-weight, highest first. Then I go down the list:
    // ?    if the whole item fits, I take all of it and reduce the capacity; otherwise I take
    // ?    the fraction remaining / weight of it and stop, since the knapsack is full.
    // ?    Sorting dominates: O(n log n)."
    //
    // * DRY RUN (val [100, 60], wt [20, 10], cap 25)
    //   ratios: item0 = 5, item1 = 6 -> order: item1, item0
    //   item1: w 10 <= 25 -> take all, value 60, cap 15
    //   item0: w 20 > 15  -> take 15/20 -> 0.75 * 100 = 75 -> total 135
    //
    // WHY GREEDY IS OPTIMAL
    //   Any unit of capacity should hold the most valuable "material" available; swapping
    //   a lower-ratio unit for a higher-ratio unit never decreases the total.
    //
    // * COMPLEXITY: Time O(n log n), Space O(n) for the index array.
    // =================================================================================
    static double knapsack(int[] val, int[] wt, int cap) {
        Integer[] idx = new Integer[val.length];
        for (int i = 0; i < idx.length; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Double.compare((double) val[b] / wt[b], (double) val[a] / wt[a]));
        double total = 0;
        int remaining = cap;
        for (int i : idx) {
            if (wt[i] <= remaining) {
                total += val[i];                     // take the whole item
                remaining -= wt[i];
            } else {
                total += (double) val[i] * remaining / wt[i];   // take a fraction and stop
                break;
            }
        }
        return total;
    }

    public static void main(String[] args) {
        System.out.printf("Brute : %.6f%n", knapsackBrute(new int[]{100, 60}, new int[]{20, 10}, 25)); // 135.000000
        System.out.printf("Greedy: %.6f%n", knapsack(new int[]{100, 60}, new int[]{20, 10}, 25));      // 135.000000
        System.out.printf("Greedy: %.6f%n", knapsack(new int[]{60, 100, 120}, new int[]{10, 20, 30}, 50)); // 240.000000
    }
}
