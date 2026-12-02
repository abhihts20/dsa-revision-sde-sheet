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
