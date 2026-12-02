package a2z.m17_dp.strings;

/**
 * =====================================================================================
 * #476 Minimum insertions to make string palindrome
 * https://takeuforward.org/practice/dsa/minimum-insertions-to-make-string-palindrome
 * =====================================================================================
 *
 * PROBLEM
 *     "mbadm"  ->  2   ("mbdadbm")
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Keep the longest palindromic subsequence untouched. Every other character
 * needs a mirror partner inserted. So the answer = n - LPS(s) = n - LCS(s, rev(s))."
 * Also: minimum DELETIONS to make it a palindrome is the same number.
 * Alternative: interval DP f(i, j) = s[i]==s[j] ? f(i+1, j-1) : 1 + min(f(i+1, j), f(i, j-1)).
 * =====================================================================================
 */
public class P476_MinInsertionsPalindrome {

    // =================================================================================
    // * APPROACH 1 — Interval DP directly on insertions
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "If the ends match, no cost for them; else insert a copy of
    // ?   one end on the other side (+1) and solve the rest. O(n^2)."
    // =================================================================================
    static int interval(String s) {
        int n = s.length();
        int[][] dp = new int[n][n];
        for (int i = n - 2; i >= 0; i--)
            for (int j = i + 1; j < n; j++)
                dp[i][j] = s.charAt(i) == s.charAt(j) ? dp[i + 1][j - 1] : 1 + Math.min(dp[i + 1][j], dp[i][j - 1]);
        return n == 0 ? 0 : dp[0][n - 1];
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: n - LPS
    // =================================================================================
    // * DRY RUN: LPS("mbadm") = "mam"/"mbm"/"mdm" = 3 -> 5 - 3 = 2
    // =================================================================================
    static int optimal(String s) {
        return s.length() - P475_LongestPalindromicSubsequence.optimal(s);
    }

    public static void main(String[] args) {
        System.out.println(interval("mbadm") + " " + optimal("mbadm"));   // 2 2
    }
}
