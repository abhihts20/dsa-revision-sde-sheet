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
