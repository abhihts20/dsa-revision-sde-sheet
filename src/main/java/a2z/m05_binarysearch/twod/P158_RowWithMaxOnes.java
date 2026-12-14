package a2z.m05_binarysearch.twod;

/**
 * =====================================================================================
 * #158 Find row with maximum 1's
 * https://takeuforward.org/practice/dsa/find-row-with-maximum-1's
 * =====================================================================================
 *
 * PROBLEM
 *   In a binary matrix whose ROWS are sorted (0s then 1s), return the index of the row
 *   with the most 1s (smallest index on ties), or -1 if there are no 1s.
 *     Input : [[0, 0, 1],
 *              [0, 1, 1],
 *              [0, 0, 0]]   ->  Output: 1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    "Brute: count every row, O(n*m). Better: each row is sorted, so the count of 1s
 *     = m - lowerBound(row, 1), O(n log m). Optimal (staircase): start at the top-right
 *     and move left while seeing 1s, down otherwise, O(n + m)."
 * 2. KEY INSIGHT (staircase): "I only care whether a row beats the best so far. Keep a
 *    column pointer at the leftmost 1 found. A later row is better only if it has a 1
 *    further left, so the pointer only moves left and the row pointer only moves down."
 * 3. Approaches at a glance:
 *    | Approach                  | Time        | Space |
 *    |---------------------------|-------------|-------|
 *    | Count each row            | O(n*m)      | O(1)  |
 *    | Lower bound per row       | O(n log m)  | O(1)  |
 *    | Staircase from top-right  | O(n + m)    | O(1)  |
 * =====================================================================================
 */
public class P158_RowWithMaxOnes {

    // =================================================================================
    // * APPROACH 1 — BRUTE: count 1s in every row
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Count the ones in each row and keep the row with the strictly largest count, so
    // ?    ties keep the smaller index. O(n*m)."
    //
    // * DRY RUN (mat = [[0, 0, 1], [0, 1, 1], [0, 0, 0]])
    //    i | row       | cnt | cnt > best ?     | best | idx
    //    0 | [0, 0, 1] |  1  | 1 > 0 -> yes     |  1   |  0
    //    1 | [0, 1, 1] |  2  | 2 > 1 -> yes     |  2   |  1
    //    2 | [0, 0, 0] |  0  | 0 > 2 -> no      |  2   |  1
    //   -> 1. The comparison is strict, so a later row tying the best count leaves idx
    //   alone, which is what "smallest index on ties" asks for. An all-zero matrix
    //   never updates idx and returns the initial -1.
    //
    // * COMPLEXITY: Time O(n*m), Space O(1).
    // =================================================================================
    static int rowMaxOnesBrute(int[][] mat) {
        int best = 0, idx = -1;
        for (int i = 0; i < mat.length; i++) {
            int cnt = 0;
            for (int v : mat[i]) cnt += v;
            if (cnt > best) { best = cnt; idx = i; }  // strict > keeps the smallest index on ties
        }
        return idx;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: lower bound of 1 in each sorted row
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each row is sorted, so the ones form a suffix. The first index of a 1 is the
    // ?    lower bound of 1, and the count is m minus that index. That's O(log m) per row,
    // ?    O(n log m) total."
    //
    // * DRY RUN: row0 lb=2 -> 1 one ; row1 lb=1 -> 2 ones ; row2 lb=3 -> 0 -> answer row 1
    // * COMPLEXITY: Time O(n log m), Space O(1).
    // =================================================================================
    static int rowMaxOnesBinary(int[][] mat) {
        int best = 0, idx = -1;
        for (int i = 0; i < mat.length; i++) {
            int m = mat[i].length;
            int ones = m - lowerBoundOne(mat[i]);
            if (ones > best) { best = ones; idx = i; }
        }
        return idx;
    }

    private static int lowerBoundOne(int[] row) {
        int low = 0, high = row.length - 1, ans = row.length;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (row[mid] >= 1) { ans = mid; high = mid - 1; }
            else low = mid + 1;
        }
        return ans;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: staircase walk from the top-right corner
    // =================================================================================
    // ? INTUITION
    // ?   Start at (row 0, col m-1). While inside the matrix:
    // ?     cell == 1 -> this row has a 1 at col (or earlier); record row, move LEFT
    // ?     cell == 0 -> this row can't beat the current best; move DOWN
    // ?   The column only decreases and the row only increases: at most n + m steps.
    // ?   Moving left on a 1 records the FIRST row reaching that column, which gives the
    // ?   smallest index on ties.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I start at the top-right. If I see a 1, this row has at least as many ones as
    // ?    columns to my right, so I record this row and move left to see if it has even
    // ?    more. If I see a 0, this row can't beat the best I've recorded, so I move down
    // ?    to the next row. I never move right or up, so it's at most n + m steps. Ties
    // ?    keep the earlier row because a later row has to reach strictly further left to
    // ?    replace it."
    //
    // * DRY RUN (mat = [[0,0,1],[0,1,1],[0,0,0]])
    //   (r,c) | val | action
    //   (0,2) |  1  | ans=0, c=1
    //   (0,1) |  0  | r=1
    //   (1,1) |  1  | ans=1, c=0
    //   (1,0) |  0  | r=2
    //   (2,0) |  0  | r=3 -> stop   -> answer 1
    //
    // * COMPLEXITY: Time O(n + m), Space O(1).
    // =================================================================================
    static int rowMaxOnes(int[][] mat) {
        int n = mat.length;
        if (n == 0) return -1;
        int r = 0, c = mat[0].length - 1, ans = -1;
        while (r < n && c >= 0) {
            if (mat[r][c] == 1) {
                ans = r;                             // this row reaches at least column c
                c--;                                 // try to reach further left
            } else {
                r++;                                 // this row can't beat the current best
            }
        }
        return ans;
    }

    public static void main(String[] args) {
        int[][] m = {{0, 0, 1}, {0, 1, 1}, {0, 0, 0}};
        System.out.println("Brute    : " + rowMaxOnesBrute(m));                      // 1
        System.out.println("Binary   : " + rowMaxOnesBinary(m));                     // 1
        System.out.println("Staircase: " + rowMaxOnes(m) + " " + rowMaxOnes(new int[][]{{0, 0}, {0, 0}})); // 1 -1
    }
}
