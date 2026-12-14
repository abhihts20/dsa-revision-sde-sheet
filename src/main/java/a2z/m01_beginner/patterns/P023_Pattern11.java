package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #23 Pattern 11 — Binary number triangle
 * https://takeuforward.org/practice/dsa/pattern-11
 * =====================================================================================
 *
 * PROBLEM
 *   Row i has i values alternating 1/0; odd rows start with 1, even rows with 0.
 *     n = 3  ->  1
 *                0 1
 *                1 0 1
 *
 * ROW TABLE
 *   row i | start | values
 *     1   |   1   | 1
 *     2   |   0   | 0 1
 *     3   |   1   | 1 0 1
 *   Cell (i, j), 1-based, is 1 exactly when (i + j) is EVEN.
 * =====================================================================================
 */
public class P023_Pattern11 {

    // =================================================================================
    // * APPROACH 1 — Decide the start bit per row, then toggle
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "It's a right triangle of bits. Odd rows start with 1, even rows start with 0, and
    // ?    inside a row the bit alternates. So for each row I set the starting value from
    // ?    the row's parity and flip it with v = 1 - v after printing each cell. O(n^2)
    // ?    time, O(1) space."
    //
    // * DRY RUN (n = 3)
    //   i=1: v=1 -> "1"
    //   i=2: v=0 -> 0, flip -> 1 => "0 1"
    //   i=3: v=1 -> 1, 0, 1      => "1 0 1"
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printToggle(int n) {
        for (int i = 1; i <= n; i++) {
            int v = (i % 2 == 1) ? 1 : 0;           // odd row -> 1, even row -> 0
            for (int j = 1; j <= i; j++) {
                System.out.print(v + (j < i ? " " : ""));
                v = 1 - v;                          // flip 1 <-> 0
            }
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Closed formula: (i + j) % 2 == 0 -> 1
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "There's also a direct formula: like a chessboard, cell (i, j) is 1 when i + j is
    // ?    even. Row 2, column 1 gives 3, which is odd, so 0, matching the pattern. No
    // ?    state is needed between cells."
    //
    // * DRY RUN (n = 4)
    //   Cell (i, j) holds 1 when (i + j) is even and 0 when it is odd — i is the row
    //   and j the position within it, both counting from 1.
    //    i | j : (i + j) % 2 == 0 ?            | row
    //    1 | 1: 1+1 = 2 even -> 1              | "1"
    //    2 | 1: 3 odd -> 0 ; 2: 4 even -> 1    | "0 1"
    //    3 | 1: 4 -> 1 ; 2: 5 -> 0 ; 3: 6 -> 1 | "1 0 1"
    //    4 | 1: 5 -> 0 ; 2: 6 -> 1 ;           |
    //      | 3: 7 -> 0 ; 4: 8 -> 1             | "0 1 0 1"
    //   Because the parity of i + j flips with every step in either direction, each
    //   row starts with the opposite digit to the row above — no toggle variable has
    //   to be carried between rows.
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printFormula(int n) {
        for (int i = 1; i <= n; i++) {
            StringBuilder row = new StringBuilder();
            for (int j = 1; j <= i; j++) {
                if (j > 1) row.append(' ');
                row.append((i + j) % 2 == 0 ? 1 : 0);   // chessboard parity
            }
            System.out.println(row);
        }
    }

    public static void main(String[] args) {
        printToggle(4);
        System.out.println("--");
        printFormula(4);
    }
}
