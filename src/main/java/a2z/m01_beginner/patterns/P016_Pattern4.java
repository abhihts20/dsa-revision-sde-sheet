package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #16 Pattern 4 — Row number repeated
 * https://takeuforward.org/practice/dsa/pattern-4
 * =====================================================================================
 *
 * PROBLEM
 *   Row i prints the digit i, i times.
 *     n = 3  ->  1
 *                22
 *                333
 *
 * ROW TABLE
 *   row i | count | value
 *     1   |   1   |  1
 *     2   |   2   |  2
 *     3   |   3   |  3      -> count = i, value = ROW index i
 *
 * KEY IDEA: "Compare with Pattern 3: there the value came from the column (j); here it
 *            comes from the row (i). Spotting row-vs-column dependence is the skill."
 * =====================================================================================
 */
public class P016_Pattern4 {

    // =================================================================================
    // * APPROACH 1 — Nested loops, print the row index
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "It's a right triangle again, so row i has i cells. Every cell in row i shows
    // ?    the number i itself, which depends on the row, not the column. So the inner
    // ?    loop runs i times and prints i. O(n^2) time, O(1) space."
    //
    // * DRY RUN (n = 3): i=1 -> "1"; i=2 -> "22"; i=3 -> "333"
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= i; j++) {
                System.out.print(i);                // value depends on ROW only
            }
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — String.repeat per row
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Row i is literally the string of i repeated i times, so I can use repeat. Same
    // ?    complexity, cleaner code."
    //
    // * DRY RUN (n = 4)
    //    i | String.valueOf(i).repeat(i) | row    | out so far
    //    1 |        "1".repeat(1)        | "1"    | "1\n"
    //    2 |        "2".repeat(2)        | "22"   | "1\n22\n"
    //    3 |        "3".repeat(3)        | "333"  | ...
    //    4 |        "4".repeat(4)        | "4444" | "1\n22\n333\n4444\n"
    //   one print -> 1
    //                22
    //                333
    //                4444
    //   Row i is the digit i written i times, so repeat() states the rule directly
    //   instead of leaving the reader to infer it from an inner loop counter.
    //
    // * COMPLEXITY: Time O(n^2), Space O(n) per row.
    // =================================================================================
    static void printRepeat(int n) {
        StringBuilder out = new StringBuilder();
        for (int i = 1; i <= n; i++) {
            out.append(String.valueOf(i).repeat(i)).append('\n');
        }
        System.out.print(out);
    }

    public static void main(String[] args) {
        printNested(4);
        System.out.println("--");
        printRepeat(4);
    }
}
