package a2z.m05_binarysearch.twod;

import java.util.Arrays;

/**
 * =====================================================================================
 * #161 Find Peak Element - II
 * https://takeuforward.org/practice/dsa/find-peak-element-ii
 * =====================================================================================
 *
 * PROBLEM
 *   In a matrix with no two equal adjacent cells, return [i, j] of ANY cell strictly
 *   greater than its 4 neighbours (outside cells count as -1).
 *     Input : [[1, 4], [3, 2]]  ->  Output: [0, 1]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Check every cell, O(n*m). The global maximum is always a peak, O(n*m)
 *    too. Optimal: binary search on COLUMNS: O(n log m)."
 * 2. KEY INSIGHT (column binary search):
 *    "Pick the middle column and find its MAXIMUM element, at row r. That cell already
 *     beats its up and down neighbours, since it's the column max. Compare it with its
 *     left and right neighbours:
 *       - bigger than both  -> it's a peak.
 *       - left is bigger    -> a peak exists in the left half (same 1D-peak argument:
 *                              climbing toward bigger values must end at a peak).
 *       - right is bigger   -> go right."
 * 3. Approaches at a glance:
 *    | Approach                    | Time        | Space |
 *    |-----------------------------|-------------|-------|
 *    | Check every cell            | O(n*m)      | O(1)  |
 *    | Global maximum              | O(n*m)      | O(1)  |
 *    | Binary search on columns    | O(n log m)  | O(1)  |
 * =====================================================================================
 */
public class P161_FindPeakElementII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: check every cell against its 4 neighbours
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For every cell, compare with up/down/left/right: O(n*m)."
    //
    // * DRY RUN (mat = [[1, 4], [3, 2]]; cells outside the matrix count as -1)
    //    cell   | v | up | down | left | right | strictly greater than all four ?
    //    (0, 0) | 1 | -1 |  3   |  -1  |   4   | no (3 and 4 are bigger)
    //    (0, 1) | 4 | -1 |  2   |   1  |  -1   | YES -> return [0, 1]
    //   Only two cells were examined here, but the scan is O(n*m) in general: a peak
    //   can sit in the last cell it reaches.
    //
    // * COMPLEXITY: Time O(n*m), Space O(1).
    // =================================================================================
    static int[] peakBrute(int[][] mat) {
        int n = mat.length, m = mat[0].length;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                int v = mat[i][j];
                if (v > get(mat, i - 1, j) && v > get(mat, i + 1, j)
                        && v > get(mat, i, j - 1) && v > get(mat, i, j + 1)) {
                    return new int[]{i, j};
                }
            }
        }
        return new int[]{-1, -1};
    }

    private static int get(int[][] mat, int i, int j) {
        if (i < 0 || j < 0 || i >= mat.length || j >= mat[0].length) return -1;  // outside = -1
        return mat[i][j];
    }

    // =================================================================================
    // * APPROACH 2 — Global maximum is always a peak
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The largest element in the whole matrix is bigger than all its neighbours, so
    // ?    it's a peak. Finding it is O(n*m), simpler but no faster."
    //
    // * DRY RUN (mat = [[1, 4], [3, 2]])
    //    cell   | mat[i][j] | > mat[bi][bj] ? | best so far
    //    (0, 0) |     1     | start           | (0, 0) = 1
    //    (0, 1) |     4     | 4 > 1 -> yes    | (0, 1) = 4
    //    (1, 0) |     3     | 3 > 4 -> no     | (0, 1) = 4
    //    (1, 1) |     2     | 2 > 4 -> no     | (0, 1) = 4
    //   -> [0, 1]. The global maximum cannot have a bigger neighbour, by definition of
    //   maximum, so it is always a valid peak — but finding it costs a full sweep, the
    //   same O(n*m) as approach 1, which is why neither is the answer to give.
    //
    // * COMPLEXITY: Time O(n*m), Space O(1).
    // =================================================================================
    static int[] peakGlobalMax(int[][] mat) {
        int bi = 0, bj = 0;
        for (int i = 0; i < mat.length; i++)
            for (int j = 0; j < mat[0].length; j++)
                if (mat[i][j] > mat[bi][bj]) { bi = i; bj = j; }
        return new int[]{bi, bj};
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: binary search on columns
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I binary search over columns. For the middle column I find the row of its
    // ?    maximum element in O(n). That cell beats its vertical neighbours. Then I compare
    // ?    it with the left and right neighbours. If it beats both, it's a peak. If the
    // ?    left neighbour is larger, I search the left half of the columns; if the right is
    // ?    larger, the right half. As in the 1D peak problem, moving toward a larger
    // ?    neighbour always leads to a peak. log m iterations, O(n) each: O(n log m)."
    //
    // * DRY RUN (mat = [[1, 4], [3, 2]])
    //   low=0 high=1 mid=0 : column 0 = [1, 3] -> max at row 1 (3)
    //     left = -1, right = mat[1][1] = 2 -> 3 > both -> peak [1, 0]
    //   ([1, 0] is a valid peak: 3 > 1 above, 3 > 2 right. The example's [0, 1] is another
    //    valid peak; ANY peak is accepted.)
    //
    // * COMPLEXITY: Time O(n log m), Space O(1).
    // =================================================================================
    static int[] peak(int[][] mat) {
        int n = mat.length, m = mat[0].length;
        int low = 0, high = m - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int row = 0;
            for (int i = 1; i < n; i++) if (mat[i][mid] > mat[row][mid]) row = i;  // column max
            int left = mid - 1 >= 0 ? mat[row][mid - 1] : -1;
            int right = mid + 1 < m ? mat[row][mid + 1] : -1;
            int v = mat[row][mid];
            if (v > left && v > right) return new int[]{row, mid};  // beats all 4 neighbours
            if (left > v) high = mid - 1;            // climb left
            else low = mid + 1;                      // climb right
        }
        return new int[]{-1, -1};
    }

    public static void main(String[] args) {
        int[][] mat = {{1, 4}, {3, 2}};
        System.out.println("Brute     : " + Arrays.toString(peakBrute(mat)));      // [0, 1]
        System.out.println("Global max: " + Arrays.toString(peakGlobalMax(mat)));  // [0, 1]
        System.out.println("Binary    : " + Arrays.toString(peak(mat)));           // [1, 0] (also a peak)
        int[][] mat2 = {{10, 20, 15}, {21, 30, 14}, {7, 16, 32}};
        System.out.println("Binary #2 : " + Arrays.toString(peak(mat2)));          // [1, 1]
    }
}
