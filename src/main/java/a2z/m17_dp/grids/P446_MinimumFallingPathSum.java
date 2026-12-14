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
    //
    // * DRY RUN (a = [[2,1,3], [6,5,4], [7,8,9]])
    //   The caller tries every column of the last row and keeps the best, so there
    //   are three entry calls: f(2,0), f(2,1), f(2,2). Each looks up-left, up and
    //   up-right. dp is pre-filled with Integer.MIN_VALUE rather than -1, because a
    //   path sum could legitimately be negative and -1 would be ambiguous.
    //   Cells in the order they are COMPLETED (not the order first visited):
    //    order | cell  | up-left, up, up-right | a[i][j] + min | dp[i][j]
    //      1   | (1,0) | INF (off-grid), 2, 1  | 6 + 1 = 7     |   7
    //      2   | (1,1) | 2, 1, 3               | 5 + 1 = 6     |   6
    //      3   | (2,0) | INF, 7, 6             | 7 + 6 = 13    |  13
    //      4   | (1,2) | 1, 3, INF             | 4 + 1 = 5     |   5
    //      5   | (2,1) | 7, 6, 5               | 8 + 5 = 13    |  13
    //      6   | (2,2) | 6, 5, INF             | 9 + 5 = 14    |  14
    //   -> min(13, 13, 14) = 13, the path 1 -> 4 -> 8.
    //   Four cache hits along the way: (1,1), (1,0), (1,2), then (1,1) again. The
    //   middle cell of row 1 is wanted by all three entry calls and is computed
    //   only for the first. Row 0 is the base case, returning a[0][j] directly, so
    //   it is never stored.
    //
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
    //
    // * DRY RUN (a = [[2,1,3], [6,5,4], [7,8,9]])
    //   Only the previous row is ever read, so two rows suffice: prev holds the row
    //   above and cur is built from it.
    //    row | prev before | per-column: a[i][j] + min(prev[j-1], prev[j], prev[j+1])
    //     0  |      —      | prev = [2, 1, 3]  (the first row, copied as-is)
    //     1  | [2, 1, 3]   | j=0: 6 + min(2,1)   = 7
    //        |             | j=1: 5 + min(2,1,3) = 6
    //        |             | j=2: 4 + min(1,3)   = 5    -> cur = [7, 6, 5]
    //     2  | [7, 6, 5]   | j=0: 7 + min(7,6)   = 13
    //        |             | j=1: 8 + min(7,6,5) = 13
    //        |             | j=2: 9 + min(6,5)   = 14   -> cur = [13, 13, 14]
    //   -> min of the last row = 13.
    //   The j > 0 and j < m-1 guards replace the INF sentinels the recursion needed:
    //   at the edges there simply is no diagonal neighbour to consider.
    //   cur is a fresh array each row rather than an in-place update, because every
    //   column needs its neighbours' OLD values — overwriting prev[j-1] first would
    //   feed the current row back into itself.
    //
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
