package a2z.m17_dp.mcm;

import java.util.Arrays;

/**
 * =====================================================================================
 * #486 Palindrome partitioning II
 * https://takeuforward.org/practice/dsa/palindrome-partitioning-ii-
 * =====================================================================================
 *
 * PROBLEM
 *   Minimum cuts so that every piece is a palindrome.
 *     "ababbbabbababa"  ->  3   (a | babbbab | b | ababa)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Front partition DP (a 1D variant of partition DP): f(i) = min PIECES for s[i..].
 *  Try every first piece s[i..j] that is a palindrome: f(i) = 1 + min f(j+1); f(n) = 0.
 *  Cuts = pieces - 1.
 *  Naive palindrome check inside makes it O(n^3). Precomputing isPal[i][j] (interval DP:
 *  isPal[i][j] = s[i]==s[j] && isPal[i+1][j-1]) makes it O(n^2) overall."
 * BRUTE: all 2^(n-1) cut sets.
 * =====================================================================================
 */
public class P486_PalindromePartitioningII {

    // =================================================================================
    // * APPROACH 1 — Memoised front partition with an on-the-fly palindrome check
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "n states x n choices x O(n) check = O(n^3)."
    //
    // * DRY RUN (s = "aab")
    //   f(i) = the fewest PIECES the suffix s[i..] splits into, each a palindrome. The
    //   caller subtracts 1 to turn pieces into cuts.
    //    i | palindromic prefixes of s[i..] | 1 + f(j+1) for each | dp[i]
    //    2 | "b"                            | 1 + f(3) = 1        |  1
    //    1 | "a"                            | 1 + f(2) = 2        |  2
    //      | "ab" is not a palindrome        | —                   |
    //    0 | "a"                            | 1 + f(1) = 3        |
    //      | "aa"                           | 1 + f(2) = 2        |  2
    //      | "aab" is not a palindrome       | —                   |
    //   -> dp[0] = 2 pieces ("aa" and "b"), so the answer is 2 - 1 = 1 cut.
    //   isPal is called afresh for every (i, j) pair as the loop runs, so the cost is
    //   O(n^3) overall: O(n^2) pairs times O(n) to check each. That is what the
    //   precomputed palindrome table removes.
    //   ("ababbbabbababa" gives 3.)
    //
    // =================================================================================
    static int memo(String s) {
        int[] dp = new int[s.length()];
        Arrays.fill(dp, -1);
        return f(0, s, dp) - 1;                      // pieces - 1 = cuts
    }

    private static int f(int i, String s, int[] dp) {
        if (i == s.length()) return 0;
        if (dp[i] != -1) return dp[i];
        int best = Integer.MAX_VALUE;
        for (int j = i; j < s.length(); j++)
            if (isPal(s, i, j)) best = Math.min(best, 1 + f(j + 1, s, dp));
        return dp[i] = best;
    }

    private static boolean isPal(String s, int i, int j) {
        while (i < j) if (s.charAt(i++) != s.charAt(j--)) return false;
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: precomputed palindrome table + 1D dp
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First isPal[i][j] for all ranges in O(n^2). Then cuts[j] = min cuts for s[0..j]:
    // ?    if s[0..j] is a palindrome, 0; else min over i of cuts[i-1] + 1 where s[i..j] is a
    // ?    palindrome. O(n^2) time and space."
    //
    // * DRY RUN (s = "aab")
    //   Two changes from the memoised version: the palindrome checks are precomputed
    //   into a table, and the DP runs bottom-up over one array.
    //   The palindrome table pal[i][j] (T where s[i..j] reads the same both ways):
    //            a   a   b
    //      a  [  T,  T,  . ]
    //      a  [  .,  T,  . ]
    //      b  [  .,  .,  T ]
    //   Then dp[i] = min over j of 1 + dp[j+1] where pal[i][j], filled from the back
    //   with dp[n] = 0:
    //    i | candidates                     | dp[i]
    //    3 | (base)                         |  0
    //    2 | "b"  -> 1 + dp[3] = 1          |  1
    //    1 | "a"  -> 1 + dp[2] = 2          |  2
    //    0 | "a"  -> 1 + dp[1] = 3          |
    //      | "aa" -> 1 + dp[2] = 2          |  2
    //   -> dp[0] - 1 = 1 cut.
    //   Building pal is itself O(n^2) by expanding ranges, and each DP cell is then O(1)
    //   per split — so the whole thing is O(n^2) rather than O(n^3). The table is worth
    //   it only because the same (i, j) pair is tested from many different i loops.
    //
    // =================================================================================
    static int optimal(String s) {
        int n = s.length();
        boolean[][] pal = new boolean[n][n];
        for (int i = n - 1; i >= 0; i--)
            for (int j = i; j < n; j++)
                pal[i][j] = s.charAt(i) == s.charAt(j) && (j - i < 2 || pal[i + 1][j - 1]);
        int[] cuts = new int[n];
        for (int j = 0; j < n; j++) {
            if (pal[0][j]) { cuts[j] = 0; continue; }
            cuts[j] = Integer.MAX_VALUE;
            for (int i = 1; i <= j; i++) if (pal[i][j]) cuts[j] = Math.min(cuts[j], cuts[i - 1] + 1);
        }
        return cuts[n - 1];
    }

    public static void main(String[] args) {
        System.out.println(memo("ababbbabbababa") + " " + optimal("ababbbabbababa"));   // 3 3
        System.out.println(memo("aab") + " " + optimal("aab"));                         // 1 1
    }
}
