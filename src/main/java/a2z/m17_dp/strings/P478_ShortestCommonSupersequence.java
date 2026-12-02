package a2z.m17_dp.strings;

/**
 * =====================================================================================
 * #478 Shortest common supersequence
 * https://takeuforward.org/practice/dsa/shortest-common-supersequence
 * =====================================================================================
 *
 * PROBLEM
 *   Shortest string having both str1 and str2 as subsequences (any valid one).
 *     "abac", "cab"  ->  "cabac"   (length 5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "LENGTH = n + m - LCS (common characters are written once).
 *  CONSTRUCTION: build the LCS dp table, then walk back from (n, m):
 *    chars equal          -> emit once, move diagonally
 *    dp[i-1][j] > dp[i][j-1] -> emit a[i-1], move up (that char isn't part of the LCS path)
 *    else                 -> emit b[j-1], move left
 *  then emit the leftover prefix of whichever string remains, and reverse.
 *  O(n*m) time and space."
 * =====================================================================================
 */
public class P478_ShortestCommonSupersequence {

    // =================================================================================
    // * APPROACH 1 — Length only
    // =================================================================================
    static int length(String a, String b) {
        return a.length() + b.length() - P473_LongestCommonSubsequence.optimal(a, b);
    }

    // =================================================================================
    // * APPROACH 2 — Construct via the LCS table backtrack
    // =================================================================================
    // * DRY RUN ("abac", "cab"): LCS = "ab" (2) -> length 5 ; the backtrack emits the
    //   characters in reverse; reversed -> "cabac"
    // =================================================================================
    static String scs(String a, String b) {
        int n = a.length(), m = b.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++)
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? 1 + dp[i - 1][j - 1] : Math.max(dp[i - 1][j], dp[i][j - 1]);
        StringBuilder sb = new StringBuilder();
        int i = n, j = m;
        while (i > 0 && j > 0) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) { sb.append(a.charAt(i - 1)); i--; j--; }   // shared char once
            else if (dp[i - 1][j] > dp[i][j - 1]) { sb.append(a.charAt(i - 1)); i--; }
            else { sb.append(b.charAt(j - 1)); j--; }
        }
        while (i > 0) sb.append(a.charAt(--i));
        while (j > 0) sb.append(b.charAt(--j));
        return sb.reverse().toString();
    }

    public static void main(String[] args) {
        System.out.println(length("abac", "cab") + " " + scs("abac", "cab"));   // 5 cabac
    }
}
