package a2z.m17_dp.subsequences;

import java.util.Arrays;

/**
 * =====================================================================================
 * #457 Partition equal subset sum
 * https://takeuforward.org/practice/dsa/partition-equal-subset-sum
 * =====================================================================================
 *
 * PROBLEM
 *   Can the array be split into two subsets with equal sums?
 *     [1, 5, 11, 5]  ->  true   ([1,5,5] and [11])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "If the total is odd, it's impossible. Otherwise, I need ONE subset summing
 * to total/2, and the rest automatically sums to total/2 too. So this reduces to Subset Sum
 * with target = total/2." Memo O(n*S) -> 1D O(S) space.
 * =====================================================================================
 */
public class P457_PartitionEqualSubsetSum {

    // =================================================================================
    // * APPROACH 1 — Memoised subset sum
    //
    // * DRY RUN (a = [1, 5, 11, 5])
    //   total = 22. An odd total is rejected outright, since two equal integer halves
    //   cannot sum to it; here 22 is even, so the question becomes "is there a subset
    //   summing to half = 11?" — plain subset sum.
    //   States completed:
    //    order | (i, t)  | result | why
    //      1   | (1, 11) | false  | 1 != 11, and taking 5 needs (0, 6): 1 != 6
    //      2   | (2, 11) | TRUE   | take 11 -> t becomes 0, which returns true
    //      3   | (3, 11) | TRUE   | inherits from (2, 11) without taking the last 5
    //   -> true: {11} and {1, 5, 5} both sum to 11.
    //   Only 3 of the 4 * 12 = 48 slots were touched, and no cache hit occurred — the
    //   single element equal to half short-circuits the search almost immediately.
    //   ([1, 2, 3, 5] has total 11, odd, so it returns false before any DP runs.)
    //
    // =================================================================================
    static boolean memo(int[] a) {
        int total = Arrays.stream(a).sum();
        if (total % 2 == 1) return false;            // odd total can't split evenly
        int half = total / 2;
        int[][] dp = new int[a.length][half + 1];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(a.length - 1, half, a, dp);
    }

    private static boolean f(int i, int t, int[] a, int[][] dp) {
        if (t == 0) return true;
        if (i == 0) return a[0] == t;
        if (dp[i][t] != -1) return dp[i][t] == 1;
        boolean r = f(i - 1, t, a, dp) || (a[i] <= t && f(i - 1, t - a[i], a, dp));
        dp[i][t] = r ? 1 : 0;
        return r;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: 1D subset-sum DP
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "total = 22, half = 11. Reachable sums: {0} -> +1 {0,1} -> +5 {0,1,5,6} -> +11 {...,11}
    // ?    -> true. O(n * total/2) time, O(total/2) space."
    //
    // * DRY RUN (a = [1, 5, 11, 5], total = 22, half = 11)
    //   One boolean array of width half+1, swept RIGHT TO LEFT for each element.
    //   T marks a reachable sum; columns are t = 0..11:
    //    after element | dp (t = 0 .. 11)
    //      (seed)      | T...........      only the empty subset
    //        1         | TT..........      adds 1
    //        5         | TT...TT.....      adds 5 and 6 (= 1+5)
    //       11         | TT...TT....T      adds 11
    //        5         | TT...TT...TT      adds 10 (= 5+5) and 11 again (= 1+5+5)
    //   -> dp[11] = T.
    //   The descending loop is the crux: dp[t] |= dp[t - x] must read dp[t - x] from
    //   BEFORE this element was processed. Sweeping upward would let dp[t - x] already
    //   include x, so x could be used twice — that is exactly the difference between
    //   0/1 and unbounded knapsack, and reversing this one loop is what separates them.
    //   The loop also stops at t >= x, since a sum below x cannot include it.
    //
    // =================================================================================
    static boolean optimal(int[] a) {
        int total = Arrays.stream(a).sum();
        if (total % 2 == 1) return false;
        int half = total / 2;
        boolean[] dp = new boolean[half + 1];
        dp[0] = true;
        for (int x : a)
            for (int t = half; t >= x; t--) dp[t] |= dp[t - x];
        return dp[half];
    }

    public static void main(String[] args) {
        System.out.println(memo(new int[]{1, 5, 11, 5}) + " " + optimal(new int[]{1, 5, 11, 5}));   // true true
        System.out.println(memo(new int[]{1, 2, 3, 5}) + " " + optimal(new int[]{1, 2, 3, 5}));     // false false
    }
}
