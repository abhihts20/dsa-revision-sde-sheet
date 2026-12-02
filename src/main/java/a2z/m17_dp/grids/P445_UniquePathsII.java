package a2z.m17_dp.grids;

import java.util.Arrays;

/**
 * =====================================================================================
 * #445 Unique paths II (with obstacles)
 * https://takeuforward.org/practice/dsa/unique-paths-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Same as Grid Unique Paths, but cells with 1 are blocked.
 *     [[0,0],[1,0]]  ->  1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Same recurrence with one extra base case: if (i, j) is an obstacle, f(i, j) = 0, since
 *  no path can pass through it. Combinatorics no longer applies, so DP is the answer:
 *  memo -> tabulation -> one row O(n) space."
 * Edge: start or end blocked -> 0.
 * =====================================================================================
 */
public class P445_UniquePathsII {

    // =================================================================================
    // * APPROACH 1 — Memoisation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "f(i,j) = 0 if blocked; 1 at the origin; else up + left. O(m*n)."
    // =================================================================================
    static int memo(int[][] g) {
        int m = g.length, n = g[0].length;
        int[][] dp = new int[m][n];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(m - 1, n - 1, g, dp);
    }

    private static int f(int i, int j, int[][] g, int[][] dp) {
        if (i < 0 || j < 0) return 0;
        if (g[i][j] == 1) return 0;                  // obstacle kills every path through it
        if (i == 0 && j == 0) return 1;
        if (dp[i][j] != -1) return dp[i][j];
        return dp[i][j] = f(i - 1, j, g, dp) + f(i, j - 1, g, dp);
    }

    // =================================================================================
    // * APPROACH 2 — Tabulation
    // =================================================================================
    // * DRY RUN ([[0,0],[1,0]]): dp = [[1,1],[0,1]] -> 1
    // =================================================================================
    static int tabulation(int[][] g) {
        int m = g.length, n = g[0].length;
        int[][] dp = new int[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++) {
                if (g[i][j] == 1) { dp[i][j] = 0; continue; }
                if (i == 0 && j == 0) { dp[i][j] = 1; continue; }
                dp[i][j] = (i > 0 ? dp[i - 1][j] : 0) + (j > 0 ? dp[i][j - 1] : 0);
            }
        return dp[m - 1][n - 1];
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: one row
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "dp[j] holds 'up'; reset it to 0 on obstacles; add left.
    // ?   O(m*n) time, O(n) space."
    // =================================================================================
    static int oneRow(int[][] g) {
        int n = g[0].length;
        int[] dp = new int[n];
        dp[0] = g[0][0] == 1 ? 0 : 1;
        for (int[] row : g)
            for (int j = 0; j < n; j++) {
                if (row[j] == 1) dp[j] = 0;
                else if (j > 0) dp[j] += dp[j - 1];
            }
        return dp[n - 1];
    }

    public static void main(String[] args) {
        int[][] g = {{0, 0}, {1, 0}};
        int[][] g2 = {{0, 0, 0}, {0, 1, 0}, {0, 0, 0}};
        System.out.println(memo(g) + " " + tabulation(g) + " " + oneRow(g));      // 1 1 1
        System.out.println(memo(g2) + " " + tabulation(g2) + " " + oneRow(g2));   // 2 2 2
    }
}
