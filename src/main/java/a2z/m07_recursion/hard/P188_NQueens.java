package a2z.m07_recursion.hard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * #188 N Queen
 * https://takeuforward.org/practice/dsa/n-queen
 * =====================================================================================
 *
 * PROBLEM
 *   Return all arrangements of n queens on an n x n board so that no two attack each
 *   other ('Q' = queen, '.' = empty).
 *     n = 4 -> [[".Q..","...Q","Q...","..Q."], ["..Q.","Q...","...Q",".Q.."]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Structure: "Exactly one queen per column (or row). Place queens column by column; at
 *    each column try every row that isn't attacked by queens already placed, recurse,
 *    then remove the queen (backtrack)."
 * 2. Progression in the SAFETY CHECK:
 *    - Brute: scan left along the row and the two left diagonals, O(n) per check.
 *    - Optimal: three boolean arrays give O(1) checks:
 *        row[r]               -> row r occupied
 *        lowerDiag[r + c]     -> "/" diagonal (r + c constant), size 2n-1
 *        upperDiag[n-1 + c-r] -> "\" diagonal (c - r constant, shifted to be >= 0)
 * 3. Complexity: O(n!) placements in the worst case (column c has at most n - c safe
 *    rows), times O(n^2) to copy each board. Space O(n) for the arrays + O(n^2) board.
 * 4. Approaches at a glance:
 *    | Approach                      | Time           | Space   |
 *    |-------------------------------|----------------|---------|
 *    | Backtracking + O(n) isSafe    | O(n! * n)      | O(n^2)  |
 *    | Backtracking + hash arrays    | O(n!)          | O(n^2)  |
 * =====================================================================================
 */
public class P188_NQueens {

    // =================================================================================
    // * APPROACH 1 — Backtracking with an O(n) safety scan
    // =================================================================================
    // ? INTUITION
    // ?   Filling columns left to right, only queens to the LEFT exist. So a cell (r, c) is
    // ?   safe iff no queen is on: the same row to the left, the upper-left diagonal, or the
    // ?   lower-left diagonal.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I place one queen per column, going left to right. For column c, I try each row r
    // ?    and check whether it's safe. Since all placed queens are to the left, I only scan
    // ?    leftward: along the row, the upper-left diagonal, and the lower-left diagonal. If
    // ?    it's safe, I place the queen, recurse to column c + 1, and remove it afterwards.
    // ?    When c equals n, all queens are placed and I record the board. The safety check
    // ?    costs O(n)."
    //
    // * DRY RUN (n = 4)  — (row of the queen placed in each column)
    //   col0=0 -> col1: row0 same row, row1 diagonal, row2 ✓
    //               -> col2: every row attacked -> backtrack
    //             col1: row3 ✓ -> col2: row1 ✓ -> col3: every row attacked -> backtrack
    //             col2: rows 2,3 attacked -> backtrack ... col0=0 fails
    //   col0=1 -> col1=3 -> col2=0 -> col3=2  ✓ FIRST SOLUTION
    //     board (row by row): row0 "..Q." (col2), row1 "Q..." (col0),
    //                         row2 "...Q" (col3), row3 ".Q.." (col1)
    //   col0=2 -> col1=0 -> col2=3 -> col3=1  ✓ SECOND SOLUTION (mirror image)
    //
    // * COMPLEXITY: Time O(n! * n), Space O(n^2) board + O(n) recursion.
    // =================================================================================
    static List<List<String>> solveNQueensBasic(int n) {
        char[][] board = new char[n][n];
        for (char[] row : board) Arrays.fill(row, '.');
        List<List<String>> res = new ArrayList<>();
        placeBasic(board, 0, res);
        return res;
    }

    private static void placeBasic(char[][] board, int col, List<List<String>> res) {
        int n = board.length;
        if (col == n) {
            res.add(toList(board));                  // all n queens placed
            return;
        }
        for (int row = 0; row < n; row++) {
            if (isSafe(board, row, col)) {
                board[row][col] = 'Q';               // place
                placeBasic(board, col + 1, res);     // next column
                board[row][col] = '.';               // remove (backtrack)
            }
        }
    }

    private static boolean isSafe(char[][] b, int row, int col) {
        for (int c = col - 1; c >= 0; c--) if (b[row][c] == 'Q') return false;                       // same row, left
        for (int r = row - 1, c = col - 1; r >= 0 && c >= 0; r--, c--) if (b[r][c] == 'Q') return false;   // upper-left
        for (int r = row + 1, c = col - 1; r < b.length && c >= 0; r++, c--) if (b[r][c] == 'Q') return false; // lower-left
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: O(1) safety via row / diagonal hash arrays
    // =================================================================================
    // ? INTUITION
    // ?   All cells on a "/" diagonal share r + c (0 .. 2n-2).
    // ?   All cells on a "\" diagonal share c - r (-(n-1) .. n-1) -> index n-1 + c - r.
    // ?   Keep boolean arrays for occupied rows and both diagonal families.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To make the safety check O(1), I note that every cell on an anti-diagonal has the
    // ?    same r + c, and every cell on a main diagonal has the same c - r. So I keep three
    // ?    boolean arrays: occupied rows of size n, occupied r + c diagonals of size 2n - 1,
    // ?    and occupied c - r diagonals, shifted by n - 1 to be non-negative. A cell is safe
    // ?    if none of its three flags is set. When I place a queen I set the three flags, and
    // ?    I clear them when I backtrack. The search is still O(n!), but each step is O(1)."
    //
    // * COMPLEXITY: Time O(n!) (+ O(n^2) per recorded board), Space O(n) arrays + O(n^2) board.
    // =================================================================================
    static List<List<String>> solveNQueens(int n) {
        char[][] board = new char[n][n];
        for (char[] row : board) Arrays.fill(row, '.');
        List<List<String>> res = new ArrayList<>();
        place(board, 0, new boolean[n], new boolean[2 * n - 1], new boolean[2 * n - 1], res);
        return res;
    }

    private static void place(char[][] board, int col, boolean[] rowUsed, boolean[] sumDiag,
                              boolean[] diffDiag, List<List<String>> res) {
        int n = board.length;
        if (col == n) {
            res.add(toList(board));
            return;
        }
        for (int row = 0; row < n; row++) {
            int d1 = row + col, d2 = n - 1 + col - row;
            if (rowUsed[row] || sumDiag[d1] || diffDiag[d2]) continue;   // attacked
            board[row][col] = 'Q';
            rowUsed[row] = sumDiag[d1] = diffDiag[d2] = true;          // occupy
            place(board, col + 1, rowUsed, sumDiag, diffDiag, res);
            board[row][col] = '.';
            rowUsed[row] = sumDiag[d1] = diffDiag[d2] = false;         // release
        }
    }

    private static List<String> toList(char[][] board) {
        List<String> rows = new ArrayList<>();
        for (char[] r : board) rows.add(new String(r));
        return rows;
    }

    public static void main(String[] args) {
        System.out.println("Basic  : " + solveNQueensBasic(4));
        System.out.println("Hashing: " + solveNQueens(4));
        System.out.println("n=8 count: " + solveNQueens(8).size());   // 92
    }
}
