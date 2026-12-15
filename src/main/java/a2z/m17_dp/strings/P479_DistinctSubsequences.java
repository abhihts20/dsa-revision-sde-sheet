package a2z.m17_dp.strings;

import java.util.Arrays;

/**
 * =====================================================================================
 * #479 Distinct subsequences
 * https://takeuforward.org/practice/dsa/distinct-subsequences
 * =====================================================================================
 *
 * PROBLEM
 *   Number of subsequences of s equal to t (mod 1e9+7).
 *     s = "rabbbit", t = "rabbit"  ->  3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "f(i, j) = number of ways to form t[0..j] from s[0..i].
 *    s[i] == t[j] -> f(i-1, j-1) [use s[i] for t[j]] + f(i-1, j) [don't use it]
 *    else         -> f(i-1, j)
 *  base: j < 0 -> 1 (t fully matched) ; i < 0 -> 0.
 *  memo O(n*m) -> tabulation -> 1D, iterating j DOWNWARD so dp[j-1] is still the previous
 *  row. O(m) space."
 * =====================================================================================
 */
public class P479_DistinctSubsequences {

    static final int MOD = 1_000_000_007;

    // =================================================================================
    // * APPROACH 1 — Memoisation
    //
    // * DRY RUN (s = "rabbbit", t = "rabbit")
    //   Counting how many distinct subsequences of s equal t. Skipping s[i] is always
    //   an option; when the characters agree, USING s[i] is a second, separate way, and
    //   the two counts are ADDED rather than maxed — this counts, it does not optimise.
    //   The interesting states, once the recursion reaches the three b's:
    //    (i, j) | s[i], t[j] | skip | use           | dp
    //    (2, 2) |  'b', 'b'  |  0   | 1             |  1
    //    (3, 2) |  'b', 'b'  |  1   | 1             |  2
    //    (3, 3) |  'b', 'b'  |  0   | 1             |  1
    //    (4, 3) |  'b', 'b'  |  1   | 2             |  3
    //    (5, 4) |  'i', 'i'  |  0   | 3             |  3
    //    (6, 5) |  't', 't'  |  0   | 3             |  3
    //   -> 3: the three ways to pick two of the three b's in "rabbbit".
    //   26 of the 42 slots were filled. The base cases are asymmetric and that is the
    //   whole correctness argument: j < 0 returns 1 because t is fully matched (one
    //   complete way), while i < 0 returns 0 because s ran out with t unfinished (no
    //   way at all). Swapping them silently inverts the answer.
    //   ("babgbag" against "bag" gives 5.)
    //
    // =================================================================================
    static int memo(String s, String t) {
        int[][] dp = new int[s.length()][t.length()];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(s.length() - 1, t.length() - 1, s, t, dp);
    }

    private static int f(int i, int j, String s, String t, int[][] dp) {
        if (j < 0) return 1;                         // all of t matched
        if (i < 0) return 0;
        if (dp[i][j] != -1) return dp[i][j];
        int res = f(i - 1, j, s, t, dp);             // skip s[i]
        if (s.charAt(i) == t.charAt(j)) res = (res + f(i - 1, j - 1, s, t, dp)) % MOD;   // use s[i]
        return dp[i][j] = res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: 1D, j descending
    // =================================================================================
    // * DRY RUN: the three b's in s pick any 2 of 3 for "bb" -> C(3,2) = 3
    // * COMPLEXITY: Time O(n*m), Space O(m).
    // =================================================================================
    static int optimal(String s, String t) {
        int m = t.length();
        int[] dp = new int[m + 1];
        dp[0] = 1;                                   // empty t: one way
        for (int i = 1; i <= s.length(); i++)
            for (int j = m; j >= 1; j--)
                if (s.charAt(i - 1) == t.charAt(j - 1)) dp[j] = (dp[j] + dp[j - 1]) % MOD;
        return dp[m];
    }

    public static void main(String[] args) {
        System.out.println(memo("rabbbit", "rabbit") + " " + optimal("rabbbit", "rabbit"));   // 3 3
        System.out.println(memo("babgbag", "bag") + " " + optimal("babgbag", "bag"));         // 5 5
    }
}
