package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #32 Pattern 20 — Butterfly
 * https://takeuforward.org/practice/dsa/pattern-20
 * =====================================================================================
 *
 * PROBLEM
 *   (2n - 1) rows; stars per side grow 1..n and shrink back; the gap shrinks to 0 in the
 *   middle row.
 *     n = 3  ->  *    *
 *                **  **
 *                ******
 *                **  **
 *                *    *
 *
 * ROW TABLE (n = 3, 1-based r) — width is always 2n
 *   r          | 1 2 3 4 5
 *   stars/side | 1 2 3 2 1     stars = r <= n ? r : 2n - r
 *   gap        | 4 2 0 2 4     gap   = 2n - 2*stars
 *
 * KEY IDEA: "This is the inverse of Pattern 19: grow-then-shrink instead of
 *            shrink-then-grow."
 * =====================================================================================
 */
public class P032_Pattern20 {

    // =================================================================================
    // * APPROACH 1 — Single loop with "stars" and derived "gap"
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "There are 2n-1 rows. The stars on each side climb 1 to n and come back down, so
    // ?    stars = r for r <= n, else 2n - r. The total width is always 2n, so the gap is
    // ?    whatever's left: 2n - 2*stars. Each row prints stars, gap, stars. O(n^2) time,
    // ?    O(1) space."
    //
    // * DRY RUN (n = 3): r=1 (1,4) ; r=2 (2,2) ; r=3 (3,0) ; r=4 (2,2) ; r=5 (1,4)
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printNested(int n) {
        for (int r = 1; r <= 2 * n - 1; r++) {
            int stars = r <= n ? r : 2 * n - r;     // 1,2,..,n,..,2,1
            int gap = 2 * (n - stars);              // width is fixed at 2n
            for (int k = 0; k < stars; k++) System.out.print("*");
            for (int k = 0; k < gap; k++) System.out.print(" ");
            for (int k = 0; k < stars; k++) System.out.print("*");
            System.out.println();
        }
    }

    // =================================================================================
    // * APPROACH 2 — Grid thinking: "is cell (r, c) filled?"
    // =================================================================================
    // ? INTUITION
    // ?   Treat the output as a (2n-1) x 2n grid. Cell (r, c) is a star if it's in the
    // ?   left wing (c < stars) or the right wing (c >= 2n - stars). This per-cell
    // ?   predicate approach generalises to ANY pattern, even irregular ones.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Another way to think about patterns is per cell: for each (row, column), decide
    // ?    star or space. Here a cell is a star if its column is within 'stars' of the left
    // ?    edge or of the right edge. It's a very general technique for symmetric shapes."
    //
    // * DRY RUN (n = 3; rows r = 1 .. 2*3 - 1 = 5, each 2*n = 6 cells wide)
    //   stars counts the cells filled at EACH side: r while r <= n, then 2*n - r.
    //   Cell c is filled when it is in the left wing (c < stars) or the right wing
    //   (c >= 2*n - stars); the untouched middle prints as spaces.
    //    r | stars       | left wing | right wing  | row
    //    1 | 1           | c = 0     | c = 5       | "*    *"
    //    2 | 2           | c = 0,1   | c = 4,5     | "**  **"
    //    3 | 3           | c = 0,1,2 | c = 3,4,5   | "******"   <- wings meet
    //    4 | 2*3 - 4 = 2 | c = 0,1   | c = 4,5     | "**  **"
    //    5 | 2*3 - 5 = 1 | c = 0     | c = 5       | "*    *"
    //   At r = 3 the two wings together cover all 6 cells, which is exactly where the
    //   butterfly's gap closes.
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printGrid(int n) {
        for (int r = 1; r <= 2 * n - 1; r++) {
            int stars = r <= n ? r : 2 * n - r;
            StringBuilder row = new StringBuilder();
            for (int c = 0; c < 2 * n; c++) {
                boolean filled = c < stars || c >= 2 * n - stars;   // in left or right wing
                row.append(filled ? '*' : ' ');
            }
            System.out.println(row);
        }
    }

    public static void main(String[] args) {
        printNested(3);
        System.out.println("--");
        printGrid(3);
    }
}
