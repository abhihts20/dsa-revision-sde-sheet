package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #18 Pattern 6 — Inverted number triangle
 * https://takeuforward.org/practice/dsa/pattern-6
 * =====================================================================================
 *
 * PROBLEM
 *   Row i prints 1 up to (n - i + 1).
 *     n = 3  ->  123
 *                12
 *                1
 *
 * ROW TABLE (n = 3)
 *   row i | count (n-i+1) | content
 *     1   |      3        | 1 2 3
 *     2   |      2        | 1 2
 *     3   |      1        | 1        -> shape of Pattern 5, content = column index j
 * =====================================================================================
 */
public class P018_Pattern6 {

    // =================================================================================
    // * APPROACH 1 — Nested loops
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "This combines Pattern 5's shape with Pattern 3's content. Row i has n - i + 1
    // ?    cells and each cell prints its column number j. O(n^2) time, O(1) space."
    //
    // * DRY RUN (n = 3): i=1: j=1..3 -> "123"; i=2: j=1..2 -> "12"; i=3: "1"
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= n - i + 1; j++) {
                System.out.print(j);                // 1, 2, ..., (n-i+1)
            }
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Every row is a PREFIX of "123...n"
    // =================================================================================
    // ? INTUITION
    // ?   Build "123...n" once and print shrinking prefixes. Numbers can have 2+ digits
    // ?   (n >= 10), so record where each number ends (end[k]) instead of assuming one char
    // ?   per number.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every row is a prefix of the first row. I build the full row once and remember
    // ?    the string length after appending each number, so it still works when numbers
    // ?    have multiple digits. Then I print the prefix ending at number n, then n-1, and
    // ?    so on down to 1."
    //
    // * DRY RUN (n = 4)
    //   First pass builds "1234" and records where each prefix ends:
    //    j | full   | end[j] = full.length()
    //    1 | "1"    |   1
    //    2 | "12"   |   2
    //    3 | "123"  |   3
    //    4 | "1234" |   4
    //   Second pass walks k downward and prints the prefix of that length:
    //    k | full[0, end[k]) | printed
    //    4 |   "1234"        | 1234
    //    3 |   "123"         | 123
    //    2 |   "12"          | 12
    //    1 |   "1"           | 1
    //   The end[] array is what makes this safe past n = 9: at n = 12, full is
    //   "123456789101112" and end[10] = 11, so the prefix still cuts after "10"
    //   rather than in the middle of a two-digit number.
    //
    // * COMPLEXITY: Time O(n^2) output, Space O(n).
    // =================================================================================
    static void printPrefixes(int n) {
        StringBuilder full = new StringBuilder();
        int[] end = new int[n + 1];                 // end[k] = length of prefix holding 1..k
        for (int j = 1; j <= n; j++) {
            full.append(j);                         // "123...n"
            end[j] = full.length();                 // works even when j has 2+ digits
        }
        StringBuilder out = new StringBuilder();
        for (int k = n; k >= 1; k--) {
            out.append(full, 0, end[k]).append('\n');   // prefix with numbers 1..k
        }
        System.out.print(out);
    }

    public static void main(String[] args) {
        printNested(4);
        System.out.println("--");
        printPrefixes(4);
    }
}
