package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #14 Pattern 2 — Right-angled star triangle
 * https://takeuforward.org/practice/dsa/pattern-2
 * =====================================================================================
 *
 * PROBLEM
 *   Row i (1-based) prints i stars.
 *     n = 3  ->  *
 *                **
 *                ***
 *
 * ROW TABLE
 *   row i (1-based) | stars
 *        1          |   1
 *        2          |   2
 *        3          |   3     -> stars = i  (inner bound depends on the row)
 *
 * KEY IDEA: "This is the first pattern where the inner loop's bound depends on the
 *            outer loop variable."
 * Output has 1 + 2 + ... + n = n(n+1)/2 stars -> Θ(n^2).
 * =====================================================================================
 */
public class P014_Pattern2 {

    // =================================================================================
    // * APPROACH 1 — Nested loops, inner bound = row number
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "There are n rows. Looking at the rows, row 1 has 1 star, row 2 has 2, so row i
    // ?    has i stars. The outer loop runs i from 1 to n, and the inner loop runs from 1
    // ?    to i. Total stars are n(n+1)/2, so O(n^2) time and O(1) space."
    //
    // * DRY RUN (n = 3)
    //   i=1: j=1          -> "*"
    //   i=2: j=1,2        -> "**"
    //   i=3: j=1,2,3      -> "***"
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int i = 1; i <= n; i++) {              // row i
            for (int j = 1; j <= i; j++) {          // exactly i stars in row i
                System.out.print("*");
            }
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Incremental row building
    // =================================================================================
    // ? INTUITION
    // ?   Row i = row (i-1) + one more star. Keep a StringBuilder and append one '*' per
    // ?   row instead of rebuilding from scratch.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each row is just the previous row with one extra star, so I keep a growing
    // ?    StringBuilder: append a star, emit the row. Building costs O(n) total; printing
    // ?    is still O(n^2) because that's the output size."
    //
    // * DRY RUN (n = 3)
    //    i | row.append('*') | row | out so far
    //    1 |       '*'       | "*"   | "*\n"
    //    2 |       '*'       | "**"  | "*\n**\n"
    //    3 |       '*'       | "***" | "*\n**\n***\n"
    //   one print -> *
    //                **
    //                ***
    //   Row i is row i-1 plus one character, so no row is ever rebuilt from scratch:
    //   the inner loop of the nested version disappears into a single append.
    //
    // * COMPLEXITY: Time O(n^2) (output), Space O(n) row + buffered output.
    // =================================================================================
    static void printIncremental(int n) {
        StringBuilder row = new StringBuilder();
        StringBuilder out = new StringBuilder();
        for (int i = 1; i <= n; i++) {
            row.append('*');                        // grow by one star
            out.append(row).append('\n');           // emit current row
        }
        System.out.print(out);
    }

    public static void main(String[] args) {
        printNested(3);
        System.out.println("--");
        printIncremental(3);
    }
}
