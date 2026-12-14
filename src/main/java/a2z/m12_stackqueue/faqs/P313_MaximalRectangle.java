package a2z.m12_stackqueue.faqs;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #313 Maximum Rectangles (Maximal Rectangle in a binary matrix)
 * https://takeuforward.org/practice/dsa/maximum-rectangles
 * =====================================================================================
 *
 * PROBLEM
 *   Area of the largest rectangle containing only 1s in a binary matrix.
 *     [[0, 1, 1],
 *      [1, 1, 1],
 *      [0, 1, 1]]  ->  6   (columns 1-2, all three rows)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "Treat each row as the BASE of a histogram. heights[j] = number of
 *    consecutive 1s ending at this row in column j (reset to 0 on a 0). The largest
 *    rectangle with its bottom on this row is the Largest Rectangle in Histogram (#312).
 *    Take the max over all rows."
 * 2. Progression: "Brute: every pair of corners and check all ones, O((nm)^3) or
 *    O(n^2 m^2) with prefix sums. Histogram per row: O(n * m)."
 * 3. Approaches at a glance:
 *    | Approach                          | Time         | Space |
 *    |-----------------------------------|--------------|-------|
 *    | All rectangles via 2D prefix sum  | O(n^2 m^2)   | O(nm) |
 *    | Row histograms + stack            | O(n * m)     | O(m)  |
 * =====================================================================================
 */
public class P313_MaximalRectangle {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every rectangle, checked with a 2D prefix sum
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With a 2D prefix sum I can get the number of ones in any rectangle in O(1). Then I
    // ?    try every top-left and bottom-right corner; a rectangle is all ones if its sum
    // ?    equals its area. O(n^2 m^2)."
    //
    // * DRY RUN (mat = [[0, 1, 1], [1, 1, 1], [0, 1, 1]])
    //   First the 2D prefix table, padded by one row and column so no bounds check is
    //   needed: ps[i+1][j+1] = mat[i][j] + ps[i][j+1] + ps[i+1][j] - ps[i][j]. The
    //   subtraction removes the top-left block that the two neighbours both counted.
    //     ps = [0, 0, 0, 0]
    //          [0, 0, 1, 2]
    //          [0, 1, 3, 5]
    //          [0, 1, 4, 7]
    //   So the whole matrix holds ps[3][3] = 7 ones.
    //   Then every rectangle (r1, c1)..(r2, c2) is tested — a rectangle is all-ones
    //   exactly when its count of ones equals its area:
    //    rectangle        | area | ones (from ps)        | all ones ?
    //    (0,0)..(0,0)     |  1   | 0                     | no
    //    (0,1)..(0,2)     |  2   | 2                     | yes -> best 2
    //    (0,1)..(2,2)     |  6   | 7 - 1 - 0 + 0 = 6     | yes -> best 6
    //    (0,0)..(2,2)     |  9   | 7                     | no (two zeros)
    //   -> 6, the 3x2 block of columns 1-2.
    //   Each count is O(1) thanks to the table, but there are O(n^2 * m^2) rectangles
    //   to enumerate — 81 here. Treating each row as a histogram base reduces the whole
    //   thing to n runs of the largest-rectangle stack.
    //
    // * COMPLEXITY: Time O(n^2 * m^2), Space O(n * m).
    // =================================================================================
    static int maximalBrute(int[][] mat) {
        int n = mat.length, m = mat[0].length;
        int[][] ps = new int[n + 1][m + 1];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                ps[i + 1][j + 1] = mat[i][j] + ps[i][j + 1] + ps[i + 1][j] - ps[i][j];
        int best = 0;
        for (int r1 = 0; r1 < n; r1++)
            for (int c1 = 0; c1 < m; c1++)
                for (int r2 = r1; r2 < n; r2++)
                    for (int c2 = c1; c2 < m; c2++) {
                        int area = (r2 - r1 + 1) * (c2 - c1 + 1);
                        int ones = ps[r2 + 1][c2 + 1] - ps[r1][c2 + 1] - ps[r2 + 1][c1] + ps[r1][c1];
                        if (ones == area) best = Math.max(best, area);
                    }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: histogram per row + largest rectangle in histogram
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I maintain a heights array over the columns. For each row, heights[j] becomes
    // ?    heights[j] + 1 if the cell is 1, or 0 if it's 0, so it's the height of a bar of
    // ?    ones standing on this row. Any all-ones rectangle has some bottom row, and on that
    // ?    row it's a rectangle in this histogram. So I run the O(m) stack-based largest
    // ?    rectangle on each row's histogram and take the best. O(n * m) time, O(m) space."
    //
    // * DRY RUN ([[0,1,1],[1,1,1],[0,1,1]])
    //   row 0: heights [0,1,1] -> best 2
    //   row 1: heights [1,2,2] -> best 4 (height 2 x width 2) ; also 1 x 3 = 3
    //   row 2: heights [0,3,3] -> best 6 (height 3 x width 2)
    //   answer 6
    //
    // * COMPLEXITY: Time O(n * m), Space O(m).
    // =================================================================================
    static int maximalRectangle(int[][] mat) {
        int m = mat[0].length, best = 0;
        int[] heights = new int[m];
        for (int[] row : mat) {
            for (int j = 0; j < m; j++) heights[j] = row[j] == 1 ? heights[j] + 1 : 0;
            best = Math.max(best, largestInHistogram(heights));
        }
        return best;
    }

    private static int largestInHistogram(int[] h) {
        Deque<Integer> st = new ArrayDeque<>();
        int best = 0, n = h.length;
        for (int i = 0; i <= n; i++) {
            int cur = i == n ? 0 : h[i];
            while (!st.isEmpty() && h[st.peek()] > cur) {
                int height = h[st.pop()];
                int left = st.isEmpty() ? -1 : st.peek();
                best = Math.max(best, height * (i - left - 1));
            }
            st.push(i);
        }
        return best;
    }

    public static void main(String[] args) {
        int[][] mat = {{0, 1, 1}, {1, 1, 1}, {0, 1, 1}};
        int[][] mat2 = {{1, 0, 1, 0, 0}, {1, 0, 1, 1, 1}, {1, 1, 1, 1, 1}, {1, 0, 0, 1, 0}};
        System.out.println(maximalBrute(mat) + " " + maximalRectangle(mat));     // 6 6
        System.out.println(maximalBrute(mat2) + " " + maximalRectangle(mat2));   // 6 6
    }
}
