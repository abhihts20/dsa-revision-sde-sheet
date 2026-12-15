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
    //
    // * DRY RUN (a = "horse", b = "ros", entered as f(4, 2))
    //   On a match, both indices step back and nothing is charged. On a mismatch all
    //   three edits are tried and the cheapest is charged 1:
    //     insert  -> f(i, j-1)      (add b's character to a)
    //     delete  -> f(i-1, j)      (drop a's character)
    //     replace -> f(i-1, j-1)    (swap a's character for b's)
    //   States completed, in order (11 of the 15):
    //    (i, j) | a[i], b[j] | ins, del, rep | dp
    //    (2, 0) |  'r', 'r'  | match         |  2
    //    (3, 0) |  's', 'r'  | 4, 2, 3       |  3
    //    (4, 0) |  'e', 'r'  | 5, 3, 4       |  4
    //    (0, 0) |  'h', 'r'  | 1, 1, 0       |  1   (replace 'h' with 'r')
    //    (1, 1) |  'o', 'o'  | match         |  1
    //    (1, 0) |  'o', 'r'  | 2, 1, 1       |  2
    //    (2, 1) |  'r', 'o'  | 2, 1, 2       |  2
    //    (3, 1) |  's', 'o'  | 3, 2, 2       |  3
    //    (4, 1) |  'e', 'o'  | 4, 3, 3       |  4
    //    (3, 2) |  's', 's'  | match         |  2
    //    (4, 2) |  'e', 's'  | 4, 2, 3       |  3
    //   -> 3, by one replace and two deletes:
    //     "horse" -> "rorse"  (replace 'h' with 'r')
    //     "rorse" -> "rose"   (delete the second 'r')
    //     "rose"  -> "ros"    (delete 'e')
    //   The two base cases are the remaining-length shortcuts: i < 0 means a is spent,
    //   so the j+1 leftover characters of b must all be inserted; j < 0 means b is
    //   spent, so the i+1 leftover characters of a must all be deleted.
    //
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
    //
    // * DRY RUN (a = "horse", b = "ros")
    //   1-indexed, so row 0 and column 0 stand for the empty prefixes and seed the
    //   base cases directly: dp[i][0] = i (delete i characters), dp[0][j] = j (insert
    //   j characters).
    //           ""   r   o   s
    //      ""  [ 0,  1,  2,  3]
    //      h   [ 1,  1,  2,  3]
    //      o   [ 2,  2,  1,  2]
    //      r   [ 3,  2,  2,  2]
    //      s   [ 4,  3,  3,  2]
    //      e   [ 5,  4,  4,  3]
    //   -> dp[n][m] = dp[5][3] = 3.
    //   Read dp[2][2] = 1: turning "ho" into "ro" costs one replace. Read
    //   dp[4][3] = 2: "hors" -> "rors" (replace 'h') -> "ros" (delete the second
    //   'r'). The table records the cost of the cheapest script, not the script.
    //   Each cell takes its diagonal unchanged on a match, otherwise 1 + the minimum of
    //   left (insert), above (delete) and diagonal (replace) — three neighbours, which
    //   is one more than LCS needs, and the reason edit distance cannot be collapsed to
    //   a single row without keeping the diagonal in a temporary.
    //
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
    //
    // * DRY RUN (a = "horse", b = "ros")
    //   Two rows of width m+1. prev starts as the base row [0, 1, 2, 3], and each new
    //   row sets cur[0] = i before sweeping j upward.
    //    row | char | cur
    //     0  |  ""  | [0, 1, 2, 3]
    //     1  | 'h'  | [1, 1, 2, 3]
    //     2  | 'o'  | [2, 2, 1, 2]
    //     3  | 'r'  | [3, 2, 2, 2]
    //     4  | 's'  | [4, 3, 3, 2]
    //     5  | 'e'  | [5, 4, 4, 3]
    //   -> prev[m] = 3.
    //   All three neighbours are still reachable with two rows: prev[j-1] is the
    //   diagonal, prev[j] is above, and cur[j-1] is to the left in the row being built.
    //   cur[0] = i is easy to forget and is not optional — without it the row would
    //   start at 0 and every distance in that row would come out too small.
    //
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
