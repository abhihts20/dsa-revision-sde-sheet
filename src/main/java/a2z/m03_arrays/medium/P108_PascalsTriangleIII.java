package a2z.m03_arrays.medium;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #108 Pascal's Triangle III  (first n rows)
 * https://takeuforward.org/practice/dsa/pascals-triangle-iii
 * =====================================================================================
 *
 * PROBLEM
 *   Return the first n rows of Pascal's triangle.
 *     Input : n = 3
 *     Output: [[1], [1, 1], [1, 2, 1]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "n = 0 -> empty list?" "Overflow range?"
 *
 * 2. Progression:
 *    "The output itself has n(n+1)/2 numbers, so O(n^2) is a lower bound. Brute
 *     force computes every entry with nCr, which is O(n^3). Two O(n^2) methods: build
 *     each row from the previous row (sum of two above), or generate each row
 *     independently with the O(row) ratio formula."
 *
 * 3. KEY INSIGHT:
 *    "Output size is Θ(n^2), so any O(n^2) method is optimal. Don't over-optimise."
 *
 * 4. Approaches at a glance:
 *    | Approach                    | Time   | Space (extra) |
 *    |-----------------------------|--------|---------------|
 *    | nCr for every cell          | O(n^3) | O(1)          |
 *    | DP from previous row        | O(n^2) | O(1)          |
 *    | Ratio formula per row       | O(n^2) | O(1)          |
 * =====================================================================================
 */
public class P108_PascalsTriangleIII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: compute every cell with nCr
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each cell (r, c), 0-based, is C(r, c). I could compute each with the O(c)
    // ?    multiplicative formula. That's O(n^3) overall because I ignore that cells in
    // ?    the same row are related."
    //
    // * COMPLEXITY: Time O(n^3), Space O(1) extra.
    // =================================================================================
    static List<List<Long>> generateBrute(int n) {
        List<List<Long>> res = new ArrayList<>();
        for (int r = 0; r < n; r++) {
            List<Long> row = new ArrayList<>();
            for (int c = 0; c <= r; c++) {
                long v = 1;
                for (int i = 0; i < c; i++) v = v * (r - i) / (i + 1);  // C(r, c) from scratch
                row.add(v);
            }
            res.add(row);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL #1: build each row from the previous row (DP)
    // =================================================================================
    // ? INTUITION
    // ?   Definition of the triangle: edges are 1, every inner cell is the sum of the
    // ?   two cells diagonally above it: row[r][c] = row[r-1][c-1] + row[r-1][c].
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since I need to output all rows anyway, I'll build them in order. Row r has
    // ?    r+1 cells. The first and last are 1, and every middle cell is the sum of the
    // ?    two cells above it in the previous row, which I've already built. Each cell
    // ?    is O(1), so the total is O(n^2), which matches the output size and is optimal."
    //
    // * DRY RUN (n = 4)
    //   r=0: [1]
    //   r=1: [1, 1]
    //   r=2: [1, 1+1=2, 1]
    //   r=3: [1, 1+2=3, 2+1=3, 1]
    //
    // * COMPLEXITY: Time O(n^2), Space O(1) extra (output is O(n^2)).
    // =================================================================================
    static List<List<Long>> generateDp(int n) {
        List<List<Long>> res = new ArrayList<>();
        for (int r = 0; r < n; r++) {
            List<Long> row = new ArrayList<>();
            for (int c = 0; c <= r; c++) {
                if (c == 0 || c == r) {
                    row.add(1L);                                    // edges
                } else {
                    List<Long> prev = res.get(r - 1);
                    row.add(prev.get(c - 1) + prev.get(c));         // two cells above
                }
            }
            res.add(row);
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL #2 (Striver): each row with the ratio formula
    // =================================================================================
    // ? INTUITION
    // ?   Reuse Pascal II's O(r) row generator: C(r, k) = C(r, k-1) * (r-k+1) / k.
    // ?   Rows are independent, so they could even be generated in parallel or on demand.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Alternatively, I can generate each row independently. Starting from 1, each
    // ?    next element equals the previous one times (r-k+1)/k. Row r takes O(r), so the
    // ?    total is O(n^2), the same as the DP but without depending on the previous row."
    //
    // * COMPLEXITY: Time O(n^2), Space O(1) extra.
    // =================================================================================
    static List<List<Long>> generate(int n) {
        List<List<Long>> res = new ArrayList<>();
        for (int r = 0; r < n; r++) {
            List<Long> row = new ArrayList<>();
            long v = 1;                                             // C(r, 0)
            row.add(v);
            for (int k = 1; k <= r; k++) {
                v = v * (r - k + 1) / k;                            // C(r, k) from C(r, k-1)
                row.add(v);
            }
            res.add(row);
        }
        return res;
    }

    public static void main(String[] args) {
        System.out.println("Brute : " + generateBrute(5));
        System.out.println("DP    : " + generateDp(5));
        System.out.println("Ratio : " + generate(5));
    }
}
