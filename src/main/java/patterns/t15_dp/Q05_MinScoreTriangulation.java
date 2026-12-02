package patterns.t15_dp;

/**
 * =====================================================================================
 * Q05 Minimum Score Triangulation of Polygon   PATTERN: interval DP
 * (LeetCode 1039)
 * =====================================================================================
 *
 * PROBLEM
 *   Convex polygon with vertex values v[0..n-1]. Triangulate it; each triangle (i,j,k)
 *   scores v[i]*v[j]*v[k]. Minimise the total.
 *     [1,2,3] -> 6        [3,7,4,5] -> 144        [1,3,1,4,1,5] -> 13
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Consider the polygon edge (i, j). In ANY triangulation it belongs to exactly one triangle
 * (i, k, j) with i < k < j, which splits the polygon into the sub-polygons (i..k) and
 * (k..j): independent subproblems on RANGES. That's interval DP, like matrix chain:
 *   f(i, j) = min over k of f(i, k) + f(k, j) + v[i]*v[k]*v[j],   f(i, i+1) = 0
 *
 * | Approach               | Time    | Space  |
 * |------------------------|---------|--------|
 * | Recursion              | exp.    | O(n)   |
 * | Memo                   | O(n^3)  | O(n^2) |
 * | Tabulation by length   | O(n^3)  | O(n^2) |
 * =====================================================================================
 */
public class Q05_MinScoreTriangulation {

    // * APPROACH 1 — recursion
    static int recursion(int[] v) { return rec(v, 0, v.length - 1); }

    private static int rec(int[] v, int i, int j) {
        if (j - i < 2) return 0;                      // an edge, no triangle
        int best = Integer.MAX_VALUE;
        for (int k = i + 1; k < j; k++) best = Math.min(best, rec(v, i, k) + rec(v, k, j) + v[i] * v[k] * v[j]);
        return best;
    }

    // * APPROACH 2 — memo
    static int memo(int[] v) { return memo(v, 0, v.length - 1, new Integer[v.length][v.length]); }

    private static int memo(int[] v, int i, int j, Integer[][] dp) {
        if (j - i < 2) return 0;
        if (dp[i][j] != null) return dp[i][j];
        int best = Integer.MAX_VALUE;
        for (int k = i + 1; k < j; k++) best = Math.min(best, memo(v, i, k, dp) + memo(v, k, j, dp) + v[i] * v[k] * v[j]);
        return dp[i][j] = best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (iterative): fill by increasing interval length
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[i][j] for j - i >= 2. Every subproblem (i,k), (k,j) is shorter, so iterate
    // ?    len = 2..n-1, then i, with j = i + len, and try each apex k. O(n^3) time,
    // ?    O(n^2) space."
    // * DRY RUN ([3,7,4,5]): dp[0][2] = 84, dp[1][3] = 140 ;
    //   dp[0][3] = min(k=1: 0 + 140 + 3*7*5 = 245, k=2: 84 + 0 + 3*4*5 = 144) = 144
    // =================================================================================
    static int optimal(int[] v) {
        int n = v.length;
        int[][] dp = new int[n][n];
        for (int len = 2; len < n; len++)
            for (int i = 0; i + len < n; i++) {
                int j = i + len;
                dp[i][j] = Integer.MAX_VALUE;
                for (int k = i + 1; k < j; k++) dp[i][j] = Math.min(dp[i][j], dp[i][k] + dp[k][j] + v[i] * v[k] * v[j]);
            }
        return dp[0][n - 1];
    }

    public static void main(String[] args) {
        for (int[] v : new int[][]{{1, 2, 3}, {3, 7, 4, 5}, {1, 3, 1, 4, 1, 5}})
            System.out.print(recursion(v) + "/" + memo(v) + "/" + optimal(v) + " ");   // 6 144 13
        System.out.println();
    }
}
