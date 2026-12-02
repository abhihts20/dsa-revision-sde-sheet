package a2z.m17_dp.strings;

import java.util.Arrays;

/**
 * =====================================================================================
 * #480 Edit distance
 * https://takeuforward.org/practice/dsa/edit-distance
 * =====================================================================================
 *
 * PROBLEM
 *   Minimum inserts/deletes/replaces to turn start into target.
 *     "horse" -> "ros"  ->  3   (horse -> rorse -> rose -> ros)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "f(i, j) = min ops to convert a[0..i] into b[0..j].
 *    a[i] == b[j] -> f(i-1, j-1)                              (free)
 *    else 1 + min( f(i, j-1)   insert b[j] after a[i]
 *                , f(i-1, j)   delete a[i]
 *                , f(i-1, j-1) replace a[i] with b[j] )
 *  base: i < 0 -> j+1 inserts ; j < 0 -> i+1 deletes.
 *  memo O(n*m) -> tabulation (1-indexed: dp[i][0] = i, dp[0][j] = j) -> two rows O(m)."
 * =====================================================================================
 */
public class P480_EditDistance {

    // =================================================================================
    // * APPROACH 1 — Memoisation
    // =================================================================================
    static int memo(String a, String b) {
        int[][] dp = new int[a.length()][b.length()];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(a.length() - 1, b.length() - 1, a, b, dp);
    }

    private static int f(int i, int j, String a, String b, int[][] dp) {
        if (i < 0) return j + 1;                     // insert remaining of b
        if (j < 0) return i + 1;                     // delete remaining of a
        if (dp[i][j] != -1) return dp[i][j];
        if (a.charAt(i) == b.charAt(j)) return dp[i][j] = f(i - 1, j - 1, a, b, dp);
        int ins = f(i, j - 1, a, b, dp), del = f(i - 1, j, a, b, dp), rep = f(i - 1, j - 1, a, b, dp);
        return dp[i][j] = 1 + Math.min(ins, Math.min(del, rep));
    }

    // =================================================================================
    // * APPROACH 2 — Tabulation
    // =================================================================================
    static int tabulation(String a, String b) {
        int n = a.length(), m = b.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) dp[i][0] = i;
        for (int j = 0; j <= m; j++) dp[0][j] = j;
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++)
                dp[i][j] = a.charAt(i - 1) == b.charAt(j - 1) ? dp[i - 1][j - 1]
                        : 1 + Math.min(dp[i][j - 1], Math.min(dp[i - 1][j], dp[i - 1][j - 1]));
        return dp[n][m];
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: two rows
    // =================================================================================
    static int optimal(String a, String b) {
        int m = b.length();
        int[] prev = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            int[] cur = new int[m + 1];
            cur[0] = i;
            for (int j = 1; j <= m; j++)
                cur[j] = a.charAt(i - 1) == b.charAt(j - 1) ? prev[j - 1] : 1 + Math.min(cur[j - 1], Math.min(prev[j], prev[j - 1]));
            prev = cur;
        }
        return prev[m];
    }

    public static void main(String[] args) {
        System.out.println(memo("horse", "ros") + " " + tabulation("horse", "ros") + " " + optimal("horse", "ros"));   // 3 3 3
    }
}
