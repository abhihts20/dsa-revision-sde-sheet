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
    //
    // * DRY RUN (s = "mbadm")
    //   dp[i][j] = the fewest insertions that make s[i..j] a palindrome. Matching ends
    //   cost nothing and the interval shrinks; otherwise one character must be inserted
    //   to mirror whichever end is dropped, costing 1 plus the better subproblem.
    //            m   b   a   d   m      (j ->)
    //      m  [  0,  1,  2,  3,  2 ]
    //      b  [  0,  0,  1,  2,  3 ]
    //      a  [  0,  0,  0,  1,  2 ]
    //      d  [  0,  0,  0,  0,  1 ]
    //      m  [  0,  0,  0,  0,  0 ]
    //   -> dp[0][4] = 2. Inserting 'a' and 'b' gives "mbadabm", which is a palindrome
    //   and still contains "mbadm" in order (positions 0, 1, 2, 3, 6). "mdabadm" is
    //   another 2-insertion answer; the table gives the count, not the placement.
    //   Read dp[1][3] = 2: "bad" needs both 'b' and 'a' mirrored.
    //   The diagonal stays 0 because a single character is already a palindrome, and
    //   the loop starts at i = n-2 since row n-1 is exactly that diagonal.
    //   Equivalently this is n minus the longest palindromic subsequence (5 - 3 = 2);
    //   solving it directly avoids the second pass.
    //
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
