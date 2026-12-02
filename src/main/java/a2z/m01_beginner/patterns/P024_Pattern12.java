package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #24 Pattern 12 — Number crown
 * https://takeuforward.org/practice/dsa/pattern-12
 * =====================================================================================
 *
 * PROBLEM
 *   Row i prints 1..i, then 2(n - i) spaces, then i..1.
 *     n = 3  ->  1    1
 *                12  21
 *                123321
 *
 * ROW TABLE (n = 3) — three segments
 *   row i | left (1..i) | gap      | right (i..1)
 *     1   | 1           | 4 spaces | 1
 *     2   | 12          | 2 spaces | 21
 *     3   | 123         | 0        | 321
 *   gap = 2(n - i); every row has total width 2n.
 * =====================================================================================
 */
public class P024_Pattern12 {

    // =================================================================================
    // * APPROACH 1 — Three inner loops
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each row has three parts: increasing numbers 1 to i, a gap, and decreasing
    // ?    numbers i to 1. The gap shrinks by 2 each row, starting at 2(n-1), so it's
    // ?    2(n-i). Since every row is 2n characters wide, it's O(n^2) time, O(1) space."
    //
    // * DRY RUN (n = 3)
    //   i=1: "1" + "    " + "1"
    //   i=2: "12" + "  " + "21"
    //   i=3: "123" + "" + "321"
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= i; j++) System.out.print(j);               // 1..i
            for (int s = 0; s < 2 * (n - i); s++) System.out.print(" ");    // gap
            for (int j = i; j >= 1; j--) System.out.print(j);               // i..1
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Maintain the gap in a variable (Striver's explanation)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Instead of recomputing 2(n-i), I start with gap = 2(n-1) and subtract 2 after
    // ?    each row. Same output and complexity, often easier to explain."
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printWithGapVar(int n) {
        int gap = 2 * (n - 1);                      // first row's gap
        for (int i = 1; i <= n; i++) {
            StringBuilder row = new StringBuilder();
            for (int j = 1; j <= i; j++) row.append(j);
            row.append(" ".repeat(gap));
            for (int j = i; j >= 1; j--) row.append(j);
            System.out.println(row);
            gap -= 2;                               // next row: two fewer spaces
        }
    }

    public static void main(String[] args) {
        printNested(4);
        System.out.println("--");
        printWithGapVar(4);
    }
}
