package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #33 Pattern 21 — Hollow square
 * https://takeuforward.org/practice/dsa/pattern-21
 * =====================================================================================
 *
 * PROBLEM
 *   n x n square: stars on the border, spaces inside.
 *     n = 4  ->  ****
 *                *  *
 *                *  *
 *                ****
 *
 * KEY IDEA: "A cell is on the border iff it's in the first/last row OR the first/last
 *            column."
 * =====================================================================================
 */
public class P033_Pattern21 {

    // =================================================================================
    // * APPROACH 1 — Border check per cell
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I loop over every cell of the n x n grid. If the row is 0 or n-1, or the column
    // ?    is 0 or n-1, it's on the border and I print a star; otherwise a space. O(n^2)
    // ?    time, O(1) space."
    //
    // * DRY RUN (n = 4, row 1): j=0 border '*' ; j=1 ' ' ; j=2 ' ' ; j=3 border '*' -> "*  *"
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printBorderCheck(int n) {
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                boolean border = i == 0 || j == 0 || i == n - 1 || j == n - 1;
                System.out.print(border ? "*" : " ");
            }
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Only two row types exist
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The first and last rows are full, and every middle row is a star, n-2 spaces
    // ?    and a star. I build both strings once and print the right one per row. n = 1 is
    // ?    a special case: just one star."
    //
    // * DRY RUN (n = 4)
    //   Only two distinct rows exist, so both are built once, before the loop:
    //     full   = "*".repeat(4)              = "****"
    //     hollow = "*" + " ".repeat(4 - 2) + "*" = "*  *"
    //    i | first or last row ? | printed
    //    0 | yes (i == 0)        | ****
    //    1 | no                  | *  *
    //    2 | no                  | *  *
    //    3 | yes (i == n - 1)    | ****
    //   The n == 1 guard matters: " ".repeat(1 - 2) would be repeat(-1), which throws
    //   IllegalArgumentException, so a 1x1 square is answered with a bare "*".
    //
    // * COMPLEXITY: Time O(n^2) output, Space O(n).
    // =================================================================================
    static void printTwoRowTypes(int n) {
        String full = "*".repeat(n);
        String hollow = n == 1 ? "*" : "*" + " ".repeat(n - 2) + "*";
        for (int i = 0; i < n; i++) {
            System.out.println(i == 0 || i == n - 1 ? full : hollow);
        }
    }

    public static void main(String[] args) {
        printBorderCheck(4);
        System.out.println("--");
        printTwoRowTypes(4);
    }
}
