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
