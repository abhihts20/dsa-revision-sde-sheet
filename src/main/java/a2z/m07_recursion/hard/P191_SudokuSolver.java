package a2z.m07_recursion.hard;

/**
 * =====================================================================================
 * #191 Sudoku Solver
 * https://takeuforward.org/practice/dsa/sudoko-solver
 * =====================================================================================
 *
 * PROBLEM
 *   Fill the empty cells ('.') of a 9x9 Sudoku so every row, column and 3x3 box contains
 *   digits 1-9 exactly once. (A unique solution is guaranteed.)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Approach: "Backtracking. Find an empty cell, try digits 1-9, place a digit only if
 *    it's valid for its row, column and box, recurse. If the recursion fails, reset the
 *    cell to '.' and try the next digit. If no digit works, return false so the previous
 *    cell changes."
 * 2. The box trick: cell (r, c) belongs to the box starting at (3*(r/3), 3*(c/3)). In a
 *    single loop i = 0..8, the box cell is (3*(r/3) + i/3, 3*(c/3) + i%3).
 * 3. Optimisation: keep row/col/box "used" boolean arrays so validity is O(1) instead of
 *    O(9) scans.
 * 4. Complexity: O(9^E) worst case with E empty cells (heavily pruned in practice);
 *    space O(E) recursion, or O(81) for the bitsets.
 * 5. Approaches at a glance:
 *    | Approach                        | Validity check | Time        |
 *    |---------------------------------|----------------|-------------|
 *    | Backtracking + scan isValid     | O(9)           | O(9^E * 9)  |
 *    | Backtracking + used[][] arrays  | O(1)           | O(9^E)      |
 * =====================================================================================
 */
public class P191_SudokuSolver {

    // =================================================================================
    // * APPROACH 1 — Backtracking with an O(9) scan for validity
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I scan the board for the first empty cell. For digits 1 to 9, if placing the
    // ?    digit doesn't clash in the row, column or 3x3 box, I place it and recursively
    // ?    solve the rest. If the recursion returns true, the board is solved. Otherwise I
    // ?    undo and try the next digit. If no digit fits, I return false so the caller can
    // ?    backtrack. If there are no empty cells, the board is solved. The validity check
    // ?    loops i from 0 to 8, checking row cell (r, i), column cell (i, c) and box cell
    // ?    (3*(r/3) + i/3, 3*(c/3) + i%3) at once."
    //
    // * COMPLEXITY: Time O(9^E * 9) worst, Space O(E) recursion.
    // =================================================================================
    static boolean solve(char[][] board) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] != '.') continue;
                for (char d = '1'; d <= '9'; d++) {
                    if (isValid(board, r, c, d)) {
                        board[r][c] = d;                     // try digit d
                        if (solve(board)) return true;       // rest solved -> done
                        board[r][c] = '.';                   // undo, try the next digit
                    }
                }
                return false;                                // no digit fits this cell
            }
        }
        return true;                                         // no empty cell left
    }

    private static boolean isValid(char[][] b, int r, int c, char d) {
        for (int i = 0; i < 9; i++) {
            if (b[r][i] == d) return false;                                  // row
            if (b[i][c] == d) return false;                                  // column
            if (b[3 * (r / 3) + i / 3][3 * (c / 3) + i % 3] == d) return false; // 3x3 box
        }
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — Backtracking with O(1) validity via used[][] arrays
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To speed up the check, I precompute three boolean tables: rowUsed[r][d],
    // ?    colUsed[c][d] and boxUsed[b][d], where b = (r/3)*3 + c/3. Placing a digit sets
    // ?    three flags and undoing clears them, so each validity check is O(1). I also walk
    // ?    cells by a linear index 0..80, so I don't rescan the board from the start."
    //
    // * COMPLEXITY: Time O(9^E) worst, Space O(81) tables + O(E) recursion.
    // =================================================================================
    static boolean solveFast(char[][] board) {
        boolean[][] row = new boolean[9][10], col = new boolean[9][10], box = new boolean[9][10];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] != '.') {
                    int d = board[r][c] - '0';
                    row[r][d] = col[c][d] = box[(r / 3) * 3 + c / 3][d] = true;
                }
            }
        }
        return fill(board, 0, row, col, box);
    }

    private static boolean fill(char[][] board, int idx, boolean[][] row, boolean[][] col, boolean[][] box) {
        if (idx == 81) return true;                          // all cells processed
        int r = idx / 9, c = idx % 9;
        if (board[r][c] != '.') return fill(board, idx + 1, row, col, box);   // pre-filled
        int b = (r / 3) * 3 + c / 3;
        for (int d = 1; d <= 9; d++) {
            if (row[r][d] || col[c][d] || box[b][d]) continue;   // O(1) clash check
            board[r][c] = (char) ('0' + d);
            row[r][d] = col[c][d] = box[b][d] = true;
            if (fill(board, idx + 1, row, col, box)) return true;
            board[r][c] = '.';
            row[r][d] = col[c][d] = box[b][d] = false;           // undo
        }
        return false;
    }

    private static char[][] sample() {
        String[] rows = {
                "53..7....", "6..195...", ".98....6.",
                "8...6...3", "4..8.3..1", "7...2...6",
                ".6....28.", "...419..5", "....8..79"};
        char[][] b = new char[9][];
        for (int i = 0; i < 9; i++) b[i] = rows[i].toCharArray();
        return b;
    }

    public static void main(String[] args) {
        char[][] a = sample(), b = sample();
        System.out.println("Scan check solved: " + solve(a) + "  first row " + new String(a[0]));      // 534678912
        System.out.println("Fast check solved: " + solveFast(b) + "  first row " + new String(b[0]));  // 534678912
    }
}
