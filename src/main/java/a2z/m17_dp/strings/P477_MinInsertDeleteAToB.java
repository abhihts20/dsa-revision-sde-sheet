package a2z.m17_dp.strings;

/**
 * =====================================================================================
 * #477 Minimum insertions or deletions to convert string A to B
 * https://takeuforward.org/practice/dsa/minimum-insertions-or-deletions-to-convert-string-a-to-b
 * =====================================================================================
 *
 * PROBLEM
 *     "heap" -> "pea"  ->  3   (delete h, p ; insert p)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Keep the LCS of A and B fixed. Delete everything else from A
 * (n - lcs), then insert the missing characters of B (m - lcs).
 * Answer = n + m - 2 * LCS."
 * Direct DP alternative: f(i, j) = match ? f(i-1, j-1) : 1 + min(f(i-1, j) [delete],
 * f(i, j-1) [insert]), which is edit distance without replacement.
 * =====================================================================================
 */
public class P477_MinInsertDeleteAToB {

    // =================================================================================
    // * APPROACH 1 — Direct DP (edit distance without replace)
    //
    // * DRY RUN (a = "heap", b = "pea")
    //   Only two operations are allowed — insert and delete, no replace — so a mismatch
    //   costs 1 plus the better of dropping a's character or inserting b's. The cell
    //   has two neighbours to consider rather than edit distance's three.
    //           ""   p   e   a
    //      ""  [ 0,  1,  2,  3]
    //      h   [ 1,  2,  3,  4]
    //      e   [ 2,  3,  2,  3]
    //      a   [ 3,  4,  3,  2]
    //      p   [ 4,  3,  4,  3]
    //   -> dp[n][m] = dp[4][3] = 3.
    //   Three operations: delete 'h', delete 'p' from the end, insert 'p' at the front —
    //   "heap" -> "eap" -> "ea" -> "pea".
    //   The base rows are the all-delete and all-insert costs: dp[i][0] = i and
    //   dp[0][j] = j.
    //   Equivalently the answer is n + m - 2 * LCS(a, b) = 4 + 3 - 2*2 = 3, since every
    //   character outside the common subsequence must be deleted from a or inserted
    //   into b. The direct table is the same computation without the second pass.
    //
    // =================================================================================
    static int direct(String a, String b) {
        int n = a.length(), m = b.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) dp[i][0] = i;   // delete all
        for (int j = 0; j <= m; j++) dp[0][j] = j;   // insert all
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++)
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1] : 1 + Math.min(dp[i - 1][j], dp[i][j - 1]);
        return dp[n][m];
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: n + m - 2*LCS
    // =================================================================================
    // * DRY RUN: LCS("heap","pea") = "ea" = 2 -> 4 + 3 - 4 = 3
    // =================================================================================
    static int optimal(String a, String b) {
        return a.length() + b.length() - 2 * P473_LongestCommonSubsequence.optimal(a, b);
    }

    public static void main(String[] args) {
        System.out.println(direct("heap", "pea") + " " + optimal("heap", "pea"));   // 3 3
    }
}
