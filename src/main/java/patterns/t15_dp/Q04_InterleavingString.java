package patterns.t15_dp;

/**
 * =====================================================================================
 * Q04 Interleaving String                   PATTERN: two-sequence DP (prefix states)
 * (LeetCode 97)
 * =====================================================================================
 *
 * PROBLEM
 *   Is s3 formed by interleaving s1 and s2 (keeping each one's internal order)?
 *     s1 "aabcc", s2 "dbbca", s3 "aadbbcbcac" -> true
 *     s1 "aabcc", s2 "dbbca", s3 "aadbbbaccc" -> false
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Two strings consumed left to right means the state (i, j) = the prefixes used. Then the
 * position in s3 is fixed at i + j, so there's no third dimension.
 *   f(i, j) = (s1[i-1] == s3[i+j-1] && f(i-1, j)) || (s2[j-1] == s3[i+j-1] && f(i, j-1))
 * A greedy "take from whichever matches" FAILS when both match (that's why we need DP).
 *
 * | Approach                     | Time       | Space  |
 * |------------------------------|------------|--------|
 * | Recursion                    | O(2^(n+m)) | O(n+m) |
 * | Memo on (i, j)               | O(n*m)     | O(n*m) |
 * | Tabulation, one row          | O(n*m)     | O(m)   |
 * =====================================================================================
 */
public class Q04_InterleavingString {

    // * APPROACH 1 — recursion
    static boolean recursion(String a, String b, String c) {
        if (a.length() + b.length() != c.length()) return false;
        return rec(a, b, c, 0, 0);
    }

    private static boolean rec(String a, String b, String c, int i, int j) {
        if (i == a.length() && j == b.length()) return true;
        int k = i + j;
        return (i < a.length() && a.charAt(i) == c.charAt(k) && rec(a, b, c, i + 1, j))
                || (j < b.length() && b.charAt(j) == c.charAt(k) && rec(a, b, c, i, j + 1));
    }

    // * APPROACH 2 — memoisation
    static boolean memo(String a, String b, String c) {
        if (a.length() + b.length() != c.length()) return false;
        return memo(a, b, c, 0, 0, new Boolean[a.length() + 1][b.length() + 1]);
    }

    private static boolean memo(String a, String b, String c, int i, int j, Boolean[][] dp) {
        if (i == a.length() && j == b.length()) return true;
        if (dp[i][j] != null) return dp[i][j];
        int k = i + j;
        boolean r = (i < a.length() && a.charAt(i) == c.charAt(k) && memo(a, b, c, i + 1, j, dp))
                || (j < b.length() && b.charAt(j) == c.charAt(k) && memo(a, b, c, i, j + 1, dp));
        return dp[i][j] = r;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: 1D tabulation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[j] = can s1[0..i) and s2[0..j) form s3[0..i+j). Row i depends on row i-1 at the
    // ?    same j (take from s1) and the current row at j-1 (take from s2), so one array
    // ?    updated left to right works. Check the lengths first. O(n*m) time, O(m) space."
    // * COMPLEXITY: Time O(n*m), Space O(m).
    // =================================================================================
    static boolean optimal(String a, String b, String c) {
        int n = a.length(), m = b.length();
        if (n + m != c.length()) return false;
        boolean[] dp = new boolean[m + 1];
        for (int i = 0; i <= n; i++)
            for (int j = 0; j <= m; j++) {
                if (i == 0 && j == 0) dp[j] = true;
                else {
                    boolean fromA = i > 0 && dp[j] && a.charAt(i - 1) == c.charAt(i + j - 1);       // dp[j] still holds row i-1
                    boolean fromB = j > 0 && dp[j - 1] && b.charAt(j - 1) == c.charAt(i + j - 1);   // dp[j-1] is already row i
                    dp[j] = fromA || fromB;
                }
            }
        return dp[m];
    }

    public static void main(String[] args) {
        String a = "aabcc", b = "dbbca";
        for (String c : new String[]{"aadbbcbcac", "aadbbbaccc"})
            System.out.print(recursion(a, b, c) + "/" + memo(a, b, c) + "/" + optimal(a, b, c) + " ");   // true false
        System.out.println();
    }
}
