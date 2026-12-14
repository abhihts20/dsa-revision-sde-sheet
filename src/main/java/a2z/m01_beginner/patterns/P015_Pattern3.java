package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #15 Pattern 3 — Number triangle 1..i
 * https://takeuforward.org/practice/dsa/pattern-3
 * =====================================================================================
 *
 * PROBLEM
 *   Row i prints the numbers 1 to i written together.
 *     n = 3  ->  1
 *                12
 *                123
 *
 * ROW TABLE
 *   row i | cells printed
 *     1   | 1
 *     2   | 1 2
 *     3   | 1 2 3     -> the value printed is the COLUMN index j
 *
 * KEY IDEA: "Same shape as Pattern 2; only the content of each cell changes: print j
 *            instead of '*'."
 * =====================================================================================
 */
public class P015_Pattern3 {

    // =================================================================================
    // * APPROACH 1 — Nested loops, print the column index
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The shape is a right triangle like Pattern 2, so row i has i cells. The value
    // ?    in each cell is its column number: column 1 shows 1, column 2 shows 2. So the
    // ?    inner loop runs j from 1 to i and prints j. O(n^2) time, O(1) space."
    //
    // * DRY RUN (n = 3)
    //   i=1: j=1     -> "1"
    //   i=2: j=1,2   -> "12"
    //   i=3: j=1,2,3 -> "123"
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= i; j++) {
                System.out.print(j);                // value = column index
            }
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Incremental: row i = row (i-1) + "i"
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each row is the previous row with the number i appended, so I keep one
    // ?    StringBuilder and append i before printing row i."
    //
    // * DRY RUN (n = 4)
    //    i | row.append(i) | row    | out so far
    //    1 |      '1'      | "1"    | "1\n"
    //    2 |      '2'      | "12"   | "1\n12\n"
    //    3 |      '3'      | "123"  | "1\n12\n123\n"
    //    4 |      '4'      | "1234" | "1\n12\n123\n1234\n"
    //   one print -> 1
    //                12
    //                123
    //                1234
    //   Each row is a PREFIX of "1234", which is the observation that turns the nested
    //   print into one append per row.
    //
    // * COMPLEXITY: Time O(n^2) output, Space O(n).
    // =================================================================================
    static void printIncremental(int n) {
        StringBuilder row = new StringBuilder();
        StringBuilder out = new StringBuilder();
        for (int i = 1; i <= n; i++) {
            row.append(i);                          // extend previous row
            out.append(row).append('\n');
        }
        System.out.print(out);
    }

    public static void main(String[] args) {
        printNested(4);
        System.out.println("--");
        printIncremental(4);
    }
}
