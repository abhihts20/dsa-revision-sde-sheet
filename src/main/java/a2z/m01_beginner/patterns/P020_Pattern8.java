package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #20 Pattern 8 — Inverted centred pyramid
 * https://takeuforward.org/practice/dsa/pattern-8
 * =====================================================================================
 *
 * PROBLEM
 *   Top row has (2n - 1) stars; each row below loses 2 stars and gains a leading space.
 *     n = 3  ->  *****
 *                 ***
 *                  *
 *
 * ROW TABLE (n = 3, 0-based i)
 *   row i | spaces | stars
 *     0   |   0    |   5
 *     1   |   1    |   3
 *     2   |   2    |   1
 *   spaces = i ; stars = 2(n - i) - 1
 * =====================================================================================
 */
public class P020_Pattern8 {

    // =================================================================================
    // * APPROACH 1 — Nested loops with formulas
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "This is Pattern 7 upside down. Using 0-based rows: spaces are 0, 1, 2, which is
    // ?    just i, and stars are 5, 3, 1, which is 2(n - i) - 1. I check it on row 0:
    // ?    2n - 1 stars, correct. Two inner loops per row. O(n^2) time, O(1) space."
    //
    // * DRY RUN (n = 3): i=0 -> "*****"; i=1 -> " ***"; i=2 -> "  *"
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int i = 0; i < n; i++) {
            for (int s = 0; s < i; s++) System.out.print(" ");                 // i spaces
            for (int k = 0; k < 2 * (n - i) - 1; k++) System.out.print("*");   // shrinking stars
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Reuse Pattern 7's rows in reverse order
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Row i here equals row (n - i) of Pattern 7, so I loop Pattern 7's row index from
    // ?    n down to 1 using the same formulas."
    //
    // * DRY RUN (n = 4)
    //   Same two formulas as Pattern 7 — (n - i) spaces then (2*i - 1) stars, with n
    //   the number of rows — but i counts DOWN, so the widest row comes out first.
    //    i | spaces = n - i | stars = 2*i - 1 | row
    //    4 |   4 - 4 = 0    |  2*4 - 1 = 7    | "*******"
    //    3 |   4 - 3 = 1    |  2*3 - 1 = 5    | " *****"
    //    2 |   4 - 2 = 2    |  2*2 - 1 = 3    | "  ***"
    //    1 |   4 - 1 = 3    |  2*1 - 1 = 1    | "   *"
    //   one print -> *******
    //                 *****
    //                  ***
    //                   *
    //   Reversing the loop direction is the entire change: an upside-down pyramid is
    //   the same rows read bottom-up, so there is no second formula to derive.
    //
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static void printReverseOfPyramid(int n) {
        StringBuilder out = new StringBuilder();
        for (int i = n; i >= 1; i--) {              // Pattern 7 rows bottom-up
            out.append(" ".repeat(n - i)).append("*".repeat(2 * i - 1)).append('\n');
        }
        System.out.print(out);
    }

    public static void main(String[] args) {
        printNested(4);
        System.out.println("--");
        printReverseOfPyramid(4);
    }
}
