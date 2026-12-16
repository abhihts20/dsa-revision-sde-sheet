package a2z.m17_dp.mcm;

import java.util.Arrays;

/**
 * =====================================================================================
 * #488 Minimum cost to cut the stick
 * https://takeuforward.org/practice/dsa/minimum-cost-to-cut-the-stick
 * =====================================================================================
 *
 * PROBLEM
 *   A stick of length n must be cut at the given positions (any order); each cut costs the
 *   current piece's length.
 *     n = 7, cuts = [1,3,4,5]  ->  16
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Partition DP on the CUTS array. Sort the cuts and add 0 and n as boundaries:
 *  c = [0, 1, 3, 4, 5, 7].
 *  f(i, j) = min cost to make all cuts c[i..j] inside the segment (c[i-1], c[j+1]):
 *    choose the FIRST cut k in [i..j]: cost = (c[j+1] - c[i-1]) + f(i, k-1) + f(k+1, j)
 *  Sorting makes the left and right subproblems independent (cuts left of k stay in the
 *  left piece). O(m^3) for m cuts, O(m^2) space."
 * =====================================================================================
 */
public class P488_MinCostCutStick {

    // =================================================================================
    // * APPROACH 1 — Memoisation
    //
    // * DRY RUN (stick of length 7, cuts at [1, 3, 4, 5])
    //   The cuts array is padded with the two ends and sorted: c = [0, 1, 3, 4, 5, 7].
    //   f(i, j) is the cheapest way to make cuts i..j, and the cost of the FIRST cut in
    //   that range is always the length of the piece being cut, c[j+1] - c[i-1] — which
    //   is why the padding exists.
    //   Ranges fill shortest first:
    //    range  | dp | meaning
    //    (1,1)  |  3 | cut at 1 inside the piece [0,3]
    //    (2,2)  |  3 | cut at 3 inside [1,4]
    //    (3,3)  |  2 | cut at 4 inside [3,5]
    //    (4,4)  |  3 | cut at 5 inside [4,7]
    //    (1,2)  |  7 | cuts 1 and 3 inside [0,4]
    //    (2,3)  |  6 | cuts 3 and 4 inside [1,5]
    //    (3,4)  |  6 | cuts 4 and 5 inside [3,7]
    //    (1,3)  | 10 |
    //    (2,4)  | 12 |
    //    (1,4)  | 16 | all four cuts in the full stick [0,7]
    //   -> dp[1][4] = 16: cut at 3 first (cost 7), then 1 in the left piece (cost 3),
    //   then 5 in the right piece (cost 4), then 4 (cost 2) — 7 + 3 + 4 + 2 = 16.
    //   The cost term does NOT depend on k, only on the range, so it factors out of the
    //   loop — a neat property worth pointing out, and the reason the recurrence looks
    //   like MCM despite the different problem.
    //
    // =================================================================================
    static int memo(int n, int[] cuts) {
        int m = cuts.length;
        int[] c = boundaries(n, cuts);
        int[][] dp = new int[m + 2][m + 2];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(1, m, c, dp);
    }

    private static int f(int i, int j, int[] c, int[][] dp) {
        if (i > j) return 0;
        if (dp[i][j] != -1) return dp[i][j];
        int best = Integer.MAX_VALUE;
        for (int k = i; k <= j; k++)
            best = Math.min(best, c[j + 1] - c[i - 1] + f(i, k - 1, c, dp) + f(k + 1, j, c, dp));
        return dp[i][j] = best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (iterative): tabulation
    // =================================================================================
    // * DRY RUN: c = [0,1,3,4,5,7] ; the best order is cut 3 first (cost 7), then the left
    //   piece [0,3] at 1 (cost 3), the right piece [3,7] at 5 (cost 4), then 4 (cost 2) -> 16
    // =================================================================================
    static int tabulation(int n, int[] cuts) {
        int m = cuts.length;
        int[] c = boundaries(n, cuts);
        int[][] dp = new int[m + 2][m + 2];
        for (int i = m; i >= 1; i--)
            for (int j = i; j <= m; j++) {
                dp[i][j] = Integer.MAX_VALUE;
                for (int k = i; k <= j; k++)
                    dp[i][j] = Math.min(dp[i][j], c[j + 1] - c[i - 1] + dp[i][k - 1] + dp[k + 1][j]);
            }
        return dp[1][m];
    }

    private static int[] boundaries(int n, int[] cuts) {
        int m = cuts.length;
        int[] c = new int[m + 2];
        int[] s = cuts.clone();
        Arrays.sort(s);
        System.arraycopy(s, 0, c, 1, m);
        c[m + 1] = n;                                // c[0] = 0
        return c;
    }

    public static void main(String[] args) {
        System.out.println(memo(7, new int[]{1, 3, 4, 5}) + " " + tabulation(7, new int[]{1, 3, 4, 5}));   // 16 16
    }
}
