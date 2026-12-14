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
    //
    // * DRY RUN (3 x 3, entered as rec(2, 2) — the bottom-right cell)
    //   Each call splits into "came from above" and "came from the left":
    //     rec(2,2)
    //      |- rec(1,2)
    //      |   |- rec(0,2)
    //      |   |   |- rec(-1,2) = 0      (off the grid)
    //      |   |   +- rec(0,1)
    //      |   |       |- rec(-1,1) = 0
    //      |   |       +- rec(0,0) = 1   (the start)
    //      |   |       -> 1
    //      |   |   -> rec(0,2) = 1
    //      |   +- rec(1,1) ...           -> 2
    //      |   -> rec(1,2) = 3
    //      +- rec(2,1)                   -> 3   (mirror image of the above)
    //     -> rec(2,2) = 3 + 3 = 6
    //   The two base cases differ: (0,0) returns 1 because arriving at the start counts
    //   as one complete path, while a negative index returns 0 because that route does
    //   not exist. rec(1,1) and rec(0,1) are each reached down several branches, which
    //   is the duplication memoisation removes.
    //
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
    //
    // * DRY RUN (3 x 3, dp is 3x3 filled with -1, entered as memo(2, 2))
    //   The recursion is unchanged; dp[i][j] is written once each cell is solved.
    //   Cells are completed in the order the recursion unwinds, which is not the
    //   order they are first visited:
    //    order | cell  | computed as | dp[i][j]
    //      1   | (0,1) | 0 + 1       |   1
    //      2   | (0,2) | 0 + 1       |   1
    //      3   | (1,0) | 1 + 0       |   1
    //      4   | (1,1) | 1 + 1       |   2
    //      5   | (1,2) | 1 + 2       |   3
    //      6   | (2,0) | 1 + 0       |   1
    //      7   | (2,1) | 2 + 1       |   3
    //      8   | (2,2) | 3 + 3       |   6
    //   Three calls returned straight from the cache along the way: (0,1), (1,1)
    //   and (1,0). (0,0) is a base case and is returned without ever being stored,
    //   which is why it stays -1 in the finished table:
    //      -1   1   1
    //       1   2   3
    //       1   3   6     -> 6
    //   Eight cells solved once each: O(m*n) time instead of the exponential tree.
    //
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
    //
    // * DRY RUN (3 x 3)
    //   The full table only ever reads the row above and the cell to the left, so one
    //   row is enough: dp[j] holds the row above until it is overwritten, and dp[j-1]
    //   has already been updated to the current row.
    //   dp starts as the first row, all 1 (one way to walk straight along it):
    //    stage      | dp
    //    row 0      | [1, 1, 1]
    //    after row 1| [1, 2, 3]     dp[1] = 1+1 = 2, dp[2] = 1+2 = 3
    //    after row 2| [1, 3, 6]     dp[1] = 1+2 = 3, dp[2] = 3+3 = 6
    //   -> dp[n-1] = 6.
    //   Reading dp[j] BEFORE writing it is what makes the single row work: at that
    //   moment dp[j] is still the value from the row above (the "up" term) while
    //   dp[j-1] is already the current row (the "left" term). Iterating j upward is
    //   therefore mandatory — going downward would read the wrong generation.
    //   Space falls from O(m*n) to O(n).
    //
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
    //
    // * DRY RUN (3 x 3)
    //   Any path takes exactly (m-1) downs and (n-1) rights in some order, so the count
    //   is the number of ways to choose which of the m+n-2 moves are the downs:
    //     C(m+n-2, m-1), with N = m+n-2 total moves and r = min(m,n)-1 chosen.
    //   Here N = 3+3-2 = 4 and r = min(3,3)-1 = 2, so the answer is C(4, 2).
    //   The product form builds it one factor at a time, res = res * (N-r+i) / i:
    //    i | res before | res * (N - r + i) / i   | res after
    //    1 |     1      | 1 * (4-2+1) / 1 = 3     |    3
    //    2 |     3      | 3 * (4-2+2) / 2 = 6     |    6
    //   -> 6, matching all four DP approaches, in O(min(m,n)) time and O(1) space.
    //   Two details worth defending: r is taken as min(m,n)-1 to keep the loop short,
    //   and the multiplication precedes the division because res * (N-r+i) is always
    //   divisible by i at that point — reordering them would truncate.
    //   (3 x 7 gives N = 8, r = 2, so C(8, 2) = 28.)
    //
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
