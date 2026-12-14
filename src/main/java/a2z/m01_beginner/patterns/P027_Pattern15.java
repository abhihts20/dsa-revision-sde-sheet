package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #27 Pattern 15 — Inverted letter triangle
 * https://takeuforward.org/practice/dsa/pattern-15
 * =====================================================================================
 *
 * PROBLEM
 *   Row i contains letters A through the (n - i + 1)th letter.
 *     n = 3  ->  ABC
 *                AB
 *                A
 *
 * ROW TABLE (0-based i, n = 3): letters per row = n - i -> 3, 2, 1
 * =====================================================================================
 */
public class P027_Pattern15 {

    // =================================================================================
    // * APPROACH 1 — Nested loops
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "This combines Pattern 5's shrinking shape with letters. Row i (0-based) prints
    // ?    n - i letters starting from 'A', so the char loop goes from 'A' while it's less
    // ?    than 'A' + (n - i). O(n^2) time, O(1) space."
    //
    // * DRY RUN (n = 3): i=0 -> ABC ; i=1 -> AB ; i=2 -> A
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int i = 0; i < n; i++) {
            for (char ch = 'A'; ch < 'A' + (n - i); ch++) {  // n - i letters
                System.out.print(ch);
            }
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Build the full row once, print shrinking prefixes
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every row is a prefix of the first row, so I build 'AB...' once and print its
    // ?    prefixes of length n, n-1, down to 1."
    //
    // * DRY RUN (n = 5)
    //   First loop builds full = "ABCDE" once. Then len counts DOWN and each line is
    //   the first len letters of it.
    //    len | full.substring(0, len) | printed
    //     5  |        "ABCDE"         | ABCDE
    //     4  |        "ABCD"          | ABCD
    //     3  |        "ABC"           | ABC
    //     2  |        "AB"            | AB
    //     1  |        "A"             | A
    //   Every row is a prefix of the widest one, so the letters never have to be
    //   regenerated — only the cut point moves.
    //
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static void printPrefixes(int n) {
        StringBuilder full = new StringBuilder();
        for (int i = 0; i < n; i++) full.append((char) ('A' + i));
        for (int len = n; len >= 1; len--) {
            System.out.println(full.substring(0, len));      // first len letters
        }
    }

    public static void main(String[] args) {
        printNested(5);
        System.out.println("--");
        printPrefixes(5);
    }
}
