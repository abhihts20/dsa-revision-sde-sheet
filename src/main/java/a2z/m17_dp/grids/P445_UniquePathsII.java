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
    //
    // * DRY RUN (g = [[0,0,0], [0,1,0], [0,0,0]], one obstacle at (1,1))
    //   Four guards, in this order: off-grid returns 0, an obstacle returns 0 (no path
    //   may pass through it), the start returns 1, then the cache.
    //   Cells completed, in the order the recursion finishes them:
    //    order | cell  | computed as                  | dp[i][j]
    //      1   | (0,1) | 0 (off-grid) + 1 (start)     |   1
    //      2   | (0,2) | 0 + 1                        |   1
    //      3   | (1,2) | 1 (from (0,2)) + 0 (obstacle)|   1
    //      4   | (1,0) | 1 (from (0,0)) + 0           |   1
    //      5   | (2,0) | 1 + 0                        |   1
    //      6   | (2,1) | 0 (obstacle above) + 1       |   1
    //      7   | (2,2) | 1 (from (1,2)) + 1 (from (2,1)) | 2
    //      -1   1   1
    //       1  -1   1       -> 2
    //       1   1   2
    //   The obstacle at (1,1) never gets a dp entry: the g[i][j] == 1 test returns
    //   before the cache is consulted, so it stays -1 alongside the start cell.
    //   Not one cache hit occurred on this grid — the obstacle cuts the two routes
    //   apart, so no cell is reached twice. On an open grid the hits are what matter.
    //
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
    //
    // * DRY RUN (g = [[0,0,0], [0,1,0], [0,0,0]])
    //   One row is reused across all rows. dp[0] is seeded from the start cell, then
    //   every row is swept left to right: an obstacle zeroes its cell, otherwise the
    //   cell adds the one to its left (already current) to itself (still the row above).
    //    stage       | dp         | note
    //    seed        | [1, 0, 0]  | start is open, so dp[0] = 1
    //    after row 0 | [1, 1, 1]  | open row: each cell takes its left neighbour
    //    after row 1 | [1, 0, 1]  | dp[1] zeroed by the obstacle at (1,1);
    //                |            | dp[2] = 1 + 0 = 1
    //    after row 2 | [1, 1, 2]  | dp[1] = 0 + 1 = 1, dp[2] = 1 + 1 = 2
    //   -> dp[n-1] = 2.
    //   The j = 0 column is deliberately left alone unless it holds an obstacle: with
    //   no left neighbour it must carry forward the value from the row above, which is
    //   exactly what "else if (j > 0)" skips it into doing.
    //   Note the loop runs over row 0 as well, which is harmless: every cell just adds
    //   its left neighbour to a zero.
    //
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
