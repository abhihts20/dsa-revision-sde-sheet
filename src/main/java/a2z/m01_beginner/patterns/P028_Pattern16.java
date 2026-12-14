package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #28 Pattern 16 — Letter repeated per row
 * https://takeuforward.org/practice/dsa/pattern-16
 * =====================================================================================
 *
 * PROBLEM
 *   Row i repeats the i-th letter i times.
 *     n = 3  ->  A
 *                BB
 *                CCC
 *
 * ROW TABLE (0-based i): letter = 'A' + i, count = i + 1  (letter depends on the ROW)
 * =====================================================================================
 */
public class P028_Pattern16 {

    // =================================================================================
    // * APPROACH 1 — Nested loops
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "This is Pattern 4 with letters. The letter depends only on the row, (char)('A'
    // ?    + i), and row i has i + 1 copies. I compute the letter once per row and print it
    // ?    in the inner loop. O(n^2) time, O(1) space."
    //
    // * DRY RUN (n = 3): i=0 'A' x1 ; i=1 'B' x2 ; i=2 'C' x3
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int i = 0; i < n; i++) {
            char ch = (char) ('A' + i);             // this row's letter
            for (int j = 0; j <= i; j++) System.out.print(ch);  // i + 1 copies
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — String.repeat
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Each row is one letter repeated i+1 times, so I use repeat."
    //
    // * DRY RUN (n = 4)
    //   Row i uses the i-th letter, repeated (i + 1) times — the letter advances with
    //   the row while the count tracks the row number, so the two move together.
    //    i | (char)('A' + i) | repeat(i + 1) | printed
    //    0 |       'A'       |   1 time      | A
    //    1 |       'B'       |   2 times     | BB
    //    2 |       'C'       |   3 times     | CCC
    //    3 |       'D'       |   4 times     | DDDD
    //   repeat() replaces the inner print loop, so the rule "row i is its own letter,
    //   i+1 times" is visible in one line of code.
    //
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static void printRepeat(int n) {
        for (int i = 0; i < n; i++) {
            System.out.println(String.valueOf((char) ('A' + i)).repeat(i + 1));
        }
    }

    public static void main(String[] args) {
        printNested(4);
        System.out.println("--");
        printRepeat(4);
    }
}
