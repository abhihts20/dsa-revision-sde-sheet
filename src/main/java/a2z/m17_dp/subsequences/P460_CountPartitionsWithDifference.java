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
    //
    // * DRY RUN (a = [5, 2, 6, 4], diff = 3, total = 17)
    //   Each element is assigned to subset 1 (+) or subset 2 (-), and the running
    //   value tracks s1 - s2 directly. All 2^4 = 16 assignments are generated, and a
    //   leaf counts 1 when that difference equals diff.
    //   Since s1 + s2 = 17 and s1 - s2 = 3, the only split that can count is
    //   s1 = 10 against s2 = 7.
    //    assignment      | s1      | s2      | s1 - s2 | counts ?
    //    +5 +2 +6 +4     | 17      | 0       |   17    | no
    //    +5 +2 +6 -4     | 13      | 4       |    9    | no
    //    +5 -2 +6 +4     | 15      | 2       |   13    | no
    //    -5 +2 +6 +4     | 12      | 5       |    7    | no
    //    +5 +2 -6 -4     |  7      | 10      |   -3    | no (the mirror of the hit)
    //    -5 -2 +6 +4     | 10      | 7       |    3    | YES
    //    ... the remaining ten leaves all miss as well
    //   -> 1, the split {6, 4} against {5, 2}.
    //   Only one of the 16 leaves counts, and its mirror image lands on -3 rather
    //   than +3 — the sign of the difference matters here, so the two halves are not
    //   interchangeable the way they are in Minimum Subset Sum Difference.
    //   Nothing is pruned on the way down: feasibility is only decided at the leaves.
    //   ([1,1,1,1] with diff 0 gives 6, the C(4,2) ways to split four ones evenly.)
    //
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
