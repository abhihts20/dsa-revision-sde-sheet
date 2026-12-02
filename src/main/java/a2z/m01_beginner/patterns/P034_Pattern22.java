package a2z.m01_beginner.patterns;

/**
 * =====================================================================================
 * #34 Pattern 22 — Concentric number squares
 * https://takeuforward.org/practice/dsa/pattern-22
 * =====================================================================================
 *
 * PROBLEM
 *   (2n - 1) x (2n - 1) grid; outer ring = n, next ring = n - 1, ..., centre = 1.
 *     n = 3  ->  3 3 3 3 3
 *                3 2 2 2 3
 *                3 2 1 2 3
 *                3 2 2 2 3
 *                3 3 3 3 3
 *
 * KEY IDEA: "A cell's ring number is its distance to the NEAREST edge.
 *            value = n - min(top, left, bottom, right)."
 *
 * DISTANCE TABLE for cell (1, 3) in the 5x5 grid (n = 3):
 *   top = 1, left = 3, bottom = 5-1-1 = 3, right = 5-1-3 = 1 -> min = 1 -> value = 2 ✓
 *
 * This is the classic "hard" pattern: it shows there's sometimes a brute vs optimal
 * even for patterns.
 * =====================================================================================
 */
public class P034_Pattern22 {

    // =================================================================================
    // * APPROACH 1 — BRUTE: paint squares from outside in
    // =================================================================================
    // ? INTUITION
    // ?   Fill the whole grid with n, then fill the inner square (offset 1) with n-1,
    // ?   then the next inner square with n-2, ... Each smaller square overwrites the
    // ?   inside of the previous one, leaving rings.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A direct way: make a (2n-1) square matrix. For v from n down to 1, fill the
    // ?    square starting at offset n - v with value v. Each fill overwrites the interior
    // ?    of the previous one, leaving concentric rings. It's easy to see it's correct,
    // ?    but it repaints cells many times, O(n^3), and uses O(n^2) memory."
    //
    // * DRY RUN (n = 3): v=3 fill 5x5 with 3 ; v=2 fill rows/cols 1..3 with 2 ; v=1 fill (2,2)
    // * COMPLEXITY: Time O(n^3), Space O(n^2).
    // =================================================================================
    static void printPaintRings(int n) {
        int size = 2 * n - 1;
        int[][] g = new int[size][size];
        for (int v = n; v >= 1; v--) {
            int off = n - v;                        // this square's distance from the border
            for (int i = off; i < size - off; i++)
                for (int j = off; j < size - off; j++)
                    g[i][j] = v;                    // paint the whole inner square
        }
        printGrid(g);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: distance to the nearest edge
    // =================================================================================
    // ? INTUITION
    // ?   For cell (i, j) compute its distance to each of the four edges:
    // ?     top = i, left = j, bottom = size-1-i, right = size-1-j.
    // ?   The ring index d is the smallest of those, and value = n - d.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each cell's value only depends on how deep it is inside the square, meaning its
    // ?    distance to the closest edge. For cell (i, j) I compute the distances to the
    // ?    top, left, bottom and right edges, take the minimum, and print n minus that.
    // ?    The outer ring has distance 0 and prints n; the centre has distance n-1 and
    // ?    prints 1. Each cell is O(1), so it's O(n^2), the output size, with no matrix."
    //
    // * DRY RUN (n = 3, size 5, row i = 1)
    //   j | top left bottom right | min | value
    //   0 |  1   0    3     4     |  0  |  3
    //   1 |  1   1    3     3     |  1  |  2
    //   2 |  1   2    3     2     |  1  |  2
    //   3 |  1   3    3     1     |  1  |  2
    //   4 |  1   4    3     0     |  0  |  3     => "3 2 2 2 3"
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void printMinDistance(int n) {
        int size = 2 * n - 1;
        for (int i = 0; i < size; i++) {
            StringBuilder row = new StringBuilder();
            for (int j = 0; j < size; j++) {
                int top = i, left = j;
                int bottom = size - 1 - i, right = size - 1 - j;
                int d = Math.min(Math.min(top, bottom), Math.min(left, right)); // ring index
                if (j > 0) row.append(' ');
                row.append(n - d);                  // outer ring (d = 0) shows n
            }
            System.out.println(row);
        }
    }

    private static void printGrid(int[][] g) {
        for (int[] r : g) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < r.length; j++) {
                if (j > 0) sb.append(' ');
                sb.append(r[j]);
            }
            System.out.println(sb);
        }
    }

    public static void main(String[] args) {
        printPaintRings(3);
        System.out.println("--");
        printMinDistance(3);
    }
}
