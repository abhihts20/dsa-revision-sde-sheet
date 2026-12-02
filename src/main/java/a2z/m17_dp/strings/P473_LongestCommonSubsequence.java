package a2z.m17_dp.strings;

import java.util.Arrays;

/**
 * =====================================================================================
 * #473 Longest common subsequence
 * https://takeuforward.org/practice/dsa/longest-common-subsequence
 * =====================================================================================
 *
 * PROBLEM
 *     "abcde", "ace"  ->  3   ("ace")
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "The mother problem of DP on strings. f(i, j) = LCS of s1[0..i] and s2[0..j].
 *    s1[i] == s2[j] -> 1 + f(i-1, j-1)                 (match: both chars are used)
 *    else           -> max(f(i-1, j), f(i, j-1))       (drop one char from either)
 *  base: i < 0 or j < 0 -> 0.
 *  For tabulation, SHIFT indices by 1 so dp[0][*] = dp[*][0] = 0 (empty prefix).
 *  Recursion O(2^(n+m)) -> memo O(n*m) -> tabulation O(n*m) -> two rows O(m)."
 * Brute alternative: generate all 2^n subsequences of s1 and test each in s2.
 * Many later problems reduce to LCS (palindromic subsequence, min insertions, SCS, ...).
 * =====================================================================================
 */
public class P473_LongestCommonSubsequence {

    // =================================================================================
    // * APPROACH 1 — Recursion
    // =================================================================================
    static int recursion(String a, String b) {
        return rec(a.length() - 1, b.length() - 1, a, b);
    }

    private static int rec(int i, int j, String a, String b) {
        if (i < 0 || j < 0) return 0;
        if (a.charAt(i) == b.charAt(j)) return 1 + rec(i - 1, j - 1, a, b);
        return Math.max(rec(i - 1, j, a, b), rec(i, j - 1, a, b));
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation
    // =================================================================================
    static int memo(String a, String b) {
        int[][] dp = new int[a.length()][b.length()];
        for (int[] r : dp) Arrays.fill(r, -1);
        return memo(a.length() - 1, b.length() - 1, a, b, dp);
    }

    private static int memo(int i, int j, String a, String b, int[][] dp) {
        if (i < 0 || j < 0) return 0;
        if (dp[i][j] != -1) return dp[i][j];
        if (a.charAt(i) == b.charAt(j)) return dp[i][j] = 1 + memo(i - 1, j - 1, a, b, dp);
        return dp[i][j] = Math.max(memo(i - 1, j, a, b, dp), memo(i, j - 1, a, b, dp));
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation (1-indexed)
    // =================================================================================
    // * DRY RUN ("abcde" vs "ace"): last row of dp = [0,1,2,3] -> 3
    // =================================================================================
    static int tabulation(String a, String b) {
        int n = a.length(), m = b.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++)
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? 1 + dp[i - 1][j - 1] : Math.max(dp[i - 1][j], dp[i][j - 1]);
        return dp[n][m];
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: two rows
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Row i needs only row i-1. O(n*m) time, O(m) space."
    // =================================================================================
    static int optimal(String a, String b) {
        int m = b.length();
        int[] prev = new int[m + 1];
        for (int i = 1; i <= a.length(); i++) {
            int[] cur = new int[m + 1];
            for (int j = 1; j <= m; j++)
                cur[j] = a.charAt(i - 1) == b.charAt(j - 1) ? 1 + prev[j - 1] : Math.max(prev[j], cur[j - 1]);
            prev = cur;
        }
        return prev[m];
    }

    public static void main(String[] args) {
        System.out.println(recursion("abcde", "ace") + " " + memo("abcde", "ace") + " " + tabulation("abcde", "ace") + " " + optimal("abcde", "ace"));   // 3 x4
    }
}
