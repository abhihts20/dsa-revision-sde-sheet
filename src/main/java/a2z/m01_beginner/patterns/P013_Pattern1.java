package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #13 Pattern 1 — Solid square
 * https://takeuforward.org/practice/dsa/pattern-1
 * =====================================================================================
 *
 * PROBLEM
 *   Given n, print an n x n square of '*'.
 *     n = 3  ->  ***
 *                ***
 *                ***
 *
 * -------------------------------------------------------------------------------------
 * HOW TO SOLVE / EXPLAIN *ANY* PATTERN PROBLEM (the 4-step recipe)
 * -------------------------------------------------------------------------------------
 *   1. Outer loop = ROWS. Count how many lines are printed.
 *   2. Inner loop(s) = COLUMNS. Decide what goes in each segment of a row (spaces,
 *      stars, numbers, letters).
 *   3. Write each inner-loop bound as a FORMULA of the row index i. Build a small
 *      table (row -> count) and spot the relationship.
 *   4. Print a newline after each row.
 *
 *   Pattern problems have no brute-vs-optimal: the output itself has Θ(cells)
 *   characters, so every correct solution is optimal. The approaches below differ only
 *   in HOW the output is produced (char-by-char vs. building strings).
 *
 * ROW TABLE (step 3 of the recipe)
 *   row i (0-based) | stars
 *        0          |  n
 *        1          |  n
 *       ...         |  n       -> constant: inner loop always runs n times
 * =====================================================================================
 */
public class P013_Pattern1 {

    // =================================================================================
    // * APPROACH 1 — Nested loops, one character at a time
    // =================================================================================
    // ? INTUITION
    // ?   n rows and every row is identical: n stars. Outer loop picks the row, inner
    // ?   loop prints n stars, then a newline.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For any pattern, the outer loop is the number of rows and the inner loop is
    // ?    what's printed in each row. Here there are n rows and each has n stars,
    // ?    independent of the row, so the inner loop runs n times. After each row I print
    // ?    a newline. It prints n^2 characters, so O(n^2) time, which is optimal since
    // ?    that's the output size, and O(1) extra space."
    //
    // * DRY RUN (n = 3)
    //   i=0: j=0,1,2 -> "***"
    //   i=1: j=0,1,2 -> "***"
    //   i=2: j=0,1,2 -> "***"
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int i = 0; i < n; i++) {               // one iteration per row
            for (int j = 0; j < n; j++) {           // n columns in every row
                System.out.print("*");
            }
            System.out.println();                   // row done -> next line
        }
    }

    // =================================================================================
    // * APPROACH 2 — Build the row once, print it n times (faster I/O)
    // =================================================================================
    // ? INTUITION
    // ?   Every row is the same string, so build "*" * n once and reuse it. Collect all
    // ?   output in a StringBuilder and print once; far fewer System.out calls.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since all rows are identical, I can build the row string once with repeat and
    // ?    append it n times to a StringBuilder, then print once. Asymptotically it's the
    // ?    same O(n^2) output, but console I/O is expensive, so one big print is faster."
    //
    // * DRY RUN (n = 3)
    //   row = "*".repeat(3) = "***"   — built ONCE, before the loop
    //    i | out.append(row) | out so far
    //    0 |      "***"      | "***\n"
    //    1 |      "***"      | "***\n***\n"
    //    2 |      "***"      | "***\n***\n***\n"
    //   one System.out.print -> ***
    //                           ***
    //                           ***
    //   Identical output to the nested loops; the win is one I/O call instead of
    //   n*n, which dominates the runtime once n gets large.
    //
    // * COMPLEXITY: Time O(n^2), Space O(n^2) for the buffered output (O(n) for the row).
    // =================================================================================
    static void printWithRow(int n) {
        String row = "*".repeat(n);                 // e.g. n=3 -> "***"
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < n; i++) {
            out.append(row).append('\n');           // same row, n times
        }
        System.out.print(out);                      // single I/O call
    }

    public static void main(String[] args) {
        printNested(3);
        System.out.println("--");
        printWithRow(3);
    }
}
