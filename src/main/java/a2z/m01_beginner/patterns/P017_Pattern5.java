package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #17 Pattern 5 — Inverted star triangle
 * https://takeuforward.org/practice/dsa/pattern-5
 * =====================================================================================
 *
 * PROBLEM
 *   First row has n stars; each next row has one fewer.
 *     n = 3  ->  ***
 *                **
 *                *
 *
 * ROW TABLE (n = 3)
 *   row i (1-based) | stars
 *        1          |  3
 *        2          |  2
 *        3          |  1      -> stars = n - i + 1
 *
 * KEY IDEA: "When a count DEcreases as i increases, the formula is (something - i)."
 *           Check it on row 1: n - 1 + 1 = n. ✓
 * =====================================================================================
 */
public class P017_Pattern5 {

    // =================================================================================
    // * APPROACH 1 — Nested loops with formula n - i + 1
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "There are n rows. Row 1 has n stars, row 2 has n-1, so row i has n - i + 1. I
    // ?    verify with the first and last rows: row 1 gives n and row n gives 1. Then the
    // ?    inner loop just runs that many times. O(n^2) time, O(1) space."
    //
    // * DRY RUN (n = 3): i=1 -> 3 stars; i=2 -> 2; i=3 -> 1
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= n - i + 1; j++) {  // decreasing count per row
                System.out.print("*");
            }
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Start with the widest row, shrink by one each time
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Alternatively I build the widest row once and after printing each row I drop
    // ?    its last character with setLength, which is O(1). I stop when the row is empty."
    //
    // * DRY RUN (n = 4)
    //   row starts as the WIDEST row, "*".repeat(4) = "****", and loses one star a time.
    //    row    | out.append(row) | row.setLength(len - 1)
    //   "****"  |     "****"      | -> "***"
    //   "***"   |     "***"       | -> "**"
    //   "**"    |     "**"        | -> "*"
    //   "*"     |     "*"         | -> "" -> length 0, loop ends
    //   one print -> ****
    //                ***
    //                **
    //                *
    //   setLength only moves the builder's length field, so shrinking is O(1): no row
    //   is ever copied or rebuilt.
    //
    // * COMPLEXITY: Time O(n^2) output, Space O(n).
    // =================================================================================
    static void printShrinking(int n) {
        StringBuilder row = new StringBuilder("*".repeat(n));   // widest row first
        StringBuilder out = new StringBuilder();
        while (row.length() > 0) {
            out.append(row).append('\n');
            row.setLength(row.length() - 1);                    // remove one star: O(1)
        }
        System.out.print(out);
    }

    public static void main(String[] args) {
        printNested(4);
        System.out.println("--");
        printShrinking(4);
    }
}
