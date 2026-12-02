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
