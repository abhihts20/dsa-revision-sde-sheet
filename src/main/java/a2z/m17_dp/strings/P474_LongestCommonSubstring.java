package a2z.m17_dp.strings;

/**
 * =====================================================================================
 * #474 Longest common substring
 * https://takeuforward.org/practice/dsa/longest-common-substring
 * =====================================================================================
 *
 * PROBLEM
 *   Longest common CONTIGUOUS substring.
 *     "zxabcdezy", "yzabcdezx"  ->  6   ("abcdez")
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Difference from LCS: contiguity. dp[i][j] = length of the common substring ENDING
 *  exactly at a[i-1] and b[j-1]:
 *    match    -> dp[i-1][j-1] + 1
 *    mismatch -> 0   (the run breaks; no max over neighbours)
 *  The answer is the max over all cells, not dp[n][m]."
 * BRUTE: every pair of start positions, extend while equal: O(n*m*min).
 * DP: O(n*m) time, O(m) space with two rows.
 * =====================================================================================
 */
public class P474_LongestCommonSubstring {

    // =================================================================================
    // * APPROACH 1 — BRUTE: all start pairs
    //
    // * DRY RUN (a = "zxabcdezy", b = "yzabcdezx")
    //   Every pair of start positions is tried, and from each the two strings are
    //   walked forward together for as long as they agree.
    //    start (i, j) | walk                         | run length
    //    (0, 1)       | 'z'=='z', then 'x' vs 'a'    |  1
    //    (1, 8)       | 'x'=='x', then b runs out     |  1
    //    (2, 2)       | 'a','b','c','d','e','z' all  |
    //                 | agree, then 'y' vs 'x'       |  6   <- best
    //    (3, 3)       | 'b','c','d','e','z' agree    |  5
    //    (4, 4)       | 'c','d','e','z'              |  4
    //    (7, 1)       | 'z'=='z', then 'y' vs 'a'    |  1
    //    ... 81 start pairs in all
    //   -> 6, the substring "abcdez".
    //   Note (3,3) re-walks five characters that (2,2) had already matched, and (4,4)
    //   re-walks four of those — that nesting is the O(n*m*min(n,m)) cost. The DP
    //   observes instead that a run ending at (i, j) is one longer than the run ending
    //   at (i-1, j-1), so each cell is O(1).
    //
    // =================================================================================
    static int brute(String a, String b) {
        int best = 0;
        for (int i = 0; i < a.length(); i++)
            for (int j = 0; j < b.length(); j++) {
                int k = 0;
                while (i + k < a.length() && j + k < b.length() && a.charAt(i + k) == b.charAt(j + k)) k++;
                best = Math.max(best, k);
            }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — DP table
    //
    // * DRY RUN (a = "zxabcdezy", b = "yzabcdezx")
    //   dp[i][j] is the length of the common run ENDING exactly at a[i-1] and b[j-1] —
    //   not the best run in the prefixes, which is why a running `best` is needed
    //   alongside the table.
    //   The diagonal that produces the answer:
    //    (i, j) | a[i-1], b[j-1] | dp[i-1][j-1] | dp[i][j]
    //    (3, 3) |   'a', 'a'     |      0       |    1
    //    (4, 4) |   'b', 'b'     |      1       |    2
    //    (5, 5) |   'c', 'c'     |      2       |    3
    //    (6, 6) |   'd', 'd'     |      3       |    4
    //    (7, 7) |   'e', 'e'     |      4       |    5
    //    (8, 8) |   'z', 'z'     |      5       |    6   <- best
    //   -> 6, ending at a[7] and b[7], so the substring is a[2..7] = "abcdez".
    //   On a mismatch the cell is left at 0 rather than inheriting a neighbour: the run
    //   is broken, and any longer run must start afresh. That single difference from
    //   LCS — no max() of the neighbours — is what turns "subsequence" into
    //   "substring", and it is the thing to say out loud.
    //
    // =================================================================================
    static int tabulation(String a, String b) {
        int n = a.length(), m = b.length(), best = 0;
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                    best = Math.max(best, dp[i][j]);
                }                                    // else stays 0: run broken
            }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: two rows
    //
    // * DRY RUN (a = "zxabcdezy", b = "yzabcdezx")
    //   A run ending at (i, j) only ever reads the cell diagonally above-left, so one
    //   previous row is enough. cur[j] = prev[j-1] + 1 on a match, and cur stays 0
    //   everywhere else — a fresh array per row gives that zeroing for free.
    //    row i | char of a | cur, at the column that matters | best so far
    //      3   |   'a'     | cur[3] = prev[2] + 1 = 1        |  1
    //      4   |   'b'     | cur[4] = prev[3] + 1 = 2        |  2
    //      5   |   'c'     | cur[5] = prev[4] + 1 = 3        |  3
    //      6   |   'd'     | cur[6] = prev[5] + 1 = 4        |  4
    //      7   |   'e'     | cur[7] = prev[6] + 1 = 5        |  5
    //      8   |   'z'     | cur[8] = prev[7] + 1 = 6        |  6
    //   -> 6.
    //   `best` must be tracked as the rows go by: once prev is replaced, the length is
    //   gone, and the final row holds only the runs ending in a's last character
    //   (here 'y', which matches nothing). Space falls from O(n*m) to O(m).
    //
    // =================================================================================
    static int optimal(String a, String b) {
        int m = b.length(), best = 0;
        int[] prev = new int[m + 1];
        for (int i = 1; i <= a.length(); i++) {
            int[] cur = new int[m + 1];
            for (int j = 1; j <= m; j++)
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    cur[j] = prev[j - 1] + 1;
                    best = Math.max(best, cur[j]);
                }
            prev = cur;
        }
        return best;
    }

    public static void main(String[] args) {
        String a = "zxabcdezy", b = "yzabcdezx";
        System.out.println(brute(a, b) + " " + tabulation(a, b) + " " + optimal(a, b));   // 6 6 6
    }
}
