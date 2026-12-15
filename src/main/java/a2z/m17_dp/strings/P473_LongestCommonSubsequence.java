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
    //
    // * DRY RUN (a = "abcde", b = "ace", entered as rec(4, 2))
    //   Matching characters are consumed from BOTH strings at once; a mismatch tries
    //   dropping the last character of each string in turn and keeps the better.
    //     rec(4,2): 'e' == 'e' -> 1 + rec(3,1)
    //      |- rec(3,1): 'd' != 'c' -> max(rec(2,1), rec(3,0))
    //      |   |- rec(2,1): 'c' == 'c' -> 1 + rec(1,0)
    //      |   |   |- rec(1,0): 'b' != 'a' -> max(rec(0,0), rec(1,-1))
    //      |   |       |- rec(0,0): 'a' == 'a' -> 1 + rec(-1,-1) = 1
    //      |   |       +- rec(1,-1) = 0 (off the string)
    //      |   |       -> 1
    //      |   |   -> 2
    //      |   +- rec(3,0): 'd' != 'a' -> max(rec(2,0), rec(3,-1)) -> 1
    //      |   -> max(2, 1) = 2
    //      -> 1 + 2 = 3
    //   -> 3, the subsequence "ace".
    //   A negative index returns 0: one string is exhausted, so no further characters
    //   can be matched. Mismatches branch two ways, so the tree is O(2^(n+m)) while the
    //   distinct states number only n*m.
    //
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
    //
    // * DRY RUN (a = "abcde", b = "ace", dp is 5 x 3 filled with -1)
    //   States completed, in order:
    //    order | (i, j) | a[i], b[j] | value | how
    //      1   | (0, 0) |  'a', 'a'  |   1   | match: 1 + 0
    //      2   | (1, 0) |  'b', 'a'  |   1   | mismatch: max(1, 0)
    //      3   | (2, 1) |  'c', 'c'  |   2   | match: 1 + dp(1,0)
    //      4   | (2, 0) |  'c', 'a'  |   1   | mismatch: max(1, 0)
    //      5   | (3, 0) |  'd', 'a'  |   1   | mismatch: max(1, 0)
    //      6   | (3, 1) |  'd', 'c'  |   2   | mismatch: max(dp(2,1), dp(3,0))
    //      7   | (4, 2) |  'e', 'e'  |   3   | match: 1 + dp(3,1)
    //   One cache hit: (1, 0), wanted again while resolving (2, 0)'s subtree.
    //   -> 3, from dp[4][2].
    //   Only 7 of the 15 slots were filled — top-down follows the matches and never
    //   asks about the rest of the grid. Bottom-up fills all 15 regardless, which is
    //   the trade: fewer states visited here, but a recursion stack to pay for.
    //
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
    //
    // * DRY RUN (a = "abcde", b = "ace")
    //   The table reads only dp[i-1][*] and dp[i][j-1], so two rows of width m+1
    //   suffice. Row 0 is all zeros (an empty prefix of a matches nothing).
    //    row (char of a) | cur over j = 0..3, i.e. "", a, c, e
    //    0  (empty)      | [0, 0, 0, 0]
    //    1  ('a')        | [0, 1, 1, 1]   'a'=='a' -> 1 + prev[0]; then carried right
    //    2  ('b')        | [0, 1, 1, 1]   no match anywhere; takes max(prev[j], cur[j-1])
    //    3  ('c')        | [0, 1, 2, 2]   'c'=='c' at j=2 -> 1 + prev[1] = 2
    //    4  ('d')        | [0, 1, 2, 2]   no match
    //    5  ('e')        | [0, 1, 2, 3]   'e'=='e' at j=3 -> 1 + prev[2] = 3
    //   -> prev[m] = 3.
    //   The mismatch case needs BOTH generations at once: prev[j] is the row above
    //   (drop a's character) while cur[j-1] is the current row (drop b's). That is why
    //   cur is a separate array — writing into prev would destroy the value the next
    //   column still needs. The 1-indexing keeps row and column 0 as the empty-prefix
    //   base, so no bounds check is needed inside the loop.
    //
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
