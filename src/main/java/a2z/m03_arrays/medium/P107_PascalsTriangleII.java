package a2z.m03_arrays.medium;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #107 Pascal's Triangle II  (an entire row)
 * https://takeuforward.org/practice/dsa/pascals-triangle-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Return all values of row r (1-based).
 *     Input : r = 5
 *     Output: [1, 4, 6, 4, 1]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "1-based row index?" "Range of r (overflow)?"
 *
 * 2. Progression:
 *    "Brute: compute every element with its own nCr, O(r^2). Better: update one array
 *     in place row by row, still O(r^2). Optimal: each element can be derived from
 *     the previous one in O(1) using C(n,k) = C(n,k-1) * (n-k+1) / k, which gives O(r)."
 *
 * 3. KEY INSIGHT:
 *    "Neighbouring binomial coefficients differ by a simple ratio:
 *     C(n, k) / C(n, k-1) = (n - k + 1) / k."
 *
 * 4. Approaches at a glance:
 *    | Approach                      | Time   | Space |
 *    |-------------------------------|--------|-------|
 *    | nCr per element               | O(r^2) | O(1)  |
 *    | In-place row DP               | O(r^2) | O(r)  |
 *    | Ratio from previous element   | O(r)   | O(1)  |
 * =====================================================================================
 */
public class P107_PascalsTriangleII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: independent nCr for every column
    // =================================================================================
    // ? INTUITION
    // ?   Row r contains C(r-1, 0), C(r-1, 1), ..., C(r-1, r-1). Compute each separately.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I know entry c of row r is C(r-1, c). I can compute each of the r entries with
    // ?    the O(c) multiplicative formula, which is O(r^2) total. But consecutive entries
    // ?    share almost all of their computation, so I'm redoing work."
    //
    // * DRY RUN (r=5, n=4): C(4,0)=1, C(4,1)=4, C(4,2)=6, C(4,3)=4, C(4,4)=1
    //
    // * COMPLEXITY: Time O(r^2), Space O(1) extra.
    // =================================================================================
    static List<Long> rowBrute(int r) {
        List<Long> res = new ArrayList<>();
        for (int c = 0; c < r; c++) res.add(nCr(r - 1, c));  // each entry from scratch
        return res;
    }

    private static long nCr(int n, int k) {
        long res = 1;
        for (int i = 0; i < k; i++) res = res * (n - i) / (i + 1);
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: in-place DP on a single array (right-to-left update)
    // =================================================================================
    // ? INTUITION
    // ?   Turn row i-1 into row i inside the same array using row[j] += row[j-1].
    // ?   Updating from RIGHT to LEFT means row[j-1] still holds the old (previous-row)
    // ?   value when it's read. Left-to-right would read already-updated values.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Instead of a 2D triangle I'll keep one array of size r. To advance a row,
    // ?    every inner cell becomes itself plus its left neighbour. I iterate from right
    // ?    to left so the left neighbour I read is still from the previous row. This is
    // ?    O(r^2) time and O(r) space. It's the classic DP, but there's an O(r) formula."
    //
    // * DRY RUN (r=5)  array of size 5, starting [1,0,0,0,0]
    //   i=1: j=1: 0+1           -> [1,1,0,0,0]
    //   i=2: j=2: 0+1, j=1: 1+1 -> [1,2,1,0,0]
    //   i=3:                    -> [1,3,3,1,0]
    //   i=4:                    -> [1,4,6,4,1]
    //
    // * COMPLEXITY: Time O(r^2), Space O(r).
    // =================================================================================
    static List<Long> rowDp(int r) {
        long[] row = new long[r];
        row[0] = 1;                                 // row 1 = [1]
        for (int i = 1; i < r; i++) {               // build rows 2..r in place
            for (int j = i; j >= 1; j--) {          // right-to-left keeps old values readable
                row[j] += row[j - 1];               // new = old[j] + old[j-1]
            }
        }
        List<Long> res = new ArrayList<>();
        for (long v : row) res.add(v);
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: derive each element from the previous one
    // =================================================================================
    // ? INTUITION
    // ?   C(n, k) = C(n, k-1) * (n - k + 1) / k.
    // ?   Start at 1 and walk across the row multiplying by the next numerator
    // ?   (n, n-1, ...) and dividing by the next denominator (1, 2, ...).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Looking at the multiplicative nCr formula, C(n, k) is just C(n, k-1) times one
    // ?    extra numerator term (n-k+1) divided by one extra denominator term k. So I
    // ?    start with 1 and get each next element from the previous one in O(1). The whole
    // ?    row is O(r) time and O(1) extra space. The division is exact because each
    // ?    intermediate value is a binomial coefficient."
    //
    // * DRY RUN  (r=5 -> n=4)
    //   k | val * (n-k+1) / k   | val
    //   0 | start               | 1
    //   1 | 1 * 4 / 1           | 4
    //   2 | 4 * 3 / 2           | 6
    //   3 | 6 * 2 / 3           | 4
    //   4 | 4 * 1 / 4           | 1
    //
    // * COMPLEXITY
    //   Time : O(r).
    //   Space: O(1) extra (output not counted).
    //
    // ! EDGE CASES
    // !   - r = 1 -> [1].
    // !   - Overflow: val * (n-k+1) can overflow before dividing for very large rows.
    // =================================================================================
    static List<Long> row(int r) {
        List<Long> res = new ArrayList<>();
        int n = r - 1;                              // row r has entries C(r-1, k)
        long val = 1;                               // C(n, 0)
        res.add(val);
        for (int k = 1; k <= n; k++) {
            val = val * (n - k + 1) / k;            // C(n, k) from C(n, k-1)
            res.add(val);
        }
        return res;
    }

    public static void main(String[] args) {
        System.out.println("nCr each : " + rowBrute(5));  // [1, 4, 6, 4, 1]
        System.out.println("Row DP   : " + rowDp(5));     // [1, 4, 6, 4, 1]
        System.out.println("Ratio    : " + row(5));       // [1, 4, 6, 4, 1]
    }
}
