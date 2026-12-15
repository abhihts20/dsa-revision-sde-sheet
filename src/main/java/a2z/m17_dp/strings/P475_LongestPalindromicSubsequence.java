package a2z.m17_dp.strings;

/**
 * =====================================================================================
 * #475 Longest palindromic subsequence
 * https://takeuforward.org/practice/dsa/longest-palindromic-subsequence
 * =====================================================================================
 *
 * PROBLEM
 *     "bbbab"  ->  4   ("bbbb")
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "A palindrome reads the same reversed, so the longest palindromic
 * subsequence of s = LCS(s, reverse(s)). O(n^2) time, O(n) space with the two-row LCS."
 * Alternative interval DP: f(i, j) = s[i]==s[j] ? 2 + f(i+1, j-1) : max(f(i+1, j), f(i, j-1)).
 * Brute: all 2^n subsequences, checking each is a palindrome.
 * =====================================================================================
 */
public class P475_LongestPalindromicSubsequence {

    // =================================================================================
    // * APPROACH 1 — Interval DP on (i, j)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[i][j] = LPS inside s[i..j]. Ends equal -> they wrap the inner answer (+2).
    // ?    Otherwise drop one end. Fill by increasing length. O(n^2)."
    //
    // * DRY RUN (s = "bbbab")
    //   dp[i][j] is the longest palindromic subsequence inside s[i..j]. Matching ends
    //   contribute 2 and the interval shrinks from both sides; otherwise one end is
    //   dropped. i descends so that dp[i+1][*] is already filled when row i is built.
    //   Only the upper triangle is used (i <= j); the lower half stays 0.
    //            b   b   b   a   b      (j ->)
    //      b  [  1,  2,  3,  3,  4 ]
    //      b  [  0,  1,  2,  2,  3 ]
    //      b  [  0,  0,  1,  1,  3 ]
    //      a  [  0,  0,  0,  1,  1 ]
    //      b  [  0,  0,  0,  0,  1 ]
    //   -> dp[0][n-1] = dp[0][4] = 4, the subsequence "bbbb".
    //   Read dp[2][4] = 3: inside "bab", s[2] == s[4] == 'b', so 2 + dp[3][3] = 2 + 1.
    //   The dp[i][i] = 1 seed is every single character being a palindrome of length 1.
    //   A subtlety in the match branch: when j == i+1 it reads dp[i+1][i], which is
    //   below the diagonal and therefore 0 — exactly right, since two equal adjacent
    //   characters form a palindrome of length 2 with nothing between them.
    //
    // =================================================================================
    static int interval(String s) {
        int n = s.length();
        int[][] dp = new int[n][n];
        for (int i = n - 1; i >= 0; i--) {
            dp[i][i] = 1;
            for (int j = i + 1; j < n; j++)
                dp[i][j] = s.charAt(i) == s.charAt(j) ? 2 + dp[i + 1][j - 1] : Math.max(dp[i + 1][j], dp[i][j - 1]);
        }
        return dp[0][n - 1];
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: LCS(s, reverse(s)) with two rows
    // =================================================================================
    // * DRY RUN: LCS("bbbab", "babbb") = "bbbb" -> 4
    // =================================================================================
    static int optimal(String s) {
        String r = new StringBuilder(s).reverse().toString();
        int n = s.length();
        int[] prev = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            int[] cur = new int[n + 1];
            for (int j = 1; j <= n; j++)
                cur[j] = s.charAt(i - 1) == r.charAt(j - 1) ? 1 + prev[j - 1] : Math.max(prev[j], cur[j - 1]);
            prev = cur;
        }
        return prev[n];
    }

    public static void main(String[] args) {
        System.out.println(interval("bbbab") + " " + optimal("bbbab"));   // 4 4
    }
}
