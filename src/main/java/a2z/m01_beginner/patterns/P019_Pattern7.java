package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #19 Pattern 7 — Centred star pyramid
 * https://takeuforward.org/practice/dsa/pattern-7
 * =====================================================================================
 *
 * PROBLEM
 *   n rows; row i (1-based) has (n - i) leading spaces then (2i - 1) stars.
 *     n = 3  ->    *
 *                 ***
 *                *****
 *
 * ROW TABLE (n = 3)  — split every row into SEGMENTS: [spaces][stars]
 *   row i | spaces | stars
 *     1   |   2    |   1
 *     2   |   1    |   3
 *     3   |   0    |   5
 *   spaces: decreases by 1 from n-1 -> spaces = n - i
 *   stars : odd numbers 1,3,5      -> stars  = 2i - 1
 *   (Trailing spaces aren't needed; the visible shape is identical.)
 *
 * KEY IDEA: "Symmetric patterns = multiple inner loops, one per segment, each with its
 *            own formula."
 * =====================================================================================
 */
public class P019_Pattern7 {

    // =================================================================================
    // * APPROACH 1 — One inner loop per segment (spaces, then stars)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each row has two parts: leading spaces and then stars. Making a table for n=3,
    // ?    spaces go 2, 1, 0, which is n - i, and stars go 1, 3, 5, which is 2i - 1. So for
    // ?    each row I run one loop for the spaces and another for the stars, then print a
    // ?    newline. The last row has 2n-1 characters, so the total is O(n^2) time and
    // ?    O(1) space."
    //
    // * DRY RUN (n = 3)
    //   i=1: spaces 2 -> "  ", stars 1 -> "*"     => "  *"
    //   i=2: spaces 1 -> " ",  stars 3 -> "***"   => " ***"
    //   i=3: spaces 0,         stars 5 -> "*****" => "*****"
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int i = 1; i <= n; i++) {
            for (int s = 0; s < n - i; s++) System.out.print(" ");      // leading spaces
            for (int k = 0; k < 2 * i - 1; k++) System.out.print("*");  // odd number of stars
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Same formulas with String.repeat
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same formulas, but I let repeat build each segment and print every row at once."
    //
    // * DRY RUN (n = 4)
    //   Row i (counting from 1) is (n - i) spaces then (2*i - 1) stars, where n is the
    //   number of rows — so the star count climbs by two a row and stays odd, which is
    //   what centres the triangle.
    //    i | spaces = n - i | stars = 2*i - 1 | row
    //    1 |   4 - 1 = 3    |  2*1 - 1 = 1    | "   *"
    //    2 |   4 - 2 = 2    |  2*2 - 1 = 3    | "  ***"
    //    3 |   4 - 3 = 1    |  2*3 - 1 = 5    | " *****"
    //    4 |   4 - 4 = 0    |  2*4 - 1 = 7    | "*******"
    //   one print ->    *
    //                  ***
    //                 *****
    //                *******
    //   Every row is 3 + 1 = 2 + 3 = 1 + 5 = 0 + 7 = 7 characters wide, which is why
    //   the rows line up under one another.
    //
    // * COMPLEXITY: Time O(n^2), Space O(n) per row.
    // =================================================================================
    static void printRepeat(int n) {
        StringBuilder out = new StringBuilder();
        for (int i = 1; i <= n; i++) {
            out.append(" ".repeat(n - i)).append("*".repeat(2 * i - 1)).append('\n');
        }
        System.out.print(out);
    }

    public static void main(String[] args) {
        printNested(4);
        System.out.println("--");
        printRepeat(4);
    }
}
