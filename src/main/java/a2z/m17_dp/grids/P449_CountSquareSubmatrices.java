package a2z.m17_dp.grids;

/**
 * =====================================================================================
 * #449 Count Square Submatrices with All Ones (DP-56)
 * https://takeuforward.org/learning/dsa/count-square-submatrices-with-all-ones
 * =====================================================================================
 *
 * PROBLEM
 *   Count all square submatrices made entirely of 1s.
 *     [[0,1,1,1],[1,1,1,1],[0,1,1,1]]  ->  15   (10 of size 1, 4 of size 2, 1 of size 3)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: for every top-left corner and every size, verify all cells: O(n*m*min^3).
 * OPTIMAL: dp[i][j] = side of the largest all-1 square whose BOTTOM-RIGHT corner is (i, j)
 *   = 1 + min(dp[i-1][j], dp[i][j-1], dp[i-1][j-1]) if a[i][j] == 1, else 0.
 *   A largest square of side k ending at (i, j) contains exactly k squares ending there
 *   (sides 1..k), so the answer = sum of all dp. O(n*m).
 * WHY min? "A square of side k ending at (i, j) needs squares of side k-1 ending at top,
 * left and top-left. The weakest of the three limits it."
 * =====================================================================================
 */
public class P449_CountSquareSubmatrices {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Try each top-left corner and each side length, growing
    // ?   the side while the new bottom row and right column are all 1 (stop at the first failure)."
    // =================================================================================
    static int brute(int[][] a) {
        int n = a.length, m = a[0].length, count = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                for (int k = 1; i + k <= n && j + k <= m; k++) {
                    boolean ok = true;
                    for (int x = i; x < i + k && ok; x++) if (a[x][j + k - 1] == 0) ok = false;   // new right column
                    for (int y = j; y < j + k && ok; y++) if (a[i + k - 1][y] == 0) ok = false;   // new bottom row
                    if (!ok) break;
                    count++;
                }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: dp of the largest square ending at each cell
    // =================================================================================
    // * DRY RUN (example)
    //   dp row0: 0 1 1 1
    //   dp row1: 1 1 2 2
    //   dp row2: 0 1 2 3
    //   sum = 3 + 6 + 6 = 15
    // * COMPLEXITY: Time O(n*m), Space O(n*m) (or O(m) with one row).
    // =================================================================================
    static int countSquares(int[][] a) {
        int n = a.length, m = a[0].length, total = 0;
        int[][] dp = new int[n][m];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++) {
                if (a[i][j] == 0) continue;
                if (i == 0 || j == 0) dp[i][j] = 1;  // first row/col: just the cell
                else dp[i][j] = 1 + Math.min(dp[i - 1][j], Math.min(dp[i][j - 1], dp[i - 1][j - 1]));
                total += dp[i][j];
            }
        return total;
    }

    public static void main(String[] args) {
        int[][] a = {{0, 1, 1, 1}, {1, 1, 1, 1}, {0, 1, 1, 1}};
        System.out.println(brute(a) + " " + countSquares(a));   // 15 15
    }
}
