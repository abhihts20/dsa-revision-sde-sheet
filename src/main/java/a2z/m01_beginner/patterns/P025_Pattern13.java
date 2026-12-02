package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #25 Pattern 13 — Floyd's triangle
 * https://takeuforward.org/practice/dsa/pattern-13
 * =====================================================================================
 *
 * PROBLEM
 *   Row i has i consecutive integers, continuing the count from the previous row.
 *     n = 3  ->  1
 *                2 3
 *                4 5 6
 *
 * ROW TABLE
 *   row i | count | first value = i(i-1)/2 + 1
 *     1   |   1   | 1
 *     2   |   2   | 2
 *     3   |   3   | 4
 *
 * KEY IDEA: "The value is NOT a function of (i, j) alone in the simple version; it's a
 *            counter that lives OUTSIDE both loops."
 * =====================================================================================
 */
public class P025_Pattern13 {

    // =================================================================================
    // * APPROACH 1 — Running counter
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The shape is a right triangle, with i numbers in row i. The numbers keep
    // ?    counting across rows, so I keep a counter declared outside both loops,
    // ?    starting at 1. In every cell I print it and increment it. O(n^2) time, O(1)
    // ?    space."
    //
    // * DRY RUN (n = 3)
    //   i=1: print 1            (num -> 2)
    //   i=2: print 2 3          (num -> 4)
    //   i=3: print 4 5 6        (num -> 7)
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printCounter(int n) {
        int num = 1;                                // continues across rows
        for (int i = 1; i <= n; i++) {
            StringBuilder row = new StringBuilder();
            for (int j = 1; j <= i; j++) {
                if (j > 1) row.append(' ');
                row.append(num++);                  // print, then advance the counter
            }
            System.out.println(row);
        }
    }

    // =================================================================================
    // * APPROACH 2 — Closed formula for the first number of row i
    // =================================================================================
    // ? INTUITION
    // ?   Rows 1..i-1 contain 1 + 2 + ... + (i-1) = i(i-1)/2 numbers, so row i starts at
    // ?   i(i-1)/2 + 1. Handy if asked "what's the first element of row k" without
    // ?   printing everything.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Without a counter: the rows before row i contain i(i-1)/2 numbers in total, so
    // ?    row i starts at i(i-1)/2 + 1 and has i consecutive numbers. This lets me jump
    // ?    to any row in O(1)."
    //
    // * DRY RUN: i=3 -> start = 3*2/2 + 1 = 4 -> 4 5 6
    // * COMPLEXITY: Time O(n^2) printing, O(1) per row start; Space O(1).
    // =================================================================================
    static void printFormula(int n) {
        for (int i = 1; i <= n; i++) {
            int start = i * (i - 1) / 2 + 1;        // first value of row i
            StringBuilder row = new StringBuilder();
            for (int j = 0; j < i; j++) {
                if (j > 0) row.append(' ');
                row.append(start + j);
            }
            System.out.println(row);
        }
    }

    public static void main(String[] args) {
        printCounter(4);
        System.out.println("--");
        printFormula(4);
    }
}
