package a2z.m03_arrays.medium;

import java.util.Arrays;

/**
 * =====================================================================================
 * #110 Set Matrix Zeroes
 * https://takeuforward.org/practice/dsa/set-matrix-zeroes
 * =====================================================================================
 *
 * PROBLEM
 *   For every cell containing 0, set its ENTIRE row and column to 0, in place.
 *     Input : [[1, 2, 3],        Output: [[1, 0, 3],
 *              [4, 0, 6]]                 [0, 0, 0]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "In place?" (Yes.)
 *    - "Value range — is there a value that can never appear?" (Needed for the
 *      sentinel brute force.)
 *
 * 2. THE TRAP to mention immediately:
 *    "If I zero a row/column the moment I find a 0, the new zeros look like original
 *     zeros and will wrongly spread further. So I must separate RECORDING which
 *     rows/columns to zero from APPLYING the changes."
 *
 * 3. Progression:
 *    "Brute: mark affected cells with a sentinel, O(mn(m+n)). Better: record zero rows
 *     and columns in two boolean arrays, O(mn) time and O(m+n) space. Optimal: store
 *     those two arrays inside the matrix's own first row and first column, with one
 *     extra variable, giving O(1) space."
 *
 * 4. KEY INSIGHT (optimal):
 *    "Row 0 can act as the column-marker array and column 0 as the row-marker array.
 *     mat[0][0] can't mark both row 0 and column 0, so I keep a separate col0 flag,
 *     and I apply the markers in the right order: inner cells first, row 0 and
 *     column 0 last."
 *
 * 5. Approaches at a glance:
 *    | Approach                     | Time            | Space  |
 *    |------------------------------|-----------------|--------|
 *    | Sentinel marking             | O(m*n*(m+n))    | O(1)   |
 *    | Row/col marker arrays        | O(m*n)          | O(m+n) |
 *    | Markers inside the matrix    | O(m*n)          | O(1)   |
 * =====================================================================================
 */
public class P110_SetMatrixZeroes {

    // =================================================================================
    // * APPROACH 1 — BRUTE: mark with a sentinel, then convert
    // =================================================================================
    // ? INTUITION
    // ?   For each ORIGINAL zero, mark every non-zero cell of its row and column with a
    // ?   special value (e.g. MIN_VALUE, assuming it never appears in input). Marked cells
    // ?   are not 0, so they don't trigger more spreading. At the end turn marks into 0.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A naive fix for the spreading problem is to use a temporary marker. When I find
    // ?    a 0, I mark the non-zero cells of its row and column with a sentinel value
    // ?    instead of 0. Original zeros stay zeros, so only they trigger marking. In a
    // ?    final pass I convert all sentinels to 0. It's O(m*n*(m+n)) time and relies on
    // ?    a value that never appears, which is fragile. Let me remove both issues."
    //
    // * DRY RUN ([[1,2,3],[4,0,6]], X = sentinel)
    //   zero at (1,1): row 1 -> [X,0,X]; column 1 -> mat[0][1] = X
    //   matrix: [[1,X,3],[X,0,X]] -> convert X -> [[1,0,3],[0,0,0]]
    //
    // * COMPLEXITY: Time O(m*n*(m+n)), Space O(1).
    // =================================================================================
    static void setZeroesBrute(int[][] mat) {
        int m = mat.length, n = mat[0].length;
        final int MARK = Integer.MIN_VALUE;          // assumed never to appear in input
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (mat[i][j] == 0) {                // an ORIGINAL zero
                    for (int c = 0; c < n; c++) if (mat[i][c] != 0) mat[i][c] = MARK; // mark row
                    for (int r = 0; r < m; r++) if (mat[r][j] != 0) mat[r][j] = MARK; // mark column
                }
            }
        }
        for (int[] row : mat) {
            for (int j = 0; j < n; j++) if (row[j] == MARK) row[j] = 0;  // apply marks
        }
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: separate row[] and col[] marker arrays
    // =================================================================================
    // ? INTUITION
    // ?   A cell must become 0 iff its row contains a zero OR its column contains a zero.
    // ?   So I only need two facts: which rows have a zero, which columns have a zero.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Really I only need to know which rows and which columns contain a zero. In the
    // ?    first pass I record that in a boolean array of size m for rows and size n for
    // ?    columns. In the second pass, a cell becomes zero if its row or its column is
    // ?    marked. That's O(m*n) time and O(m+n) space. The follow-up is to do it in
    // ?    constant space."
    //
    // * DRY RUN ([[1,2,3],[4,0,6]])
    //   pass 1: row = [F, T], col = [F, T, F]
    //   pass 2: (0,1) col T -> 0; row 1 all -> 0  => [[1,0,3],[0,0,0]]
    //
    // * COMPLEXITY: Time O(2*m*n) = O(m*n), Space O(m + n).
    // =================================================================================
    static void setZeroesMarkers(int[][] mat) {
        int m = mat.length, n = mat[0].length;
        boolean[] row = new boolean[m], col = new boolean[n];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (mat[i][j] == 0) {
                    row[i] = true;                   // row i must be zeroed
                    col[j] = true;                   // column j must be zeroed
                }
            }
        }
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (row[i] || col[j]) mat[i][j] = 0; // apply
            }
        }
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: use the first row/column as the marker arrays
    // =================================================================================
    // ? INTUITION
    // ?   Put the col[] array inside row 0 and the row[] array inside column 0.
    // ?   Conflict: mat[0][0] would mark both "row 0" and "column 0". Resolve it by
    // ?   letting mat[0][0] mean "row 0" and using a separate variable col0 for column 0.
    //
    //   ORDER OF APPLYING (the subtle part):
    //     a. Fill the inner block (i>=1, j>=1) from the markers. The markers are still
    //        intact because we haven't touched row 0 / column 0 yet.
    //     b. Then row 0, using mat[0][0].
    //     c. Then column 0, using col0.
    //   Doing (c) before (b) could set mat[0][0] = 0 and wrongly zero row 0.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To get O(1) space I reuse the matrix itself: the first row stores the column
    // ?    markers and the first column stores the row markers. The cell mat[0][0] is
    // ?    shared, so I let it represent row 0 and keep an extra variable col0 for column
    // ?    0. In the first pass, for every zero at (i, j) I set mat[i][0] = 0, and either
    // ?    mat[0][j] = 0 or col0 = 0 if j is 0. In the second pass I zero every inner cell
    // ?    whose row marker or column marker is 0. Finally I handle the first row using
    // ?    mat[0][0], and then the first column using col0. That order matters so I don't
    // ?    overwrite markers I still need. O(m*n) time and O(1) space."
    //
    // * DRY RUN ([[0,1,2,0],[3,4,5,2],[1,3,1,5]])
    //   pass 1 (marking):
    //     (0,0)=0 -> mat[0][0]=0, j==0 -> col0=0
    //     (0,3)=0 -> mat[0][0]=0, mat[0][3]=0
    //     markers: row0 marker mat[0][0]=0, col markers row0 = [0,1,2,0], col0=0
    //   pass 2 (inner cells i,j >= 1):
    //     column 3 marked -> (1,3)=0, (2,3)=0; rows 1,2 unmarked (mat[1][0]=3, mat[2][0]=1)
    //   row 0: mat[0][0]==0 -> whole row 0 -> [0,0,0,0]
    //   col 0: col0==0 -> whole column 0 -> 0
    //   Result: [[0,0,0,0],[0,4,5,0],[0,3,1,0]]
    //
    // * COMPLEXITY
    //   Time : O(2*m*n) = O(m*n).
    //   Space: O(1) — only the col0 variable.
    //
    // ! EDGE CASES: zero in the first row/column; single row; single column; no zeros.
    // =================================================================================
    static void setZeroes(int[][] mat) {
        int m = mat.length, n = mat[0].length;
        int col0 = 1;                                // marker for column 0 (mat[0][0] marks row 0)
        // Pass 1: record markers
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (mat[i][j] == 0) {
                    mat[i][0] = 0;                   // mark row i
                    if (j == 0) col0 = 0;            // mark column 0 via the extra variable
                    else mat[0][j] = 0;              // mark column j inside row 0
                }
            }
        }
        // Pass 2: inner block first (markers in row 0 / col 0 still intact)
        for (int i = 1; i < m; i++) {
            for (int j = 1; j < n; j++) {
                if (mat[i][0] == 0 || mat[0][j] == 0) mat[i][j] = 0;
            }
        }
        // Then row 0 (depends on mat[0][0])
        if (mat[0][0] == 0) {
            for (int j = 0; j < n; j++) mat[0][j] = 0;
        }
        // Then column 0 (depends on col0)
        if (col0 == 0) {
            for (int i = 0; i < m; i++) mat[i][0] = 0;
        }
    }

    public static void main(String[] args) {
        int[][] a = {{1, 2, 3}, {4, 0, 6}};
        int[][] b = {{1, 2, 3}, {4, 0, 6}};
        int[][] c = {{0, 1, 2, 0}, {3, 4, 5, 2}, {1, 3, 1, 5}};
        setZeroesBrute(a);
        setZeroesMarkers(b);
        setZeroes(c);
        System.out.println("Sentinel: " + Arrays.deepToString(a)); // [[1,0,3],[0,0,0]]
        System.out.println("Markers : " + Arrays.deepToString(b)); // [[1,0,3],[0,0,0]]
        System.out.println("O(1)    : " + Arrays.deepToString(c)); // [[0,0,0,0],[0,4,5,0],[0,3,1,0]]
    }
}
