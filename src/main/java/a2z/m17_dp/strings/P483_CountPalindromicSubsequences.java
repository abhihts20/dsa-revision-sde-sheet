package a2z.m17_dp.strings;

/**
 * =====================================================================================
 * #483 Count Palindromic Subsequences
 * https://takeuforward.org/practice/dsa/count-palindromic-subsequences
 * =====================================================================================
 *
 * PROBLEM
 *   Total palindromic subsequences (by index choice; duplicates counted separately).
 *     "aab"  ->  4   ("a", "a", "b", "aa")
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Interval DP. cnt(i, j) = number of palindromic subsequences inside s[i..j].
 *  Inclusion-exclusion: cnt(i+1, j) + cnt(i, j-1) counts cnt(i+1, j-1) twice, so:
 *    s[i] != s[j]: cnt = cnt(i+1, j) + cnt(i, j-1) - cnt(i+1, j-1)
 *    s[i] == s[j]: the same, PLUS every inner palindrome wrapped by s[i]..s[j], PLUS
 *                  the pair 'ss' itself:
 *                  cnt = cnt(i+1, j) + cnt(i, j-1) + 1
 *  base: cnt(i, i) = 1 ; empty range = 0. O(n^2)."
 * BRUTE: all 2^n subsequences, checking each.
 * =====================================================================================
 */
public class P483_CountPalindromicSubsequences {

    static final long MOD = 1_000_000_007L;

    // =================================================================================
    // * APPROACH 1 — BRUTE
    //
    // * DRY RUN (s = "aab")
    //   Every non-empty subset of positions is generated as a bitmask, assembled into a
    //   string, and tested against its own reverse. With n = 3 there are 2^3 - 1 = 7
    //   masks:
    //    mask | positions | subsequence | palindrome ?
    //    001  | 0         |    "a"      | yes
    //    010  | 1         |    "a"      | yes
    //    011  | 0,1       |    "aa"     | yes
    //    100  | 2         |    "b"      | yes
    //    101  | 0,2       |    "ab"     | no
    //    110  | 1,2       |    "ab"     | no
    //    111  | 0,1,2     |    "aab"    | no
    //   -> 4: "a", "a", "aa", "b".
    //   Note the two single 'a's are counted SEPARATELY — they are distinct position
    //   sets even though the strings are identical. That is this problem's convention,
    //   and it is what makes the DP recurrence additive rather than needing
    //   de-duplication.
    //   ("abcb" gives 6: "a", "b", "c", "b", "bb", "bcb".)
    //   The mask loop is O(2^n * n) and dies past about n = 25; the interval DP does the
    //   same count in O(n^2).
    //
    // =================================================================================
    static long brute(String s) {
        int n = s.length();
        long count = 0;
        for (int mask = 1; mask < (1 << n); mask++) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) sb.append(s.charAt(i));
            if (sb.toString().contentEquals(new StringBuilder(sb).reverse())) count++;
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: interval DP with inclusion-exclusion
    // =================================================================================
    // * DRY RUN ("aab")
    //   singles: 1,1,1 ; (0,1) 'a'=='a' -> 1 + 1 + 1 = 3 ; (1,2) a!=b -> 1+1-0 = 2
    //   (0,2) a!=b -> cnt(1,2) + cnt(0,1) - cnt(1,1) = 2 + 3 - 1 = 4
    // * COMPLEXITY: Time O(n^2), Space O(n^2).
    // =================================================================================
    static long optimal(String s) {
        int n = s.length();
        long[][] dp = new long[n][n];
        for (int i = n - 1; i >= 0; i--) {
            dp[i][i] = 1;
            for (int j = i + 1; j < n; j++) {
                if (s.charAt(i) == s.charAt(j)) dp[i][j] = (dp[i + 1][j] + dp[i][j - 1] + 1) % MOD;
                else {
                    long inner = i + 1 <= j - 1 ? dp[i + 1][j - 1] : 0;
                    dp[i][j] = ((dp[i + 1][j] + dp[i][j - 1] - inner) % MOD + MOD) % MOD;
                }
            }
        }
        return dp[0][n - 1];
    }

    public static void main(String[] args) {
        System.out.println(brute("aab") + " " + optimal("aab"));     // 4 4
        System.out.println(brute("abcb") + " " + optimal("abcb"));   // 6 6
    }
}
