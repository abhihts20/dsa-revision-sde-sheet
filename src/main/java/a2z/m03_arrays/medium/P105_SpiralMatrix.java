package a2z.m03_arrays.medium;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #105 Print the matrix in spiral manner
 * https://takeuforward.org/practice/dsa/print-the-matrix-in-spiral-manner
 * =====================================================================================
 *
 * PROBLEM
 *   Return all elements of an m x n matrix in clockwise spiral order, starting at the
 *   top-left.
 *     Input : [[1, 2],
 *              [3, 4],
 *              [5, 6]]
 *     Output: [1, 2, 4, 6, 5, 3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Can the matrix be non-square (m != n)?" (Yes. This is where most bugs come
 *      from.)
 *    - "Can it be empty, a single row, or a single column?"
 *
 * 2. Progression:
 *    "There's no brute-vs-optimal in time here, since every element must be output
 *     once, so O(m*n) is the floor. I can simulate the walk with a direction array
 *     and a visited matrix (O(m*n) extra space), or peel the matrix layer by layer
 *     with four boundaries, which needs O(1) extra space."
 *
 * 3. KEY INSIGHT:
 *    "Keep four walls: top, bottom, left, right. Traverse one side, then move that wall
 *     inward. Before the 3rd and 4th sides, check that the walls haven't crossed, or a
 *     single remaining row/column gets printed twice."
 *
 * 4. Approaches at a glance:
 *    | Approach                    | Time   | Space      |
 *    |-----------------------------|--------|------------|
 *    | Direction simulation        | O(m*n) | O(m*n)     |
 *    | Four boundaries (layers)    | O(m*n) | O(1) extra |
 * =====================================================================================
 */
public class P105_SpiralMatrix {

    // =================================================================================
    // * APPROACH 1 — SIMULATION: walk and turn right when blocked
    // =================================================================================
    // ? INTUITION
    // ?   Imagine a robot that walks right. Whenever the next cell is outside the matrix
    // ?   or already visited, it turns 90° clockwise (right -> down -> left -> up -> right).
    // ?   It stops after collecting m*n cells.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll simulate the spiral. I keep direction vectors for right, down, left, up,
    // ?    and a visited matrix. At each step I record the current cell, mark it visited,
    // ?    and look at the next cell in the current direction. If it's out of bounds or
    // ?    already visited, I rotate the direction clockwise. I repeat exactly m*n times.
    // ?    It's O(m*n) time but also O(m*n) extra space for the visited array, which I can
    // ?    remove with the boundary approach."
    //
    // * DRY RUN  ([[1,2],[3,4],[5,6]])
    //   step | cell  | value | next in dir      | turn?
    //   1    | (0,0) |  1    | (0,1) ok         |
    //   2    | (0,1) |  2    | (0,2) out        | -> down, next (1,1)
    //   3    | (1,1) |  4    | (2,1) ok         |
    //   4    | (2,1) |  6    | (3,1) out        | -> left, next (2,0)
    //   5    | (2,0) |  5    | (2,-1) out       | -> up, next (1,0)
    //   6    | (1,0) |  3    | done (6 = m*n)   |
    //   -> [1, 2, 4, 6, 5, 3]
    //
    // * COMPLEXITY
    //   Time : O(m*n) — each cell is visited once, O(1) work per cell.
    //   Space: O(m*n) — visited matrix.
    // =================================================================================
    static List<Integer> spiralSimulation(int[][] mat) {
        List<Integer> res = new ArrayList<>();
        if (mat.length == 0) return res;
        int m = mat.length, n = mat[0].length;
        boolean[][] seen = new boolean[m][n];
        int[] dr = {0, 1, 0, -1};                   // row change for right, down, left, up
        int[] dc = {1, 0, -1, 0};                   // col change for right, down, left, up
        int r = 0, c = 0, d = 0;                    // start at top-left facing right
        for (int k = 0; k < m * n; k++) {
            res.add(mat[r][c]);                     // collect current cell
            seen[r][c] = true;
            int nr = r + dr[d], nc = c + dc[d];     // where we'd go next
            if (nr < 0 || nr >= m || nc < 0 || nc >= n || seen[nr][nc]) {
                d = (d + 1) % 4;                    // blocked -> turn clockwise
                nr = r + dr[d];
                nc = c + dc[d];
            }
            r = nr;
            c = nc;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: four shrinking boundaries
    // =================================================================================
    // ? INTUITION
    // ?   The spiral is a sequence of rectangular "rings". Keep the current ring as four
    // ?   boundaries. Each loop iteration prints the ring's four sides and shrinks it:
    // ?     1. top row, left -> right            then top++
    // ?     2. right column, top -> bottom       then right--
    // ?     3. bottom row, right -> left         then bottom--   (only if top <= bottom)
    // ?     4. left column, bottom -> top        then left++     (only if left <= right)
    // ?   The two guards matter when only one row or one column remains. Without them,
    // ?   steps 3/4 would walk back over cells already printed by steps 1/2.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll maintain four pointers: top, bottom, left, right. While top <= bottom and
    // ?    left <= right: I print the top row from left to right and move top down; print
    // ?    the right column from top to bottom and move right inward. Then, only if a row
    // ?    still remains, I print the bottom row from right to left and move bottom up.
    // ?    Only if a column still remains, I print the left column from bottom to top and
    // ?    move left inward. Those two checks handle matrices like a single row or column.
    // ?    Every element is printed once: O(m*n) time and O(1) extra space."
    //
    // * DRY RUN  (3 x 4 matrix)
    //    1  2  3  4
    //    5  6  7  8
    //    9 10 11 12
    //   Iter 1 (top=0,bottom=2,left=0,right=3):
    //     → top row        : 1 2 3 4          top=1
    //     ↓ right col      : 8 12             right=2
    //     ← bottom row     : 11 10 9          bottom=1   (top<=bottom ✓)
    //     ↑ left col       : 5                left=1     (left<=right ✓)
    //   Iter 2 (top=1,bottom=1,left=1,right=2):
    //     → top row        : 6 7              top=2
    //     ↓ right col      : (none: top>bottom) right=1
    //     ← guard fails (top=2 > bottom=1) -> skipped   <- prevents printing 7 6 again
    //     ↑ left<=right ✓ but loop range empty
    //   Result: 1 2 3 4 8 12 11 10 9 5 6 7
    //
    // * COMPLEXITY
    //   Time : O(m*n) — every cell is output exactly once.
    //   Space: O(1) extra (output list not counted).
    //
    // ! EDGE CASES
    // !   - Single row [[1,2,3]] -> guards stop the reverse walk -> [1,2,3].
    // !   - Single column -> [top..bottom] printed once.
    // !   - Empty matrix -> return [].
    // =================================================================================
    static List<Integer> spiral(int[][] mat) {
        List<Integer> res = new ArrayList<>();
        if (mat.length == 0) return res;
        int top = 0, bottom = mat.length - 1;       // row boundaries (inclusive)
        int left = 0, right = mat[0].length - 1;    // column boundaries (inclusive)
        while (top <= bottom && left <= right) {
            for (int j = left; j <= right; j++) res.add(mat[top][j]);       // → along top row
            top++;                                                          // top row consumed
            for (int i = top; i <= bottom; i++) res.add(mat[i][right]);     // ↓ along right column
            right--;                                                        // right column consumed
            if (top <= bottom) {                                            // a bottom row still exists
                for (int j = right; j >= left; j--) res.add(mat[bottom][j]); // ← along bottom row
                bottom--;
            }
            if (left <= right) {                                            // a left column still exists
                for (int i = bottom; i >= top; i--) res.add(mat[i][left]);   // ↑ along left column
                left++;
            }
        }
        return res;
    }

    public static void main(String[] args) {
        int[][] m1 = {{1, 2}, {3, 4}, {5, 6}};
        int[][] m2 = {{1, 2, 3, 4}, {5, 6, 7, 8}, {9, 10, 11, 12}};
        int[][] m3 = {{1, 2, 3}};
        System.out.println("Simulation: " + spiralSimulation(m1)); // [1, 2, 4, 6, 5, 3]
        System.out.println("Boundaries: " + spiral(m1));           // [1, 2, 4, 6, 5, 3]
        System.out.println("3x4       : " + spiral(m2));           // [1,2,3,4,8,12,11,10,9,5,6,7]
        System.out.println("Single row: " + spiral(m3));           // [1, 2, 3]
    }
}
