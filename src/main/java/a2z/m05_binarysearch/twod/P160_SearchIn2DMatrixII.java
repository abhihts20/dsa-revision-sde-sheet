package a2z.m05_binarysearch.twod;

/**
 * =====================================================================================
 * #160 Search in 2D matrix - II
 * https://takeuforward.org/practice/dsa/search-in-2d-matrix-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Rows are sorted left->right and columns sorted top->bottom (rows may overlap in
 *   value). Return true if target exists.
 *     Input : [[1, 4, 7], [2, 5, 8], [3, 6, 9]], target = 10  ->  Output: false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Why #159's trick fails: "Rows overlap (row 2 can start below row 1's end), so the
 *    matrix is NOT one sorted sequence."
 * 2. Progression: "Brute O(n*m). Binary search every row O(n log m). Optimal staircase
 *    from the top-right (or bottom-left): O(n + m)."
 * 3. KEY INSIGHT (staircase): "At the top-right corner, everything to the LEFT is
 *    smaller and everything BELOW is larger. Each comparison eliminates an entire row or
 *    column, like a BST rooted at that corner."
 * 4. Approaches at a glance:
 *    | Approach                   | Time        | Space |
 *    |----------------------------|-------------|-------|
 *    | Scan all                   | O(n*m)      | O(1)  |
 *    | Binary search each row     | O(n log m)  | O(1)  |
 *    | Staircase from top-right   | O(n + m)    | O(1)  |
 * =====================================================================================
 */
public class P160_SearchIn2DMatrixII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: scan every cell
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Check all cells: O(n*m)."
    //
    // * DRY RUN (mat = [[1, 4, 7], [2, 5, 8], [3, 6, 9]], target = 10)
    //   row 0: 1, 4, 7 -> no match
    //   row 1: 2, 5, 8 -> no match
    //   row 2: 3, 6, 9 -> no match
    //   -> false, after reading all 9 cells. A missing target is the worst case here:
    //   nothing lets the scan stop early, however sorted the rows and columns are.
    //
    // * COMPLEXITY: Time O(n*m), Space O(1).
    // =================================================================================
    static boolean searchBrute(int[][] mat, int target) {
        for (int[] row : mat) for (int v : row) if (v == target) return true;
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: binary search each row
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every row is sorted, so I binary search each row: O(n log m). It uses row order
    // ?    but ignores column order."
    //
    // * DRY RUN (mat = [[1, 4, 7], [2, 5, 8], [3, 6, 9]], target = 10)
    //   Each row is searched independently; in this matrix rows are sorted left to
    //   right, so binary search applies to each one.
    //    row       | lo hi mid | row[mid] | action
    //    [1, 4, 7] |  0  2  1  |    4     | 4 < 10 -> lo = 2
    //              |  2  2  2  |    7     | 7 < 10 -> lo = 3, range empty -> next row
    //    [2, 5, 8] |  0  2  1  |    5     | 5 < 10 -> lo = 2
    //              |  2  2  2  |    8     | 8 < 10 -> range empty -> next row
    //    [3, 6, 9] |  0  2  1  |    6     | 6 < 10 -> lo = 2
    //              |  2  2  2  |    9     | 9 < 10 -> range empty -> return false
    //   Six reads instead of nine. The staircase walk does it in at most n + m steps
    //   by using the column order too, which this approach throws away.
    //
    // * COMPLEXITY: Time O(n log m), Space O(1).
    // =================================================================================
    static boolean searchEachRow(int[][] mat, int target) {
        for (int[] row : mat) {
            int lo = 0, hi = row.length - 1;
            while (lo <= hi) {
                int mid = lo + (hi - lo) / 2;
                if (row[mid] == target) return true;
                if (row[mid] < target) lo = mid + 1; else hi = mid - 1;
            }
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: staircase search from the top-right corner
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I start at the top-right. If the value equals the target, done. If it's bigger
    // ?    than the target, the whole column below is even bigger, so I discard this column
    // ?    by moving left. If it's smaller, the whole row to the left is even smaller, so I
    // ?    discard this row by moving down. Each step removes a row or a column, so at most
    // ?    n + m steps."
    //
    // * DRY RUN (mat = [[1,4,7],[2,5,8],[3,6,9]], target = 5)
    //   (r,c) | val | action
    //   (0,2) |  7  | 7 > 5 -> c=1
    //   (0,1) |  4  | 4 < 5 -> r=1
    //   (1,1) |  5  | found -> true
    // * DRY RUN (target = 10): 7<10 r=1 ; 8<10 r=2 ; 9<10 r=3 -> out -> false
    //
    // * COMPLEXITY: Time O(n + m), Space O(1).
    // =================================================================================
    static boolean search(int[][] mat, int target) {
        if (mat.length == 0) return false;
        int r = 0, c = mat[0].length - 1;
        while (r < mat.length && c >= 0) {
            int v = mat[r][c];
            if (v == target) return true;
            if (v > target) c--;                     // column below is even larger -> drop it
            else r++;                                // row to the left is even smaller -> drop it
        }
        return false;
    }

    public static void main(String[] args) {
        int[][] mat = {{1, 4, 7}, {2, 5, 8}, {3, 6, 9}};
        System.out.println("Brute    : " + searchBrute(mat, 10));                     // false
        System.out.println("Each row : " + searchEachRow(mat, 5));                    // true
        System.out.println("Staircase: " + search(mat, 5) + " " + search(mat, 10));   // true false
    }
}
