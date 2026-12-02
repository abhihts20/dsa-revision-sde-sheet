package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #29 Pattern 17 — Centred letter hill
 * https://takeuforward.org/practice/dsa/pattern-17
 * =====================================================================================
 *
 * PROBLEM
 *   Row i goes A up to the i-th letter and back down to A, centred.
 *     n = 3  ->    A
 *                 ABA
 *                ABCBA
 *
 * ROW TABLE (0-based i, n = 3)
 *   row i | spaces (n-1-i) | width (2i+1) | middle index (breakpoint) | content
 *     0   |      2         |     1        |  0                        | A
 *     1   |      1         |     3        |  1                        | ABA
 *     2   |      0         |     5        |  2                        | ABCBA
 *
 * KEY IDEA (the "breakpoint" technique): "Shape of Pattern 7; the letter rises until
 *   the middle column, then falls."
 * =====================================================================================
 */
public class P029_Pattern17 {

    // =================================================================================
    // * APPROACH 1 — Breakpoint technique
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The outline is the pyramid from Pattern 7: n-1-i spaces and 2i+1 cells in row i.
    // ?    For the letters, I start each row at 'A'. The middle column, at index
    // ?    (2i+1)/2, is the breakpoint: before it I increment the letter after printing,
    // ?    after it I decrement. That builds A, B, C, B, A. O(n^2) time, O(1) space."
    //
    // * DRY RUN (row i = 2, width 5, breakpoint 2)
    //   j=0: print A (j<2 -> B)
    //   j=1: print B (j<2 -> C)
    //   j=2: print C (j>=2 -> B)
    //   j=3: print B (-> A)
    //   j=4: print A          => "ABCBA"
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printBreakpoint(int n) {
        for (int i = 0; i < n; i++) {
            for (int s = 0; s < n - i - 1; s++) System.out.print(" ");  // centring spaces
            char ch = 'A';
            int width = 2 * i + 1;
            int breakpoint = width / 2;                                 // middle column
            for (int j = 0; j < width; j++) {
                System.out.print(ch);
                if (j < breakpoint) ch++;                               // climbing
                else ch--;                                              // descending
            }
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Distance-from-centre formula
    // =================================================================================
    // ? INTUITION
    // ?   In row i (width 2i+1), the centre column is j = i. The letter at column j is
    // ?   'A' + (i - |i - j|): highest at the centre, 'A' at both ends.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Without the running char: the letter at column j depends on how far j is from
    // ?    the centre column i. It's 'A' plus (i minus that distance). This 'distance from
    // ?    the centre' idea works for any symmetric hill or diamond pattern."
    //
    // * DRY RUN (i = 2): j=0 -> 2-2=0 'A'; j=1 -> 1 'B'; j=2 -> 2 'C'; j=3 -> 'B'; j=4 -> 'A'
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static void printFormula(int n) {
        for (int i = 0; i < n; i++) {
            StringBuilder row = new StringBuilder(" ".repeat(n - i - 1));
            for (int j = 0; j < 2 * i + 1; j++) {
                row.append((char) ('A' + i - Math.abs(i - j)));
            }
            System.out.println(row);
        }
    }

    public static void main(String[] args) {
        printBreakpoint(4);
        System.out.println("--");
        printFormula(4);
    }
}
