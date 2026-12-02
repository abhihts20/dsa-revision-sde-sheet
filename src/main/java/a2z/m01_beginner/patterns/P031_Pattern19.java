package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #31 Pattern 19 — Symmetric void
 * https://takeuforward.org/practice/dsa/pattern-19
 * =====================================================================================
 *
 * PROBLEM
 *   2n rows. Top half: stars per side shrink n..1 while the gap grows 0,2,4..;
 *   bottom half mirrors it.
 *     n = 3  ->  ******
 *                **  **
 *                *    *
 *                *    *
 *                **  **
 *                ******
 *
 * ROW TABLE (n = 3) — each row = [stars][gap][stars], total width 2n
 *   row | stars/side | gap
 *    0  |     3      |  0
 *    1  |     2      |  2
 *    2  |     1      |  4
 *    3  |     1      |  4     <- mirror
 *    4  |     2      |  2
 *    5  |     3      |  0
 *   top (0-based i):    stars = n - i, gap = 2i
 *   bottom (0-based i): stars = i + 1, gap = 2(n - i - 1)
 * =====================================================================================
 */
public class P031_Pattern19 {

    // =================================================================================
    // * APPROACH 1 — Two halves with their own formulas
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each row is stars, a gap, then the same number of stars again. In the top half
    // ?    the stars per side go n, n-1, ..., 1 and the gap goes 0, 2, 4, so stars = n - i
    // ?    and gap = 2i. The bottom half is the reverse: stars = i + 1, gap = 2(n - i - 1).
    // ?    I write a helper that prints one row given the star count and gap, then call it
    // ?    for both halves. 2n rows of 2n characters: O(n^2) time, O(1) space."
    //
    // * DRY RUN (n = 3): top: (3,0) (2,2) (1,4) ; bottom: (1,4) (2,2) (3,0)
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printHalves(int n) {
        for (int i = 0; i < n; i++) printRow(n - i, 2 * i);              // upper half
        for (int i = 0; i < n; i++) printRow(i + 1, 2 * (n - i - 1));    // lower half
    }

    private static void printRow(int stars, int gap) {
        for (int k = 0; k < stars; k++) System.out.print("*");   // left wing
        for (int k = 0; k < gap; k++) System.out.print(" ");     // void
        for (int k = 0; k < stars; k++) System.out.print("*");   // right wing
        System.out.println();
    }

    // =================================================================================
    // * APPROACH 2 — One loop with a mirrored distance d
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With one loop over 2n rows, I compute d = r for the top half and 2n-1-r for the
    // ?    bottom half, giving 0, 1, ..., n-1, n-1, ..., 0. Then stars = n - d and the gap
    // ?    is 2d."
    //
    // * DRY RUN (n = 3): r=0..5 -> d = 0,1,2,2,1,0
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static void printOneLoop(int n) {
        for (int r = 0; r < 2 * n; r++) {
            int d = r < n ? r : 2 * n - 1 - r;      // distance from the outer edge
            String wing = "*".repeat(n - d);
            System.out.println(wing + " ".repeat(2 * d) + wing);
        }
    }

    public static void main(String[] args) {
        printHalves(3);
        System.out.println("--");
        printOneLoop(3);
    }
}
