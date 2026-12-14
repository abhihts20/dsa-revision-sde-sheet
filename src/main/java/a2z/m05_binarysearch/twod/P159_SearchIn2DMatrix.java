package a2z.m05_binarysearch.twod;

/**
 * =====================================================================================
 * #159 Search in a 2D Matrix
 * https://takeuforward.org/practice/dsa/search-in-a-2d-matrix
 * =====================================================================================
 *
 * PROBLEM
 *   Each row is sorted, and each row's first value is greater than the previous row's
 *   last value. Return true if target exists.
 *     Input : [[1, 3, 5], [7, 9, 11]], target = 9  ->  Output: true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "Reading row by row, the matrix is ONE sorted array of length n*m.
 *    Binary search on virtual indices 0..n*m-1 with row = idx / m, col = idx % m."
 * 2. Progression: "Brute O(n*m). Better: find the candidate row (target between its first
 *    and last), then binary search it: O(n + log m). Optimal: flatten virtually,
 *    O(log(n*m))."
 * 3. Approaches at a glance:
 *    | Approach                      | Time          | Space |
 *    |-------------------------------|---------------|-------|
 *    | Scan all                      | O(n*m)        | O(1)  |
 *    | Pick row + binary search      | O(n + log m)  | O(1)  |
 *    | Virtual 1D binary search      | O(log(n*m))   | O(1)  |
 * =====================================================================================
 */
public class P159_SearchIn2DMatrix {

    // =================================================================================
    // * APPROACH 1 — BRUTE: scan every cell
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Check every cell: O(n*m). It ignores all the ordering."
    //
    // * DRY RUN (mat = [[1, 3, 5], [7, 9, 11]], target = 9)
    //    cell    | value | action
    //    (0, 0)  |   1   | != 9 -> keep scanning
    //    (0, 1)  |   3   | != 9 -> keep scanning
    //    (0, 2)  |   5   | != 9 -> keep scanning
    //    (1, 0)  |   7   | != 9 -> keep scanning
    //    (1, 1)  |   9   | match -> return true
    //   Five of the six cells were read. Treating the matrix as one flat sorted array
    //   of length n*m reaches the same cell in 3 steps instead.
    //
    // * COMPLEXITY: Time O(n*m), Space O(1).
    // =================================================================================
    static boolean searchBrute(int[][] mat, int target) {
        for (int[] row : mat) for (int v : row) if (v == target) return true;
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: find the only possible row, binary search inside it
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since rows don't overlap, the target can only be in the row where first <=
    // ?    target <= last. I find that row by scanning the rows, O(n), then binary search
    // ?    it, O(log m)."
    //
    // * DRY RUN (target 9): row0 [1..5] no ; row1 [7..11] yes -> binary search -> found
    // * COMPLEXITY: Time O(n + log m), Space O(1).
    // =================================================================================
    static boolean searchRowThenBinary(int[][] mat, int target) {
        for (int[] row : mat) {
            if (row[0] <= target && target <= row[row.length - 1]) {
                int lo = 0, hi = row.length - 1;
                while (lo <= hi) {
                    int mid = lo + (hi - lo) / 2;
                    if (row[mid] == target) return true;
                    if (row[mid] < target) lo = mid + 1; else hi = mid - 1;
                }
                return false;                        // the only candidate row didn't have it
            }
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: binary search over the virtual flattened array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Because each row continues where the previous one ended, the matrix read row by
    // ?    row is a sorted array of n*m elements. I binary search indices 0 to n*m - 1 and
    // ?    convert each mid to a cell: row = mid / m, column = mid % m. O(log(n*m)) time,
    // ?    O(1) space, with no actual flattening."
    //
    // * DRY RUN (mat = [[1,3,5],[7,9,11]], m = 3, target = 9)
    //   low high mid | cell (mid/3, mid%3) | value | action
    //    0    5   2  |   (0, 2)            |   5   | low = 3
    //    3    5   4  |   (1, 1)            |   9   | found -> true
    //
    // * COMPLEXITY: Time O(log(n*m)), Space O(1).
    // =================================================================================
    static boolean search(int[][] mat, int target) {
        int n = mat.length;
        if (n == 0) return false;
        int m = mat[0].length;
        int low = 0, high = n * m - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int val = mat[mid / m][mid % m];         // virtual index -> (row, col)
            if (val == target) return true;
            if (val < target) low = mid + 1;
            else high = mid - 1;
        }
        return false;
    }

    public static void main(String[] args) {
        int[][] mat = {{1, 3, 5}, {7, 9, 11}};
        System.out.println("Brute  : " + searchBrute(mat, 9));                         // true
        System.out.println("Row+BS : " + searchRowThenBinary(mat, 9));                 // true
        System.out.println("Virtual: " + search(mat, 9) + " " + search(mat, 6));       // true false
    }
}
