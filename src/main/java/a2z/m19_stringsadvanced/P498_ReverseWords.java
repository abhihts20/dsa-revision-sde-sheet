package a2z.m19_stringsadvanced;

/**
 * =====================================================================================
 * #498 Reverse every word in a string
 * https://takeuforward.org/practice/dsa/reverse-every-word-in-a-string
 * =====================================================================================
 *
 * PROBLEM
 *   Words in reverse order, single-space separated, extra spaces removed.
 *     "  the sky   is blue "  ->  "blue is sky the"
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Library: trim + split("\\s+") + join in reverse. O(n) time, O(n) space.
 * 2. Manual right-to-left scan: find each word's [start, end] from the back and append it.
 *    O(n), no regex.
 * 3. In-place (char array, as in C++): reverse the whole string, then reverse each word,
 *    then compact spaces. O(n) time, O(1) extra (Java strings are immutable, so we use a
 *    char[]).
 * =====================================================================================
 */
public class P498_ReverseWords {

    // =================================================================================
    // * APPROACH 1 — split + reverse join
    // =================================================================================
    static String library(String s) {
        String[] w = s.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = w.length - 1; i >= 0; i--) {
            sb.append(w[i]);
            if (i > 0) sb.append(' ');
        }
        return sb.toString();
    }

    // =================================================================================
    // * APPROACH 2 — Right-to-left scan
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Pointer i from the end: skip spaces; mark end; move left over non-spaces; that
    // ?    gives one word s[i+1..end]. Append it with a separating space. O(n)."
    // =================================================================================
    static String scan(String s) {
        StringBuilder sb = new StringBuilder();
        int i = s.length() - 1;
        while (i >= 0) {
            while (i >= 0 && s.charAt(i) == ' ') i--;
            if (i < 0) break;
            int end = i;
            while (i >= 0 && s.charAt(i) != ' ') i--;
            if (sb.length() > 0) sb.append(' ');
            sb.append(s, i + 1, end + 1);
        }
        return sb.toString();
    }

    // =================================================================================
    // * APPROACH 3 — In-place: reverse all, reverse each word, compact spaces
    // =================================================================================
    // * DRY RUN: "the sky" -> reverse all "yks eht" -> reverse words "sky the"
    // =================================================================================
    static String inPlace(String s) {
        char[] c = s.toCharArray();
        int n = c.length;
        reverse(c, 0, n - 1);
        int write = 0, i = 0;
        while (i < n) {
            if (c[i] == ' ') { i++; continue; }
            if (write > 0) c[write++] = ' ';         // single separator
            int start = write;
            while (i < n && c[i] != ' ') c[write++] = c[i++];
            reverse(c, start, write - 1);            // fix this word's orientation
        }
        return new String(c, 0, write);
    }

    private static void reverse(char[] c, int l, int r) {
        while (l < r) { char t = c[l]; c[l++] = c[r]; c[r--] = t; }
    }

    public static void main(String[] args) {
        String s = "  the sky   is blue ";
        System.out.println(library(s) + " | " + scan(s) + " | " + inPlace(s));   // blue is sky the x3
    }
}
