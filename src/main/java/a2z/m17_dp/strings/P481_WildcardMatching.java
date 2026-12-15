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
    //
    // * DRY RUN (s = "adceb", p = "*a*b", entered as f(3, 4) — pattern index first)
    //   '?' matches exactly one character; '*' matches any run, including empty, so it
    //   branches two ways: f(i-1, j) consumes the star (matches nothing more) and
    //   f(i, j-1) keeps it alive for another character.
    //     f(3,4): p[3]='b' == s[4]='b' -> f(2,3)
    //      |- f(2,3): p[2]='*' -> f(1,3) OR f(2,2)
    //      |   |- f(1,3): p[1]='a' vs s[3]='e' -> false
    //      |   +- f(2,2): '*' -> f(1,2) OR f(2,1)
    //      |       |- f(1,2): 'a' vs 'c' -> false
    //      |       +- f(2,1): '*' -> f(1,1) OR f(2,0)
    //      |           |- f(1,1): 'a' == s[1]='d'? no -> false
    //      |           +- f(2,0): '*' -> f(1,0) OR f(2,-1)
    //      |               |- f(1,0): 'a' == s[0]='a' -> f(0,-1)
    //      |               |   f(0,-1): j < 0, and p[0..0] = "*" is all stars -> TRUE
    //      |               -> TRUE
    //      -> true
    //   -> true: "*" absorbs "", 'a' matches 'a', the second "*" absorbs "dce", 'b'
    //   matches 'b'.
    //   The j < 0 base case is the one to get right: the string is exhausted, so the
    //   remaining pattern matches only if every character left is '*'. Returning plain
    //   true there would wrongly accept "a*b" against "".
    //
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
    //
    // * DRY RUN (s = "adceb", p = "*a*b")
    //   1-indexed, pattern down the rows. dp[0][0] = true (empty matches empty), and
    //   column 0 is true only while the pattern is nothing but stars.
    //   T marks a match; columns are the prefixes "", a, ad, adc, adce, adceb:
    //           ""  a  d  c  e  b
    //      ""   T   .  .  .  .  .
    //      *    T   T  T  T  T  T     a star matches every prefix, including empty
    //      a    .   T  .  .  .  .     only "a" against "a"
    //      *    .   T  T  T  T  T     carries the previous row rightward
    //      b    .   .  .  .  .  T     needs the prefix to end in 'b'
    //   -> dp[n][m] = T.
    //   The '*' row is the interesting one: dp[i][j] = dp[i-1][j] (star matches
    //   nothing) OR dp[i][j-1] (star eats one more character), which is what makes a
    //   true propagate to the right along the row.
    //   Column 0's seed matters: dp[i][0] = dp[i-1][0] && p[i-1] == '*'. The moment a
    //   non-star appears, the rest of that column is false forever — a concrete
    //   pattern character cannot match an empty string.
    //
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
    //
    // * DRY RUN (s = "adceb", p = "*a*b")
    //   No table at all: walk both strings, and whenever the pattern has a '*',
    //   remember where it was (star) and how much of s was consumed (match). On a later
    //   mismatch, rewind to just after that star and let it absorb one more character.
    //    i | j | situation                | action
    //    0 | 0 | p[0] = '*'               | star = 0, j = 1, match = 0
    //    0 | 1 | p[1] = 'a' == s[0] = 'a' | i = 1, j = 2
    //    1 | 2 | p[2] = '*'               | star = 2, j = 3, match = 1
    //    2 | 3 | p[3] = 'b' vs s[2] = 'c' | mismatch -> rewind: j = 3, match = 2, i = 2
    //    3 | 3 | p[3] = 'b' vs s[3] = 'e' | mismatch -> rewind: j = 3, match = 3, i = 3
    //    4 | 3 | p[3] = 'b' vs s[4] = 'b' | mismatch at i=3 -> rewind: match = 4, i = 4
    //      |   |                          | then 'b' == 'b' -> i = 5, j = 4
    //   s is exhausted; the trailing while loop finds no leftover '*' and j == p.length,
    //   so -> true.
    //   Only the LAST star needs remembering: if a match fails after it, backing up to
    //   an earlier star could never help, because the later star can absorb anything
    //   the earlier one would have. That is the insight that makes O(1) space legal.
    //   ("acdcb" against "a*c?b" returns false — the rewinding runs out of string.)
    //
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
