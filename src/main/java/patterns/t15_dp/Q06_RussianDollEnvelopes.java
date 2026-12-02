package patterns.t15_dp;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q06 Russian Doll Envelopes                PATTERN: LIS in 2D (sort trick + binary search)
 * (LeetCode 354)
 * =====================================================================================
 *
 * PROBLEM
 *   Envelope (w, h) fits into another if BOTH dimensions are strictly smaller. Max nesting.
 *     [[5,4],[6,4],[6,7],[2,3]]  ->  3   ([2,3] -> [5,4] -> [6,7])
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * A chain increasing in two dimensions: sort by one, then LIS on the other.
 * THE TRICK: sort width ASCENDING and, for EQUAL widths, height DESCENDING. Then a strictly
 * increasing height subsequence can never pick two envelopes of the same width (their
 * heights are decreasing), so plain 1D LIS on heights is exactly the answer.
 *
 * | Approach                                   | Time       | Space |
 * |--------------------------------------------|------------|-------|
 * | Brute: O(n^2) LIS after sorting by width   | O(n^2)     | O(n)  |
 * | Optimal: sort trick + O(n log n) LIS       | O(n log n) | O(n)  |
 * =====================================================================================
 */
public class Q06_RussianDollEnvelopes {

    // =================================================================================
    // * APPROACH 1 — sort by width, quadratic LIS with a 2D check
    // =================================================================================
    static int quadratic(int[][] env) {
        int[][] e = env.clone();
        Arrays.sort(e, (a, b) -> a[0] - b[0]);
        int n = e.length, best = 0;
        int[] dp = new int[n];
        for (int i = 0; i < n; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++) if (e[j][0] < e[i][0] && e[j][1] < e[i][1]) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Sort by width ascending, and for ties by height DESCENDING. Now I only need the
    // ?    longest STRICTLY increasing subsequence of heights, using patience sorting with
    // ?    binary search. The descending tie-break stops two same-width envelopes from both
    // ?    appearing in an increasing run. O(n log n)."
    //
    // * DRY RUN: sorted [[2,3],[5,4],[6,7],[6,4]] -> heights [3,4,7,4]
    //   tails: [3] -> [3,4] -> [3,4,7] -> 4 replaces 4 -> length 3
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static int optimal(int[][] env) {
        int[][] e = env.clone();
        Arrays.sort(e, (a, b) -> a[0] != b[0] ? a[0] - b[0] : b[1] - a[1]);
        int[] h = new int[e.length];
        for (int i = 0; i < e.length; i++) h[i] = e[i][1];
        return PatternGuide.lis(h);
    }

    public static void main(String[] args) {
        int[][] a = {{5, 4}, {6, 4}, {6, 7}, {2, 3}}, b = {{1, 1}, {1, 1}, {1, 1}};
        System.out.println(quadratic(a) + " " + optimal(a));   // 3 3
        System.out.println(quadratic(b) + " " + optimal(b));   // 1 1
    }
}
