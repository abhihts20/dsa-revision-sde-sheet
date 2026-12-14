package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #22 Pattern 10 — Sideways half diamond
 * https://takeuforward.org/practice/dsa/pattern-10
 * =====================================================================================
 *
 * PROBLEM
 *   Star counts go 1, 2, ..., n, then back down to 1 (2n - 1 rows).
 *     n = 3 -> *, **, ***, **, *
 *
 * ROW TABLE (n = 3, 1-based r)
 *   r     | 1 2 3 4 5
 *   stars | 1 2 3 2 1     -> stars = r <= n ? r : 2n - r
 * =====================================================================================
 */
public class P022_Pattern10 {

    // =================================================================================
    // * APPROACH 1 — Two halves: grow, then shrink
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The top half is Pattern 2 (1..n stars) and the bottom half is Pattern 5 without
    // ?    its widest row (n-1..1 stars). So I write two loops in sequence. 2n-1 rows,
    // ?    O(n^2) stars, O(1) space."
    //
    // * DRY RUN (n = 3): growing 1,2,3 ; shrinking 2,1
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printTwoHalves(int n) {
        for (int i = 1; i <= n; i++) {              // growing half
            for (int j = 0; j < i; j++) System.out.print("*");
            System.out.println();
        }
        for (int i = n - 1; i >= 1; i--) {          // shrinking half (widest row not repeated)
            for (int j = 0; j < i; j++) System.out.print("*");
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — One loop with a mirrored formula
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With one loop over r = 1..2n-1, the star count is r while r <= n, and 2n - r
    // ?    after that. For n=3 that gives 1, 2, 3, 2, 1."
    //
    // * DRY RUN (n = 3, so the single loop runs r = 1 .. 2*3 - 1 = 5)
    //   stars = r when r <= n, and 2*n - r afterwards, which mirrors the count back
    //   down past the middle row.
    //    r | r <= 3 ? | stars           | row
    //    1 |   yes    | r = 1           | "*"
    //    2 |   yes    | r = 2           | "**"
    //    3 |   yes    | r = 3           | "***"   <- widest row, r == n
    //    4 |   no     | 2*3 - 4 = 2     | "**"
    //    5 |   no     | 2*3 - 5 = 1     | "*"
    //   The row count 2*n - 1 = 5 is odd for every n, because the middle row is shared
    //   by the growing and shrinking halves rather than printed twice.
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printOneLoop(int n) {
        for (int r = 1; r <= 2 * n - 1; r++) {
            int stars = r <= n ? r : 2 * n - r;     // mirror after the middle row
            for (int j = 0; j < stars; j++) System.out.print("*");
            System.out.println();
        }
    }

    public static void main(String[] args) {
        printTwoHalves(3);
        System.out.println("--");
        printOneLoop(3);
    }
}
