package patterns.t05_strings;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q04 String Compression                    PATTERN: in-place read/write + run detection
 * (LeetCode 443)
 * =====================================================================================
 *
 * PROBLEM
 *   Compress the char array in place: each run becomes char + count (count omitted if 1,
 *   multi-digit counts written digit by digit). Return the new length.
 *     ['a','a','b','b','c','c','c'] -> 6, "a2b2c3"
 *     ['a','b','b','b','b','b','b','b','b','b','b','b','b'] -> 4, "ab12"
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "In place" + "output never longer than input" means read/write pointers. The compressed
 * form of a run (1 + digits) is never longer than the run itself, so write never passes
 * read.
 *
 * | Approach                                  | Time | Space |
 * |-------------------------------------------|------|-------|
 * | Better: build in a StringBuilder, copy    | O(n) | O(n)  |
 * | Optimal: in-place read/write              | O(n) | O(1)  |
 * =====================================================================================
 */
public class Q04_StringCompression {

    // =================================================================================
    // * APPROACH 1 — Extra buffer
    // =================================================================================
    static int withBuffer(char[] c) {
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < c.length) {
            int j = i;
            while (j < c.length && c[j] == c[i]) j++;
            sb.append(c[i]);
            if (j - i > 1) sb.append(j - i);
            i = j;
        }
        sb.getChars(0, sb.length(), c, 0);
        return sb.length();
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: in place
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "read finds each run [read, j). I write the character, then if the run is longer
    // ?    than 1, I write the digits of its length (Integer.toString). write <= read always
    // ?    holds because the encoding is never longer than the run. O(n), O(1)."
    //
    // * DRY RUN (a a b b c c c): run a(2) -> "a2" ; run b(2) -> "b2" ; run c(3) -> "c3" -> 6
    // ! EDGE CASES: a single char -> unchanged ; runs >= 10 -> multiple digits.
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(char[] c) {
        int write = 0, read = 0;
        while (read < c.length) {
            int j = read;
            while (j < c.length && c[j] == c[read]) j++;   // run [read, j)
            c[write++] = c[read];
            if (j - read > 1)
                for (char d : Integer.toString(j - read).toCharArray()) c[write++] = d;
            read = j;
        }
        return write;
    }

    public static void main(String[] args) {
        char[] a = "aabbccc".toCharArray(), b = a.clone();
        int k1 = withBuffer(a), k2 = optimal(b);
        System.out.println(k1 + " " + k2 + " " + new String(Arrays.copyOf(b, k2)));   // 6 6 a2b2c3
        char[] c = "abbbbbbbbbbbb".toCharArray();
        int k3 = optimal(c);
        System.out.println(k3 + " " + new String(Arrays.copyOf(c, k3)));               // 4 ab12
    }
}
