package a2z.m17_dp.subsequences;

import java.util.Arrays;

/**
 * =====================================================================================
 * #460 Count partitions with given difference
 * https://takeuforward.org/practice/dsa/count-partitions-with-given-difference
 * =====================================================================================
 *
 * PROBLEM
 *   Count splits into S1, S2 with sum(S1) - sum(S2) = diff (S1 >= S2), mod 1e9+7.
 *     [5, 2, 6, 4], diff = 3  ->  1   ([6,4] vs [5,2])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT (algebra): "S1 + S2 = total and S1 - S2 = diff, so S2 = (total - diff) / 2.
 * If total - diff is negative or odd, the answer is 0. Otherwise count subsets with sum S2,
 * which is exactly Count Subsets with Sum K."
 * =====================================================================================
 */
public class P460_CountPartitionsWithDifference {

    static final int MOD = 1_000_000_007;

    // =================================================================================
    // * APPROACH 1 — BRUTE: enumerate assignments
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Put each element in S1 or S2 and count the matches. O(2^n)."
    // =================================================================================
    static int brute(int[] a, int diff) {
        return rec(0, 0, a, diff);
    }

    private static int rec(int i, int s1MinusS2, int[] a, int diff) {
        if (i == a.length) return s1MinusS2 == diff ? 1 : 0;
        return rec(i + 1, s1MinusS2 + a[i], a, diff) + rec(i + 1, s1MinusS2 - a[i], a, diff);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: reduce to count-subsets(target = (total - diff) / 2)
    // =================================================================================
    // * DRY RUN: total 17, diff 3 -> S2 = 7 -> subsets summing to 7: {5,2} -> 1
    // * COMPLEXITY: Time O(n * S2), Space O(S2).
    // =================================================================================
    static int optimal(int[] a, int diff) {
        int total = Arrays.stream(a).sum();
        if (total - diff < 0 || (total - diff) % 2 == 1) return 0;
        int target = (total - diff) / 2;
        int[] dp = new int[target + 1];
        dp[0] = 1;
        for (int x : a)
            for (int t = target; t >= x; t--) dp[t] = (dp[t] + dp[t - x]) % MOD;
        return dp[target];
    }

    public static void main(String[] args) {
        int[] a = {5, 2, 6, 4};
        System.out.println(brute(a, 3) + " " + optimal(a, 3));   // 1 1
        int[] b = {1, 1, 1, 1};
        System.out.println(brute(b, 0) + " " + optimal(b, 0));   // 6 6
    }
}
