package a2z.m03_arrays.medium;

import java.util.Arrays;

/**
 * =====================================================================================
 * #109 Rotate matrix by 90 degrees
 * https://takeuforward.org/practice/dsa/rotate-matrix-by-90-degrees
 * =====================================================================================
 *
 * PROBLEM
 *   Rotate an n x n matrix 90 degrees CLOCKWISE in place.
 *     Input : [[1, 2],      Output: [[3, 1],
 *              [3, 4]]               [4, 2]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Clockwise or anticlockwise?" (Clockwise; anticlockwise variant explained below.)
 *    - "Must it be in place?" (Yes, so the extra-matrix solution is only the brute.)
 *    - "Always square?" (Yes. In-place rotation of a non-square matrix is impossible.)
 *
 * 2. Progression:
 *    "Observe where an element goes: (i, j) -> (j, n-1-i). Brute: write into a new
 *     matrix using that formula, O(n^2) space. Optimal: that mapping equals TRANSPOSE
 *     followed by REVERSING EACH ROW, both doable in place, so O(1) space."
 *
 * 3. KEY INSIGHT:
 *    "The first row becomes the last column. Rotation = transpose + reverse rows."
 *
 * 4. Variants:
 *    - Anticlockwise 90°: transpose, then reverse each COLUMN (or reverse rows first,
 *      then transpose).
 *    - 180°: reverse every row, then reverse the row order.
 *
 * 5. Approaches at a glance:
 *    | Approach                       | Time   | Space  |
 *    |--------------------------------|--------|--------|
 *    | New matrix (i,j)->(j,n-1-i)    | O(n^2) | O(n^2) |
 *    | Transpose + reverse rows       | O(n^2) | O(1)   |
 *    | 4-way cycle swap per layer     | O(n^2) | O(1)   |
 * =====================================================================================
 */
public class P109_RotateMatrix90 {

    // =================================================================================
    // * APPROACH 1 — BRUTE: copy into a new matrix
    // =================================================================================
    // ? INTUITION
    // ?   Write the matrix out and look at where each value ends up:
    // ?     1 2 3        7 4 1
    // ?     4 5 6   ->   8 5 2
    // ?     7 8 9        9 6 3
    // ?   Row 0 [1,2,3] becomes column 2 (the last column), top to bottom.
    // ?   In general row i becomes column n-1-i, and column j becomes row j:
    // ?   (i, j) -> (j, n-1-i).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If I trace the example, the first row ends up as the last column, the second
    // ?    row as the second-last column, and so on. So element (i, j) moves to
    // ?    (j, n-1-i). The easiest implementation is a second n x n matrix filled with
    // ?    that formula and copied back. That's O(n^2) time and O(n^2) space, but the
    // ?    problem asks for in place."
    //
    // * DRY RUN  (3x3): 1 at (0,0) -> (0,2); 2 at (0,1) -> (1,2); 3 at (0,2) -> (2,2);
    //                 4 at (1,0) -> (0,1); ... 7 at (2,0) -> (0,0).
    //
    // * COMPLEXITY: Time O(n^2), Space O(n^2).
    // =================================================================================
    static void rotateBrute(int[][] mat) {
        int n = mat.length;
        int[][] res = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                res[j][n - 1 - i] = mat[i][j];      // row i -> column n-1-i
            }
        }
        for (int i = 0; i < n; i++) mat[i] = res[i]; // copy rows back
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL #1: transpose, then reverse every row
    // =================================================================================
    // ? INTUITION
    // ?   Break the mapping (i, j) -> (j, n-1-i) into two easy in-place steps:
    // ?     Transpose      : (i, j) -> (j, i)            swap across the main diagonal
    // ?     Reverse rows   : (j, i) -> (j, n-1-i)        mirror each row left-right
    // ?   Together they produce the rotation.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To do it in place, I notice the mapping (i, j) -> (j, n-1-i) is two simple
    // ?    operations combined. First transpose: swap mat[i][j] with mat[j][i], only for
    // ?    j > i, otherwise I'd swap every pair twice and undo it. Then reverse each row
    // ?    with two pointers. Both steps are in place: O(n^2) time and O(1) space. For an
    // ?    anticlockwise rotation I'd reverse each column instead of each row."
    //
    // * DRY RUN (3x3)
    //   original      transpose      reverse each row
    //   1 2 3         1 4 7          7 4 1
    //   4 5 6   ->    2 5 8    ->    8 5 2
    //   7 8 9         3 6 9          9 6 3
    //
    // * COMPLEXITY
    //   Time : O(n^2) — transpose touches n(n-1)/2 pairs, reversing touches n^2/2 pairs.
    //   Space: O(1).
    //
    // ! EDGE CASES: n = 1 -> unchanged. n = 0 -> nothing to do.
    // =================================================================================
    static void rotate(int[][] mat) {
        int n = mat.length;
        // Step 1: transpose (upper triangle only, else we'd swap back)
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                int t = mat[i][j];
                mat[i][j] = mat[j][i];
                mat[j][i] = t;
            }
        }
        // Step 2: reverse each row
        for (int[] row : mat) {
            for (int l = 0, r = n - 1; l < r; l++, r--) {
                int t = row[l];
                row[l] = row[r];
                row[r] = t;
            }
        }
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL #2: rotate 4 cells at a time, layer by layer
    // =================================================================================
    // ? INTUITION
    // ?   Under rotation, cells move in cycles of four: a top cell goes to the right
    // ?   side, right goes to bottom, bottom goes to left, left goes to top. Process the
    // ?   matrix as concentric layers. For each position along a layer's top edge,
    // ?   rotate its 4-cycle using a single temp variable. Each cell is written exactly
    // ?   once, versus twice with transpose + reverse.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Another in-place way: every element is part of a cycle of four positions
    // ?    (top, right, bottom, left) within its ring. For each ring, and for each offset
    // ?    along its top edge, I save the top value, move left into top, bottom into
    // ?    left, right into bottom, and the saved top into right. It's still O(n^2) time
    // ?    and O(1) space, with one write per cell, but the indices are trickier."
    //
    // * DRY RUN (3x3, layer 0: first=0, last=2)
    //   i=0 (off=0): cycle (0,0)->(0,2)->(2,2)->(2,0): top=1, left 7 -> top,
    //                bottom 9 -> left, right 3 -> bottom, 1 -> right
    //   i=1 (off=1): cycle (0,1)->(1,2)->(2,1)->(1,0): 2,6,8,4 rotate similarly
    //   Result: [[7,4,1],[8,5,2],[9,6,3]]
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static void rotateLayers(int[][] mat) {
        int n = mat.length;
        for (int layer = 0; layer < n / 2; layer++) {           // n/2 concentric rings
            int first = layer, last = n - 1 - layer;            // ring boundaries
            for (int i = first; i < last; i++) {                // each position on the top edge
                int off = i - first;                            // offset from the ring's corner
                int top = mat[first][i];                        // save top
                mat[first][i] = mat[last - off][first];         // left   -> top
                mat[last - off][first] = mat[last][last - off]; // bottom -> left
                mat[last][last - off] = mat[i][last];           // right  -> bottom
                mat[i][last] = top;                             // top    -> right
            }
        }
    }

    public static void main(String[] args) {
        int[][] a = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        int[][] b = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        int[][] c = {{1, 2, 3}, {4, 5, 6}, {7, 8, 9}};
        rotateBrute(a);
        rotate(b);
        rotateLayers(c);
        System.out.println("Brute     : " + Arrays.deepToString(a));
        System.out.println("Transpose : " + Arrays.deepToString(b));
        System.out.println("Layers    : " + Arrays.deepToString(c));
    }
}
