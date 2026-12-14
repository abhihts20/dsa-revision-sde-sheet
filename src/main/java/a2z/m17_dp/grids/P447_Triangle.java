package a2z.m17_dp.grids;

import java.util.Arrays;

/**
 * =====================================================================================
 * #447 Triangle
 * https://takeuforward.org/practice/dsa/triangle
 * =====================================================================================
 *
 * PROBLEM
 *   From the top, move to index j or j+1 in the next row. Minimum path sum to the bottom.
 *     [[2],[3,4],[6,5,7],[4,1,8,3]]  ->  11   (2 + 3 + 5 + 1)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Fixed start, VARIABLE end (any cell in the last row). Trick: recurse from the FIXED
 *  point. f(i, j) = min path from (i, j) down to the bottom:
 *    f(i, j) = t[i][j] + min(f(i+1, j), f(i+1, j+1)),   f(n-1, j) = t[n-1][j]
 *  The answer is f(0, 0). Tabulation then runs bottom-up, from the last row upward,
 *  avoiding the 'min over the last row' step.
 *  Memo O(n^2) -> tabulation O(n^2) -> one row O(n) space."
 * =====================================================================================
 */
public class P447_Triangle {

    // =================================================================================
    // * APPROACH 1 — Recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Try both children at each level; O(2^n)."
    //
    // * DRY RUN (t = [[2], [3,4], [6,5,7], [4,1,8,3]], entered as rec(0, 0))
    //   From (i, j) a step goes either straight down to (i+1, j) or down-right to
    //   (i+1, j+1); the last row is the base case and returns its own value.
    //     rec(0,0) = 2 + min(rec(1,0), rec(1,1))
    //      |- rec(1,0) = 3 + min(rec(2,0), rec(2,1))
    //      |   |- rec(2,0) = 6 + min(4, 1) = 7
    //      |   +- rec(2,1) = 5 + min(1, 8) = 6
    //      |   -> 3 + min(7, 6) = 9
    //      +- rec(1,1) = 4 + min(rec(2,1), rec(2,2))
    //          |- rec(2,1) = 6          <- RECOMPUTED (already solved above)
    //          +- rec(2,2) = 7 + min(8, 3) = 10
    //          -> 4 + min(6, 10) = 10
    //     -> 2 + min(9, 10) = 11
    //   -> 11, the path 2 -> 3 -> 5 -> 1.
    //   A triangle needs no bounds check on j: row i has exactly i+1 entries, so
    //   j+1 is always valid in row i+1. rec(2,1) is the first shared cell; in a taller
    //   triangle every interior cell is reached from two parents.
    //
    // =================================================================================
    static int recursion(int[][] t) {
        return rec(0, 0, t);
    }

    private static int rec(int i, int j, int[][] t) {
        if (i == t.length - 1) return t[i][j];
        return t[i][j] + Math.min(rec(i + 1, j, t), rec(i + 1, j + 1, t));
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation
    //
    // * DRY RUN (t = [[2], [3,4], [6,5,7], [4,1,8,3]], dp filled with MIN_VALUE)
    //   Same recursion; each cell is computed once. In order of COMPLETION:
    //    order | cell  | t[i][j] + min(down, down-right) | dp[i][j]
    //      1   | (2,0) | 6 + min(4, 1)                   |   7
    //      2   | (2,1) | 5 + min(1, 8)                   |   6
    //      3   | (1,0) | 3 + min(7, 6)                   |   9
    //      4   | (2,2) | 7 + min(8, 3)                   |  10
    //      5   | (1,1) | 4 + min(6, 10)                  |  10
    //      6   | (0,0) | 2 + min(9, 10)                  |  11
    //   Exactly one cache hit on this triangle: (2,1), wanted by both (1,0) and (1,1).
    //   -> 11.
    //   MIN_VALUE is the "unsolved" marker rather than -1, since a triangle may hold
    //   negative numbers and a path sum of -1 is perfectly legal.
    //   The last row is never stored: i == t.length - 1 returns before the cache line.
    //
    // =================================================================================
    static int memo(int[][] t) {
        int[][] dp = new int[t.length][t.length];
        for (int[] r : dp) Arrays.fill(r, Integer.MIN_VALUE);
        return memo(0, 0, t, dp);
    }

    private static int memo(int i, int j, int[][] t, int[][] dp) {
        if (i == t.length - 1) return t[i][j];
        if (dp[i][j] != Integer.MIN_VALUE) return dp[i][j];
        return dp[i][j] = t[i][j] + Math.min(memo(i + 1, j, t, dp), memo(i + 1, j + 1, t, dp));
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation (bottom-up)
    // =================================================================================
    // * DRY RUN
    //   last row: [4, 1, 8, 3]
    //   row 2:    6+min(4,1)=7, 5+min(1,8)=6, 7+min(8,3)=10 -> [7, 6, 10]
    //   row 1:    3+min(7,6)=9, 4+min(6,10)=10 -> [9, 10]
    //   row 0:    2+min(9,10)=11
    // =================================================================================
    static int tabulation(int[][] t) {
        int n = t.length;
        int[][] dp = new int[n][n];
        for (int j = 0; j < n; j++) dp[n - 1][j] = t[n - 1][j];
        for (int i = n - 2; i >= 0; i--)
            for (int j = 0; j <= i; j++) dp[i][j] = t[i][j] + Math.min(dp[i + 1][j], dp[i + 1][j + 1]);
        return dp[0][0];
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: one row, in place
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Keep a single array initialised to the last row, update it
    // ?   left to right per row upward (dp[j] reads dp[j] and dp[j+1], which aren't yet
    // ?   overwritten for this row). O(n^2) time, O(n) space."
    //
    // * DRY RUN (t = [[2], [3,4], [6,5,7], [4,1,8,3]])
    //   One array, seeded with the bottom row, is collapsed upward in place. Row i has
    //   i+1 cells, so the sweep shortens as it climbs.
    //    stage       | dp (live part)  | stale tail | how
    //    seed        | [4, 1, 8, 3]    |     —      | the last row, cloned
    //    after row 2 | [7, 6, 10]      | [3]        | 6+min(4,1), 5+min(1,8), 7+min(8,3)
    //    after row 1 | [9, 10]         | [10, 3]    | 3+min(7,6), 4+min(6,10)
    //    after row 0 | [11]            | [10,10,3]  | 2+min(9,10)
    //   -> dp[0] = 11.
    //   Writing dp[j] while reading dp[j] and dp[j+1] is safe because j moves UPWARD
    //   and both reads are of cells at index >= j that still hold the row below.
    //   The values past index i are left behind as stale garbage and simply never read
    //   again — the loop bound j <= i shrinks past them, which is why no clearing is
    //   needed. Space O(n) instead of O(n^2).
    //
    // =================================================================================
    static int optimal(int[][] t) {
        int n = t.length;
        int[] dp = t[n - 1].clone();
        for (int i = n - 2; i >= 0; i--)
            for (int j = 0; j <= i; j++) dp[j] = t[i][j] + Math.min(dp[j], dp[j + 1]);
        return dp[0];
    }

    public static void main(String[] args) {
        int[][] t = {{2}, {3, 4}, {6, 5, 7}, {4, 1, 8, 3}};
        System.out.println(recursion(t) + " " + memo(t) + " " + tabulation(t) + " " + optimal(t));   // 11 x4
    }
}
