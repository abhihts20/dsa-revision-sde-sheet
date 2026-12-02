package a2z.m06_strings;

/**
 * =====================================================================================
 * #169 Longest Palindromic Substring
 * https://takeuforward.org/practice/dsa/longest-palindromic-substring
 * =====================================================================================
 *
 * PROBLEM
 *   Return the longest contiguous substring of s that is a palindrome.
 *     Input : "forgeeksskeegfor"  ->  Output: "geeksskeeg"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    "Brute: every substring + palindrome check, O(n^3). DP table pal[i][j], O(n^2) time
 *     and space. Expand around centre, O(n^2) time and O(1) space; this is the usual
 *     interview answer. Manacher's algorithm is O(n); mention it, rarely required."
 * 2. KEY INSIGHT (expand around centre):
 *    "Every palindrome mirrors around its centre. There are 2n - 1 centres: n single
 *     characters (odd length) and n - 1 gaps between characters (even length). Expand
 *     outward from each while the ends match."
 * 3. Approaches at a glance:
 *    | Approach                 | Time   | Space  |
 *    |--------------------------|--------|--------|
 *    | All substrings + check   | O(n^3) | O(1)   |
 *    | DP table                 | O(n^2) | O(n^2) |
 *    | Expand around centre     | O(n^2) | O(1)   |
 *    | Manacher                 | O(n)   | O(n)   |
 * =====================================================================================
 */
public class P169_LongestPalindromicSubstring {

    // =================================================================================
    // * APPROACH 1 — BRUTE: check every substring
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For every pair (i, j), I check whether s[i..j] is a palindrome with two pointers,
    // ?    and keep the longest. O(n^2) substrings times O(n) per check: O(n^3)."
    // * COMPLEXITY: Time O(n^3), Space O(1).
    // =================================================================================
    static String longestBrute(String s) {
        int bestL = 0, bestR = -1;
        for (int i = 0; i < s.length(); i++) {
            for (int j = i; j < s.length(); j++) {
                if (j - i > bestR - bestL && isPal(s, i, j)) {   // only check if it could be longer
                    bestL = i;
                    bestR = j;
                }
            }
        }
        return s.substring(bestL, bestR + 1);
    }

    private static boolean isPal(String s, int l, int r) {
        while (l < r) if (s.charAt(l++) != s.charAt(r--)) return false;
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: DP table
    // =================================================================================
    // ? INTUITION
    // ?   pal[i][j] = true if s[i..j] is a palindrome.
    // ?     length 1: true; length 2: s[i] == s[j];
    // ?     length >= 3: s[i] == s[j] && pal[i+1][j-1]   (inside must be a palindrome)
    // ?   Fill by increasing length so the inner result is ready.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A substring is a palindrome if its ends match and the inside is a palindrome.
    // ?    I build a boolean table pal[i][j] by increasing substring length, using the
    // ?    already-computed inner value. I track the longest true entry. O(n^2) time and
    // ?    O(n^2) space."
    //
    // * COMPLEXITY: Time O(n^2), Space O(n^2).
    // =================================================================================
    static String longestDp(String s) {
        int n = s.length();
        if (n == 0) return "";
        boolean[][] pal = new boolean[n][n];
        int bestL = 0, bestLen = 1;
        for (int len = 1; len <= n; len++) {
            for (int i = 0; i + len - 1 < n; i++) {
                int j = i + len - 1;
                if (len == 1) pal[i][j] = true;
                else if (len == 2) pal[i][j] = s.charAt(i) == s.charAt(j);
                else pal[i][j] = s.charAt(i) == s.charAt(j) && pal[i + 1][j - 1];
                if (pal[i][j] && len > bestLen) {
                    bestLen = len;
                    bestL = i;
                }
            }
        }
        return s.substring(bestL, bestL + bestLen);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (interview): expand around every centre
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every palindrome has a centre: a character for odd length, or the gap between
    // ?    two characters for even length. For each of the 2n - 1 centres, I expand two
    // ?    pointers outward while the characters match, and record the longest span. Each
    // ?    expansion is O(n), so O(n^2) time, but only O(1) extra space, which is better
    // ?    than the DP."
    //
    // * DRY RUN ("forgeeksskeegfor") centre between the two 's' (indices 6 and 7)
    //   (6,7) s==s ; (5,8) k==k ; (4,9) e==e ; (3,10) e==e ; (2,11) g==g ; (1,12) r vs f ✗
    //   palindrome = [2..11] = "geeksskeeg" (length 10), the longest overall
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static String longestExpand(String s) {
        if (s.isEmpty()) return "";
        int bestL = 0, bestR = 0;
        for (int c = 0; c < s.length(); c++) {
            int[] odd = expand(s, c, c);             // centre on a character
            int[] even = expand(s, c, c + 1);        // centre between c and c+1
            if (odd[1] - odd[0] > bestR - bestL) { bestL = odd[0]; bestR = odd[1]; }
            if (even[1] - even[0] > bestR - bestL) { bestL = even[0]; bestR = even[1]; }
        }
        return s.substring(bestL, bestR + 1);
    }

    // Expand while ends match; returns the inclusive [l, r] of the palindrome found.
    private static int[] expand(String s, int l, int r) {
        while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) {
            l--;
            r++;
        }
        return new int[]{l + 1, r - 1};              // step back to the last matching pair
    }

    // =================================================================================
    // * APPROACH 4 — Manacher's algorithm, O(n) (bonus)
    // =================================================================================
    // ? INTUITION
    // ?   Insert '#' between characters so every palindrome has odd length ("aba" becomes
    // ?   "#a#b#a#"). p[i] = the radius of the longest palindrome centred at position i of
    // ?   the transformed string (how far it extends on each side). Keep the palindrome
    // ?   whose RIGHT edge is furthest: centre c, right edge right = c + p[c].
    // ?   For a position i inside that palindrome (i < right), its mirror position around
    // ?   c is j = 2*c - i (same distance from c, on the other side). Because the whole
    // ?   stretch [c - p[c], c + p[c]] is symmetric, whatever palindrome sits at j is
    // ?   mirrored at i, as long as it stays inside the known palindrome:
    // ?       p[i] >= min(p[j], right - i)
    // ?   so expansion at i starts from that bound instead of 0, and the work is shared.
    // ?   Example: in "#a#b#a#" with c = 3 (the 'b'), p[3] = 3 and right = 6. For i = 4
    // ?   (the '#' after b), its mirror is j = 2*3 - 4 = 2, p[2] = 0, so p[4] >= min(0, 2) = 0.
    // ?   For i = 5 (the second 'a'): j = 1, p[1] = 1, right - i = 1 -> p[5] >= 1 for free.
    // ?   The right boundary only moves right -> O(n).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If asked for linear time: Manacher's algorithm reuses palindromes already found.
    // ?    Inside the rightmost known palindrome, the radius at i is at least the radius at
    // ?    its mirror position, capped by the boundary, so I only expand beyond what's
    // ?    known. Total expansion is linear."
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static String longestManacher(String s) {
        if (s.isEmpty()) return "";
        StringBuilder t = new StringBuilder("^");
        for (char c : s.toCharArray()) t.append('#').append(c);
        t.append("#$");                              // sentinels avoid bounds checks
        int n = t.length();
        int[] p = new int[n];
        int center = 0, right = 0;
        for (int i = 1; i < n - 1; i++) {
            int mirror = 2 * center - i;
            if (i < right) p[i] = Math.min(right - i, p[mirror]);   // reuse mirror's radius
            while (t.charAt(i + p[i] + 1) == t.charAt(i - p[i] - 1)) p[i]++;  // expand further
            if (i + p[i] > right) {                  // extended past the rightmost boundary
                center = i;
                right = i + p[i];
            }
        }
        int maxLen = 0, centerIdx = 0;
        for (int i = 1; i < n - 1; i++) {
            if (p[i] > maxLen) { maxLen = p[i]; centerIdx = i; }
        }
        int start = (centerIdx - maxLen) / 2;        // map back to the original string
        return s.substring(start, start + maxLen);
    }

    public static void main(String[] args) {
        String s = "forgeeksskeegfor";
        System.out.println("Brute   : " + longestBrute(s));     // geeksskeeg
        System.out.println("DP      : " + longestDp(s));        // geeksskeeg
        System.out.println("Expand  : " + longestExpand(s));    // geeksskeeg
        System.out.println("Manacher: " + longestManacher(s) + " " + longestManacher("babad")); // geeksskeeg bab
    }
}
