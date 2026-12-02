package a2z.m17_dp.grids;

import java.util.Arrays;

/**
 * =====================================================================================
 * #444 Grid unique paths
 * https://takeuforward.org/practice/dsa/grid-unique-paths
 * =====================================================================================
 *
 * PROBLEM
 *   Moving only right or down, count the paths from (0,0) to (m-1,n-1).
 *     m = 3, n = 3  ->  6
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "f(i, j) = number of ways to reach (i, j) = f(i-1, j) + f(i, j-1) (I arrived from above
 *  or from the left). f(0, 0) = 1; out of the grid = 0.
 *  Recursion O(2^(m+n)) -> memo O(m*n) -> tabulation O(m*n) -> 1 row O(n) space.
 *  BONUS OPTIMAL: combinatorics. Every path is (m-1) downs and (n-1) rights in some order,
 *  so the answer is C(m+n-2, m-1), computed in O(min(m, n)) with no extra space."
 * =====================================================================================
 */
public class P444_GridUniquePaths {

    // =================================================================================
    // * APPROACH 1 — Recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "f(i,j) = f(i-1,j) + f(i,j-1), base f(0,0) = 1. Exponential."
    // =================================================================================
    static int recursion(int m, int n) {
        return rec(m - 1, n - 1);
    }

    private static int rec(int i, int j) {
        if (i == 0 && j == 0) return 1;
        if (i < 0 || j < 0) return 0;
        return rec(i - 1, j) + rec(i, j - 1);
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Cache by (i, j). O(m*n) time, O(m*n) + O(m+n) stack."
    // =================================================================================
    static int memo(int m, int n) {
        int[][] dp = new int[m][n];
        for (int[] r : dp) Arrays.fill(r, -1);
        return memo(m - 1, n - 1, dp);
    }

    private static int memo(int i, int j, int[][] dp) {
        if (i == 0 && j == 0) return 1;
        if (i < 0 || j < 0) return 0;
        if (dp[i][j] != -1) return dp[i][j];
        return dp[i][j] = memo(i - 1, j, dp) + memo(i, j - 1, dp);
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation
    // =================================================================================
    // * DRY RUN (3x3)
    //   1 1 1
    //   1 2 3
    //   1 3 6  -> 6
    // =================================================================================
    static int tabulation(int m, int n) {
        int[][] dp = new int[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++) {
                if (i == 0 && j == 0) { dp[i][j] = 1; continue; }
                int up = i > 0 ? dp[i - 1][j] : 0;
                int left = j > 0 ? dp[i][j - 1] : 0;
                dp[i][j] = up + left;
            }
        return dp[m - 1][n - 1];
    }

    // =================================================================================
    // * APPROACH 4 — Space-optimised (one row)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Row i needs only row i-1, and in place dp[j] (old) is 'up'
    // ?   while dp[j-1] (new) is 'left'. O(n) space."
    // =================================================================================
    static int oneRow(int m, int n) {
        int[] dp = new int[n];
        Arrays.fill(dp, 1);                          // first row: all 1
        for (int i = 1; i < m; i++)
            for (int j = 1; j < n; j++) dp[j] += dp[j - 1];   // up + left
        return dp[n - 1];
    }

    // =================================================================================
    // * APPROACH 5 — OPTIMAL: combinatorics C(m+n-2, m-1)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A path is a sequence of (m-1) D's and (n-1) R's; choosing positions of the D's
    // ?    among m+n-2 moves gives C(m+n-2, r). I compute it incrementally as
    // ?    res = res * (N - r + i) / i, which stays an integer at each step. O(min(m,n)), O(1)."
    // =================================================================================
    static long combinatorics(int m, int n) {
        int N = m + n - 2, r = Math.min(m, n) - 1;
        long res = 1;
        for (int i = 1; i <= r; i++) res = res * (N - r + i) / i;
        return res;
    }

    public static void main(String[] args) {
        System.out.println(recursion(3, 3) + " " + memo(3, 3) + " " + tabulation(3, 3) + " " + oneRow(3, 3) + " " + combinatorics(3, 3));   // 6 x5
        System.out.println(tabulation(3, 7) + " " + combinatorics(3, 7));   // 28 28
    }
}
