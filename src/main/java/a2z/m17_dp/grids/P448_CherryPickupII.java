package a2z.m17_dp.grids;

import java.util.Arrays;

/**
 * =====================================================================================
 * #448 Cherry pickup II (3D DP)
 * https://takeuforward.org/practice/dsa/cherry-pickup-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Two robots start at (0, 0) and (0, m-1) and each step move down one row to col-1, col
 *   or col+1. A shared cell's cherries count once. Maximise the cherries.
 *     [[3,1,1],[2,5,1],[1,5,5],[2,1,1]]  ->  24
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * WHY NOT RUN ROBOT 1 GREEDILY, THEN ROBOT 2? "Their best paths interact through shared
 * cells; optimising separately can be suboptimal. Move them TOGETHER."
 *
 * STATE: both robots are always on the same row i, so the state is (i, j1, j2).
 *   f(i, j1, j2) = cherries(i, j1, j2) + max over 9 moves (d1, d2 in {-1,0,1}) of
 *                  f(i+1, j1+d1, j2+d2)
 *   cherries = a[i][j1] + a[i][j2] if j1 != j2, else a[i][j1]
 *   base: last row -> just the cherries. Out of bounds -> -infinity.
 * Complexity: n*m*m states x 9 moves = O(9 n m^2); space O(n m^2), reducible to O(m^2).
 * =====================================================================================
 */
public class P448_CherryPickupII {

    static final int NEG = (int) -1e9;

    // =================================================================================
    // * APPROACH 1 — Recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Recurse on (i, j1, j2) trying all 9 combined moves. O(9^n)."
    //
    // * DRY RUN (a = [[3,1,1], [2,5,1], [1,5,5], [2,1,1]], entered as rec(0, 0, 2))
    //   Both robots move down one row together, so a single row index i serves both;
    //   only their columns j1 and j2 differ. Each step tries all 3 x 3 = 9 column
    //   moves and keeps the best.
    //   The j1 == j2 test is the crux: standing on the same cell, the cherries are
    //   counted ONCE, not twice.
    //     rec(0, 0, 2): here = a[0][0] + a[0][2] = 3 + 1 = 4 (different columns)
    //      tries (j1,j2) = (0,1),(0,2),(0,3)x,(1,1),(1,2),(1,3)x,... at row 1
    //      |- rec(1, 0, 1): here = 2 + 5 = 7, best child 13 -> 20
    //      |- rec(1, 1, 1): here = 5 (SAME cell, counted once), best child 13 -> 18
    //      |- rec(1, 1, 2): here = 5 + 1 = 6, best child 13 -> 19
    //      |- ... six more, all smaller
    //      -> 4 + 20 = 24
    //   -> 24.
    //   Out-of-range columns return NEG so that Math.max never picks them; using 0
    //   instead would silently allow a robot to walk off the grid for free.
    //   The tree branches 9 ways per row, so plain recursion is O(9^n) — 9^4 here, but
    //   hopeless at n = 70. Every one of those branches lands on one of only m*m = 9
    //   distinct column pairs per row, which is exactly what memoising exploits.
    //
    // =================================================================================
    static int recursion(int[][] a) {
        return rec(0, 0, a[0].length - 1, a);
    }

    private static int rec(int i, int j1, int j2, int[][] a) {
        int m = a[0].length;
        if (j1 < 0 || j2 < 0 || j1 >= m || j2 >= m) return NEG;
        int here = j1 == j2 ? a[i][j1] : a[i][j1] + a[i][j2];
        if (i == a.length - 1) return here;
        int best = NEG;
        for (int d1 = -1; d1 <= 1; d1++)
            for (int d2 = -1; d2 <= 1; d2++) best = Math.max(best, rec(i + 1, j1 + d1, j2 + d2, a));
        return here + best;
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation dp[i][j1][j2]
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Cache the 3D state: O(n*m*m*9) time, O(n*m*m) space."
    //
    // * DRY RUN (a = [[3,1,1], [2,5,1], [1,5,5], [2,1,1]], dp is 4 x 3 x 3)
    //   The state is (row, column of robot 1, column of robot 2), so the table has
    //   n * m * m = 36 slots — but top-down only fills the ones actually REACHED
    //   from the start state (0, 0, m-1). Written as one m x m layer per row, with
    //   "." for a slot that stays MIN_VALUE:
    //     i = 0    [.,  ., 24]     only the start state is ever asked for
    //              [.,  .,  .]
    //              [.,  .,  .]
    //     i = 1    [., 20, 16]     the four pairs reachable in one step
    //              [., 18, 19]
    //              [.,  .,  .]
    //     i = 2    [4,  9,  9]     by row 2 every column pair is reachable
    //              [9,  8, 13]
    //              [9, 13,  7]
    //     i = 3    [.,  .,  .]     base row: returns `here` before the cache store
    //   -> dp[0][0][2] = 24.
    //   So 14 of the 36 slots are filled, which is the difference from bottom-up
    //   tabulation: that fills all 36 whether or not they can be reached. Row 3
    //   holds nothing at all because i == n-1 returns above the store line.
    //   The i = 2 layer is symmetric ([j1][j2] == [j2][j1]) since the robots are
    //   interchangeable; the upper layers look asymmetric only because the
    //   unreachable halves were never visited.
    //   14 states times 9 transitions, against O(9^n) for plain recursion.
    //
    // =================================================================================
    static int memo(int[][] a) {
        int n = a.length, m = a[0].length;
        int[][][] dp = new int[n][m][m];
        for (int[][] x : dp) for (int[] y : x) Arrays.fill(y, Integer.MIN_VALUE);
        return memo(0, 0, m - 1, a, dp);
    }

    private static int memo(int i, int j1, int j2, int[][] a, int[][][] dp) {
        int m = a[0].length;
        if (j1 < 0 || j2 < 0 || j1 >= m || j2 >= m) return NEG;
        if (dp[i][j1][j2] != Integer.MIN_VALUE) return dp[i][j1][j2];
        int here = j1 == j2 ? a[i][j1] : a[i][j1] + a[i][j2];
        if (i == a.length - 1) return dp[i][j1][j2] = here;
        int best = NEG;
        for (int d1 = -1; d1 <= 1; d1++)
            for (int d2 = -1; d2 <= 1; d2++) best = Math.max(best, memo(i + 1, j1 + d1, j2 + d2, a, dp));
        return dp[i][j1][j2] = here + best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: bottom-up with two m x m layers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Fill from the last row upward. front[j1][j2] holds the answer for row i+1. For row i
    // ?    and each (j1, j2), take here + the max over 9 valid neighbours in front. The answer
    // ?    is front[0][m-1] after row 0. O(9 n m^2) time, O(m^2) space."
    //
    // * DRY RUN (a = [[3,1,1], [2,5,1], [1,5,5], [2,1,1]])
    //   Only the row below is ever read, so two m x m layers suffice: front holds row
    //   i+1 while cur is built for row i.
    //   front is seeded from the last row, with the j1 == j2 diagonal counted once:
    //     front (i = 3)   [2, 3, 3]
    //                     [3, 1, 2]
    //                     [3, 2, 1]
    //   then each row collapses the one below it, taking the best of the 9 reachable
    //   (x, y) pairs and adding this row's cherries:
    //     i = 2           [4, 9, 9]        e.g. cur[1][2]: here = a[2][1] + a[2][2]
    //                     [9, 8, 13]       = 5 + 5 = 10, best reachable front
    //                     [9, 13, 7]       entry is 3, so 10 + 3 = 13
    //     i = 1           [11, 20, 16]
    //                     [20, 18, 19]
    //                     [16, 19, 14]
    //     i = 0           [23, 24, 24]
    //                     [24, 21, 22]
    //                     [24, 22, 20]
    //   -> front[0][m-1] = front[0][2] = 24.
    //   cur must be a fresh layer rather than an in-place update: every entry reads
    //   nine neighbours of the row below, so overwriting front as we go would mix the
    //   two rows together. Space falls from O(n*m*m) to O(m*m).
    //
    // =================================================================================
    static int optimal(int[][] a) {
        int n = a.length, m = a[0].length;
        int[][] front = new int[m][m];
        for (int j1 = 0; j1 < m; j1++)
            for (int j2 = 0; j2 < m; j2++) front[j1][j2] = j1 == j2 ? a[n - 1][j1] : a[n - 1][j1] + a[n - 1][j2];
        for (int i = n - 2; i >= 0; i--) {
            int[][] cur = new int[m][m];
            for (int j1 = 0; j1 < m; j1++)
                for (int j2 = 0; j2 < m; j2++) {
                    int here = j1 == j2 ? a[i][j1] : a[i][j1] + a[i][j2];
                    int best = NEG;
                    for (int d1 = -1; d1 <= 1; d1++)
                        for (int d2 = -1; d2 <= 1; d2++) {
                            int x = j1 + d1, y = j2 + d2;
                            if (x >= 0 && y >= 0 && x < m && y < m) best = Math.max(best, front[x][y]);
                        }
                    cur[j1][j2] = here + best;
                }
            front = cur;
        }
        return front[0][m - 1];
    }

    public static void main(String[] args) {
        int[][] a = {{3, 1, 1}, {2, 5, 1}, {1, 5, 5}, {2, 1, 1}};
        System.out.println(recursion(a) + " " + memo(a) + " " + optimal(a));   // 24 24 24
    }
}
