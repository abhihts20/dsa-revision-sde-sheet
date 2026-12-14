package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #30 Pattern 18 — Letter triangle from the n-th letter
 * https://takeuforward.org/practice/dsa/pattern-18
 * =====================================================================================
 *
 * PROBLEM
 *   Row i prints the last i letters of the first n letters, in order.
 *     n = 3  ->  C
 *                B C
 *                A B C
 *
 * ROW TABLE (0-based i, n = 3, last = 'C')
 *   row i | start letter (last - i) | content
 *     0   |  C                      | C
 *     1   |  B                      | B C
 *     2   |  A                      | A B C
 * =====================================================================================
 */
public class P030_Pattern18 {

    // =================================================================================
    // * APPROACH 1 — Compute each row's starting letter
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every row ends at the n-th letter, last = 'A' + n - 1. Row i starts i letters
    // ?    before it, at last - i, and goes up to last. So I loop a char from last - i to
    // ?    last. O(n^2) time, O(1) space."
    //
    // * DRY RUN (n = 3): i=0: C ; i=1: B..C ; i=2: A..C
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        char last = (char) ('A' + n - 1);           // n-th letter
        for (int i = 0; i < n; i++) {
            StringBuilder row = new StringBuilder();
            for (char ch = (char) (last - i); ch <= last; ch++) {
                if (row.length() > 0) row.append(' ');
                row.append(ch);
            }
            System.out.println(row);
        }
    }

    // =================================================================================
    // * APPROACH 2 — Prepend one letter per row
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each row is the previous row with one earlier letter added at the FRONT, so I
    // ?    insert at index 0 of a StringBuilder. Inserting is O(row length), still O(n^2)
    // ?    overall."
    //
    // * DRY RUN (n = 5)
    //   Row i starts with the letter at 'A' + n - 1 - i, i.e. the alphabet walked
    //   backwards from 'E': i = 0 gives 'A' + 5 - 1 - 0 = 'E', i = 1 gives 'D', ...
    //    i | ch  | insert at the front | row         | printed
    //    0 | 'E' | "" -> "E"           | "E"         | E
    //    1 | 'D' | space, then 'D'     | "D E"       | D E
    //    2 | 'C' | space, then 'C'     | "C D E"     | C D E
    //    3 | 'B' | space, then 'B'     | "B C D E"   | B C D E
    //    4 | 'A' | space, then 'A'     | "A B C D E" | A B C D E
    //   The tail of each row is the whole previous row, so prepending keeps it; the
    //   guard on row.length() is what stops a leading space on the very first line.
    //
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static void printPrepend(int n) {
        StringBuilder row = new StringBuilder();
        for (int i = 0; i < n; i++) {
            char ch = (char) ('A' + n - 1 - i);     // next earlier letter
            if (row.length() > 0) row.insert(0, ' ');
            row.insert(0, ch);                      // add to the front
            System.out.println(row);
        }
    }

    public static void main(String[] args) {
        printNested(5);
        System.out.println("--");
        printPrepend(5);
    }
}
