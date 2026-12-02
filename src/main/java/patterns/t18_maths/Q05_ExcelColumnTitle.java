package patterns.t18_maths;

/**
 * =====================================================================================
 * Q05 Excel Sheet Column Title (and Number)  PATTERN: bijective base-26 conversion
 * (LeetCode 168 / 171)
 * =====================================================================================
 *
 * PROBLEM
 *   1 -> "A", 26 -> "Z", 27 -> "AA", 28 -> "AB", 701 -> "ZY". Also the reverse.
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Base conversion with digits 1..26 (there's NO zero digit), called "bijective base-26".
 * Ordinary base-b conversion uses n % b and n / b. Here, subtract 1 first so the digits
 * become 0..25:  digit = (n - 1) % 26 ; n = (n - 1) / 26.
 * PITFALL: plain n % 26 maps 26 to 0 and breaks "Z".
 *
 * | Approach                                     | Time      | Space |
 * |----------------------------------------------|-----------|-------|
 * | Brute: count up from "A" incrementing a title | O(n * len) | O(len) |
 * | Optimal: repeated (n-1) % 26                 | O(log n)  | O(1)  |
 * =====================================================================================
 */
public class Q05_ExcelColumnTitle {

    // * APPROACH 1 — brute increment (like an odometer)
    static String brute(int n) {
        char[] t = {'A'};
        for (int i = 1; i < n; i++) t = increment(t);
        return new String(t);
    }

    private static char[] increment(char[] t) {
        int i = t.length - 1;
        while (i >= 0 && t[i] == 'Z') t[i--] = 'A';   // carry
        if (i >= 0) { t[i]++; return t; }
        char[] r = new char[t.length + 1];
        r[0] = 'A';
        System.arraycopy(t, 0, r, 1, t.length);
        return r;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Digits run 1..26, so I shift to 0..25 by decrementing before each step: append
    // ?    'A' + (n-1) % 26, then n = (n-1) / 26. The digits come out least significant first,
    // ?    so reverse at the end. O(log_26 n)."
    // * DRY RUN (701): 700 % 26 = 24 -> 'Y', n = 26 ; 25 % 26 = 25 -> 'Z', n = 0 -> "ZY"
    // * COMPLEXITY: Time O(log n), Space O(log n).
    // =================================================================================
    static String toTitle(int n) {
        StringBuilder sb = new StringBuilder();
        while (n > 0) {
            n--;                                      // shift 1..26 -> 0..25
            sb.append((char) ('A' + n % 26));
            n /= 26;
        }
        return sb.reverse().toString();
    }

    // The reverse direction (LC 171): Horner's rule with digits 1..26
    static int toNumber(String t) {
        int n = 0;
        for (char c : t.toCharArray()) n = n * 26 + (c - 'A' + 1);
        return n;
    }

    public static void main(String[] args) {
        for (int n : new int[]{1, 26, 27, 28, 701})
            System.out.print(brute(n) + "/" + toTitle(n) + "/" + toNumber(toTitle(n)) + " ");   // A Z AA AB ZY (round-trip)
        System.out.println();
    }
}
