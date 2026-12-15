package a2z.m17_dp.subsequences;

import java.util.Arrays;

/**
 * =====================================================================================
 * #458 Partition a set into two subsets with minimum absolute sum difference
 * https://takeuforward.org/practice/dsa/partition-a-set-into-two-subsets-with-minimum-absolute-sum-difference
 * =====================================================================================
 *
 * PROBLEM
 *     [3, 9, 7, 3]  ->  2   ([3,9] = 12 vs [7,3] = 10)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "If one subset sums to s1, the other is total - s1, so the difference is
 * |total - 2*s1|. So I need ALL achievable subset sums. The subset-sum DP's last row
 * dp[n-1][t] tells me exactly that, for every t in 0..total. Then minimise over the
 * achievable s1 <= total/2."
 * (Works for non-negative numbers; negative numbers need meet-in-the-middle.)
 * BRUTE: enumerate all 2^n subsets.
 * =====================================================================================
 */
public class P458_MinSubsetSumDifference {

    // =================================================================================
    // * APPROACH 1 — BRUTE: all subsets via recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Recurse include/exclude carrying s1; at the end evaluate
    // ?   |total - 2*s1|. O(2^n)."
    //
    // * DRY RUN (a = [3, 9, 7, 3], total = 22)
    //   Each element is pushed into subset 1 or subset 2, so the recursion walks all
    //   2^4 = 16 assignments and scores each leaf as |total - 2*s1|, where s1 is the
    //   first subset's sum — because s2 = total - s1, the gap is |s2 - s1|.
    //    s1 at the leaf | subsets                  | |22 - 2*s1|
    //         22        | all four / none          |     22
    //         19        | {3,9,7} / {3}            |     16
    //         13        | {3,3} ... {9,7} etc.     |      4
    //         12        | {9,3} / {3,7}            |      2   <- best
    //         10        | {3,7} / {9,3}            |      2   <- best (mirror image)
    //          9        | {9} / {3,7,3}            |      4
    //          0        | none / all four          |     22
    //   -> 2, from the split {9, 3} against {3, 7} (12 against 10).
    //   Every assignment has a mirror (swap the two subsets), so the 16 leaves cover
    //   only 8 distinct splits — the doubling is harmless but tells you the search is
    //   twice as large as it needs to be.
    //   O(2^n) leaves; the reachability table finds the same answer by asking which
    //   s1 values are achievable at all, then minimising over them.
    //
    // =================================================================================
    static int brute(int[] a) {
        return rec(0, 0, Arrays.stream(a).sum(), a);
    }

    private static int rec(int i, int s1, int total, int[] a) {
        if (i == a.length) return Math.abs(total - 2 * s1);
        return Math.min(rec(i + 1, s1 + a[i], total, a), rec(i + 1, s1, total, a));
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: subset-sum reachability table
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I build the 1D boolean dp over sums 0..total. Then, for s1 from total/2 down to 0,
    // ?    the first reachable s1 gives the minimum difference total - 2*s1 (the closer s1
    // ?    is to half, the smaller the difference). O(n * total) time, O(total) space."
    //
    // * DRY RUN: total 22 ; reachable sums include 10 (7+3) and 12 ; from 11 down: 11 no,
    //   10 yes -> 22 - 20 = 2
    // =================================================================================
    static int optimal(int[] a) {
        int total = Arrays.stream(a).sum();
        boolean[] dp = new boolean[total + 1];
        dp[0] = true;
        for (int x : a)
            for (int t = total; t >= x; t--) dp[t] |= dp[t - x];
        for (int s1 = total / 2; s1 >= 0; s1--) if (dp[s1]) return total - 2 * s1;
        return total;
    }

    public static void main(String[] args) {
        int[] a = {3, 9, 7, 3};
        System.out.println(brute(a) + " " + optimal(a));   // 2 2
    }
}
