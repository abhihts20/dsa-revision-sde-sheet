package a2z.m17_dp.grids;

import java.util.Arrays;

/**
 * =====================================================================================
 * #446 Minimum Falling Path Sum
 * https://takeuforward.org/practice/dsa/minimum-falling-path-sum
 * =====================================================================================
 *
 * PROBLEM
 *   Start anywhere in row 0; each step moves to the cell directly below or diagonally
 *   below-left/right. Minimum sum to reach the last row.
 *     [[2,1,3],[6,5,4],[7,8,9]]  ->  13   (1 -> 5 -> 7)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "VARIABLE start and end points. f(i, j) = min cost to reach (i, j) from row 0:
 *    f(i, j) = a[i][j] + min(f(i-1, j-1), f(i-1, j), f(i-1, j+1)),   f(0, j) = a[0][j]
 *  The answer is min over j of f(n-1, j).
 *  Recursion O(3^n) per start -> memo O(n*m) -> tabulation -> 1D row O(m) space."
 * =====================================================================================
 */
public class P446_MinimumFallingPathSum {

    static final int INF = (int) 1e9;

    // =================================================================================
    // * APPROACH 1 — Memoisation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each ending column call f(n-1, j); f memoised by
    // ?   (i, j); out-of-range columns return infinity. O(n*m)."
    // =================================================================================
    static int memo(int[][] a) {
        int n = a.length, m = a[0].length, best = INF;
        int[][] dp = new int[n][m];
        for (int[] r : dp) Arrays.fill(r, Integer.MIN_VALUE);
        for (int j = 0; j < m; j++) best = Math.min(best, f(n - 1, j, a, dp));
        return best;
    }

    private static int f(int i, int j, int[][] a, int[][] dp) {
        if (j < 0 || j >= a[0].length) return INF;  // fell off the grid
        if (i == 0) return a[0][j];
        if (dp[i][j] != Integer.MIN_VALUE) return dp[i][j];
        int up = f(i - 1, j, a, dp), ul = f(i - 1, j - 1, a, dp), ur = f(i - 1, j + 1, a, dp);
        return dp[i][j] = a[i][j] + Math.min(up, Math.min(ul, ur));
    }

    // =================================================================================
    // * APPROACH 2 — Tabulation
    // =================================================================================
    // * DRY RUN
    //   row0: [2, 1, 3]
    //   row1: 6+min(2,1)=7, 5+min(2,1,3)=6, 4+min(1,3)=5 -> [7, 6, 5]
    //   row2: 7+min(7,6)=13, 8+min(7,6,5)=13, 9+min(6,5)=14 -> min 13
    // =================================================================================
    static int tabulation(int[][] a) {
        int n = a.length, m = a[0].length;
        int[][] dp = new int[n][m];
        dp[0] = a[0].clone();
        for (int i = 1; i < n; i++)
            for (int j = 0; j < m; j++) {
                int best = dp[i - 1][j];
                if (j > 0) best = Math.min(best, dp[i - 1][j - 1]);
                if (j < m - 1) best = Math.min(best, dp[i - 1][j + 1]);
                dp[i][j] = a[i][j] + best;
            }
        return Arrays.stream(dp[n - 1]).min().getAsInt();
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: two rows
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Only the previous row is needed. O(n*m) time, O(m) space."
    // =================================================================================
    static int optimal(int[][] a) {
        int m = a[0].length;
        int[] prev = a[0].clone();
        for (int i = 1; i < a.length; i++) {
            int[] cur = new int[m];
            for (int j = 0; j < m; j++) {
                int best = prev[j];
                if (j > 0) best = Math.min(best, prev[j - 1]);
                if (j < m - 1) best = Math.min(best, prev[j + 1]);
                cur[j] = a[i][j] + best;
            }
            prev = cur;
        }
        return Arrays.stream(prev).min().getAsInt();
    }

    public static void main(String[] args) {
        int[][] a = {{2, 1, 3}, {6, 5, 4}, {7, 8, 9}};
        System.out.println(memo(a) + " " + tabulation(a) + " " + optimal(a));   // 13 13 13
    }
}
