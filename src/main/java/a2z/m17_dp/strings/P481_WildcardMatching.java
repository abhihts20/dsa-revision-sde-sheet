package a2z.m17_dp.strings;

import java.util.Arrays;

/**
 * =====================================================================================
 * #481 Wildcard matching
 * https://takeuforward.org/practice/dsa/wildcard-matching
 * =====================================================================================
 *
 * PROBLEM
 *   '?' matches one char, '*' matches any sequence (including empty). Whole-string match?
 *     str = "adceb", pat = "*a*b"  ->  true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "f(i, j) = does pat[0..i] match str[0..j]?
 *    pat[i] == str[j] or '?' -> f(i-1, j-1)
 *    pat[i] == '*'           -> f(i-1, j)   ('*' matches empty)
 *                            || f(i, j-1)   ('*' absorbs str[j] and stays available)
 *    else false
 *  base: both empty -> true ; pattern empty, str not -> false ;
 *        str empty -> true iff pat[0..i] is all '*'.
 *  memo O(n*m) -> tabulation -> two rows. (A greedy two-pointer with backtracking to the
 *  last '*' also works in O(n*m) worst case and O(1) space.)"
 * =====================================================================================
 */
public class P481_WildcardMatching {

    // =================================================================================
    // * APPROACH 1 — Memoisation
    // =================================================================================
    static boolean memo(String s, String p) {
        int[][] dp = new int[p.length()][s.length()];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(p.length() - 1, s.length() - 1, p, s, dp);
    }

    private static boolean f(int i, int j, String p, String s, int[][] dp) {
        if (i < 0 && j < 0) return true;
        if (i < 0) return false;
        if (j < 0) {                                 // rest of the pattern must be all '*'
            for (int k = 0; k <= i; k++) if (p.charAt(k) != '*') return false;
            return true;
        }
        if (dp[i][j] != -1) return dp[i][j] == 1;
        boolean r;
        char pc = p.charAt(i);
        if (pc == s.charAt(j) || pc == '?') r = f(i - 1, j - 1, p, s, dp);
        else if (pc == '*') r = f(i - 1, j, p, s, dp) || f(i, j - 1, p, s, dp);
        else r = false;
        dp[i][j] = r ? 1 : 0;
        return r;
    }

    // =================================================================================
    // * APPROACH 2 — Tabulation (1-indexed)
    // =================================================================================
    static boolean tabulation(String s, String p) {
        int n = p.length(), m = s.length();
        boolean[][] dp = new boolean[n + 1][m + 1];
        dp[0][0] = true;
        for (int i = 1; i <= n; i++) dp[i][0] = dp[i - 1][0] && p.charAt(i - 1) == '*';
        for (int i = 1; i <= n; i++)
            for (int j = 1; j <= m; j++) {
                char pc = p.charAt(i - 1);
                if (pc == s.charAt(j - 1) || pc == '?') dp[i][j] = dp[i - 1][j - 1];
                else if (pc == '*') dp[i][j] = dp[i - 1][j] || dp[i][j - 1];
            }
        return dp[n][m];
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (space): greedy two pointers with star backtracking
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Walk both strings. On a match/'?', advance both. On '*', remember its position and
    // ?    the current str index and let it match empty first. On a mismatch, if a previous '*'
    // ?    exists, let it absorb one more char (backtrack to just after the star, str index
    //    = saved + 1). At the end only '*'s may remain in the pattern. O(1) extra space."
    // =================================================================================
    static boolean greedy(String s, String p) {
        int i = 0, j = 0, star = -1, match = 0;
        while (i < s.length()) {
            if (j < p.length() && (p.charAt(j) == '?' || p.charAt(j) == s.charAt(i))) { i++; j++; }
            else if (j < p.length() && p.charAt(j) == '*') { star = j++; match = i; }
            else if (star != -1) { j = star + 1; i = ++match; }   // star absorbs one more char
            else return false;
        }
        while (j < p.length() && p.charAt(j) == '*') j++;
        return j == p.length();
    }

    public static void main(String[] args) {
        System.out.println(memo("adceb", "*a*b") + " " + tabulation("adceb", "*a*b") + " " + greedy("adceb", "*a*b"));   // true x3
        System.out.println(memo("acdcb", "a*c?b") + " " + tabulation("acdcb", "a*c?b") + " " + greedy("acdcb", "a*c?b"));   // false x3
    }
}
