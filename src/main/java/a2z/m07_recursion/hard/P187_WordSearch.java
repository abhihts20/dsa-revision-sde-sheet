package a2z.m07_recursion.hard;

/**
 * =====================================================================================
 * #187 Word Search
 * https://takeuforward.org/practice/dsa/word-search
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if word can be formed by moving between horizontally/vertically adjacent
 *   cells without reusing a cell.
 *     board = [[C,A,T],[X,R,S]], word = "CARS"  ->  true   (C(0,0) A(0,1) R(1,1) S(1,2))
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Approach: "Try every cell as a start. From it, DFS/backtrack: match word[k] at
 *    (r,c), mark the cell visited, try the 4 neighbours for word[k+1], then UNMARK
 *    (backtrack) so other paths can use the cell."
 * 2. Visited marking: a separate boolean grid, or overwrite the cell with a sentinel
 *    char ('#') and restore it, which is O(1) extra space.
 * 3. Complexity: O(n * m * 4 * 3^(L-1)). Each start explores at most 4 directions first,
 *    then 3 (can't go back).
 * 4. Pruning ideas worth mentioning: early return on first success; check that the board
 *    has enough of each letter; start from the rarer end of the word.
 * 5. Approaches at a glance:
 *    | Approach                        | Time                  | Space         |
 *    |---------------------------------|-----------------------|---------------|
 *    | DFS + visited[][]               | O(nm * 3^L)           | O(nm) + O(L)  |
 *    | DFS + in-place marking          | O(nm * 3^L)           | O(L) stack    |
 * =====================================================================================
 */
public class P187_WordSearch {

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — DFS with a separate visited matrix
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For every cell that matches the first letter, I start a DFS. dfs(r, c, k) checks
    // ?    the cell is in bounds, not visited, and equals word[k]. If k is the last index,
    // ?    I've matched the whole word. Otherwise I mark the cell visited, try the four
    // ?    neighbours with k + 1, and unmark it before returning, so other search paths can
    // ?    use it. O(n*m*3^L) time, O(n*m) for visited plus O(L) recursion."
    //
    // * DRY RUN (CARS)
    //   start (0,0) 'C' ✓ -> neighbours: (0,1) 'A' ✓ -> (1,1) 'R' ✓ -> (1,2) 'S' ✓ last -> true
    //
    // * COMPLEXITY: Time O(n*m*3^L), Space O(n*m + L).
    // =================================================================================
    static boolean existVisited(char[][] board, String word) {
        int n = board.length, m = board[0].length;
        boolean[][] vis = new boolean[n][m];
        for (int r = 0; r < n; r++)
            for (int c = 0; c < m; c++)
                if (dfsVisited(board, word, r, c, 0, vis)) return true;
        return false;
    }

    private static boolean dfsVisited(char[][] b, String w, int r, int c, int k, boolean[][] vis) {
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length) return false;   // off board
        if (vis[r][c] || b[r][c] != w.charAt(k)) return false;                    // used / mismatch
        if (k == w.length() - 1) return true;        // matched the last character
        vis[r][c] = true;                            // choose
        for (int d = 0; d < 4; d++) {
            if (dfsVisited(b, w, r + DR[d], c + DC[d], k + 1, vis)) return true;
        }
        vis[r][c] = false;                           // un-choose (backtrack)
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — DFS with in-place marking (O(1) extra space besides recursion)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To avoid the visited matrix, I temporarily overwrite the current cell with a
    // ?    character that can't appear in the word, like '#', and restore the original
    // ?    letter after exploring. Same logic, O(L) extra space for the recursion only."
    // * COMPLEXITY: Time O(n*m*3^L), Space O(L).
    // =================================================================================
    static boolean exist(char[][] board, String word) {
        for (int r = 0; r < board.length; r++)
            for (int c = 0; c < board[0].length; c++)
                if (dfs(board, word, r, c, 0)) return true;
        return false;
    }

    private static boolean dfs(char[][] b, String w, int r, int c, int k) {
        if (k == w.length()) return true;            // all characters matched
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != w.charAt(k)) return false;
        char saved = b[r][c];
        b[r][c] = '#';                               // mark visited in place
        boolean found = false;
        for (int d = 0; d < 4 && !found; d++) {
            found = dfs(b, w, r + DR[d], c + DC[d], k + 1);
        }
        b[r][c] = saved;                             // restore (backtrack)
        return found;
    }

    public static void main(String[] args) {
        char[][] board = {{'C', 'A', 'T'}, {'X', 'R', 'S'}};
        System.out.println("Visited  : " + existVisited(board, "CARS") + " " + existVisited(board, "CAT")); // true true
        System.out.println("In place : " + exist(board, "CARS") + " " + exist(board, "CATA"));              // true false
    }
}
