package patterns.t05_strings;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * PATTERN GUIDE — STRINGS
 * =====================================================================================
 *
 * Strings reuse array patterns (two pointers, sliding window, hashing) plus a few of their
 * own. Java tip: Strings are immutable. Build with StringBuilder, compare with equals(),
 * and use char arrays / int[26] counts for speed.
 *
 * | # | Pattern                          | Signal                                               |
 * |---|----------------------------------|------------------------------------------------------|
 * | 1 | Character frequency array        | anagram, permutation-in-string, "can be rearranged", |
 * |   |                                  | ransom note, sort by frequency                       |
 * | 2 | Expand around centre             | palindromic substrings (count / longest), 2n-1       |
 * |   |                                  | centres                                              |
 * | 3 | Two pointers with skip / compare | valid palindrome (with deletions), backspace compare,|
 * |   |                                  | is-subsequence                                       |
 * | 4 | Stack for nested structure       | decode "3[a2[c]]", remove adjacent duplicates,       |
 * |   |                                  | simplify path, parentheses validity                  |
 * | 5 | In-place compaction (read/write) | string compression, remove characters, reverse words |
 *
 * WHERE THESE APPEAR IN THE SHEET: #64-#71 basics, #164-#170 medium strings
 *   (#169 longest palindromic substring = expand around centre), #295 balanced brackets,
 *   #498-#506 advanced (KMP/Z/hashing, see t17).
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Palindromic Substrings (count) -> expand around centre
 *   Q02 Valid Palindrome II            -> two pointers with one skip
 *   Q03 Decode String                  -> stack for nesting
 *   Q04 String Compression             -> in-place read/write
 * =====================================================================================
 */
public class PatternGuide {

    // =================================================================================
    // * PATTERN 1 — FREQUENCY ARRAY
    // =================================================================================
    // int[26] for lowercase, int[128] for ASCII. "Can s be built from letters of t?" means
    // count t, subtract s, and check none go negative.
    // =================================================================================
    static boolean canConstruct(String note, String magazine) {
        int[] c = new int[26];
        for (char ch : magazine.toCharArray()) c[ch - 'a']++;
        for (char ch : note.toCharArray()) if (--c[ch - 'a'] < 0) return false;
        return true;
    }

    // =================================================================================
    // * PATTERN 2 — EXPAND AROUND CENTRE
    // =================================================================================
    // Every palindrome has a centre: a character (odd length) or a gap between two
    // characters (even length). That's 2n-1 centres, each expanded while the ends match.
    // O(n^2) time, O(1) space. (Manacher's algorithm gives O(n), worth a mention only.)
    // =================================================================================
    static int expand(String s, int l, int r) {      // returns the palindrome length
        while (l >= 0 && r < s.length() && s.charAt(l) == s.charAt(r)) { l--; r++; }
        return r - l - 1;
    }

    static String longestPalindrome(String s) {
        int bestL = 0, bestLen = 0;
        for (int c = 0; c < s.length(); c++) {
            int len = Math.max(expand(s, c, c), expand(s, c, c + 1));   // odd and even centres
            if (len > bestLen) { bestLen = len; bestL = c - (len - 1) / 2; }
        }
        return s.substring(bestL, bestL + bestLen);
    }

    // =================================================================================
    // * PATTERN 3 — TWO POINTERS ON ONE OR TWO STRINGS
    // =================================================================================
    // isSubsequence: advance the pointer in s only on a match ; s is a subsequence iff it
    // gets fully consumed. O(|t|).
    // =================================================================================
    static boolean isSubsequence(String s, String t) {
        int i = 0;
        for (int j = 0; j < t.length() && i < s.length(); j++) if (s.charAt(i) == t.charAt(j)) i++;
        return i == s.length();
    }

    // =================================================================================
    // * PATTERN 4 — STACK FOR NESTED / CANCELLING STRUCTURE
    // =================================================================================
    // Push characters ; when the new char "cancels" the top (matching bracket, equal
    // adjacent char), pop. The stack holds the unresolved part.
    // =================================================================================
    static String removeAdjacentDuplicates(String s) {
        StringBuilder st = new StringBuilder();       // StringBuilder used as a char stack
        for (char ch : s.toCharArray()) {
            int n = st.length();
            if (n > 0 && st.charAt(n - 1) == ch) st.deleteCharAt(n - 1);   // cancel the pair
            else st.append(ch);
        }
        return st.toString();
    }

    static boolean validBrackets(String s) {
        Deque<Character> st = new ArrayDeque<>();
        for (char ch : s.toCharArray()) {
            if (ch == '(') st.push(')');              // push the EXPECTED closer
            else if (ch == '[') st.push(']');
            else if (ch == '{') st.push('}');
            else if (st.isEmpty() || st.pop() != ch) return false;
        }
        return st.isEmpty();
    }

    public static void main(String[] args) {
        System.out.println(canConstruct("aab", "baa"));               // true
        System.out.println(longestPalindrome("babad"));               // bab
        System.out.println(isSubsequence("ace", "abcde"));            // true
        System.out.println(removeAdjacentDuplicates("abbaca"));       // ca
        System.out.println(validBrackets("{[()]}") + " " + validBrackets("(]"));   // true false
    }
}
