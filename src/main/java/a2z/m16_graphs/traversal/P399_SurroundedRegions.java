package a2z.m16_graphs.traversal;

import java.util.Arrays;

/**
 * =====================================================================================
 * #399 Surrounded Regions
 * https://takeuforward.org/practice/dsa/surrounded-regions
 * =====================================================================================
 *
 * PROBLEM
 *   Flip to 'X' every region of 'O' that is NOT 4-connected to the border.
 *     [[X,X,X,X],[X,O,O,X],[X,X,O,X],[X,O,X,X]] -> [[X,X,X,X],[X,X,X,X],[X,X,X,X],[X,O,X,X]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: for each 'O' region, flood it and check whether it touches the border. If not,
 *   flip it. That's O(n*m) if each region is visited once, but awkward (two passes per
 *   region).
 * OPTIMAL (boundary DFS): DFS from every border 'O' and mark its region SAFE. Then every
 *   unmarked 'O' is surrounded, so flip it. O(n*m).
 *
 * KEY INSIGHT: "An 'O' survives iff it's connected to a border 'O'. Same reverse-thinking
 * trick as Number of Enclaves."
 * =====================================================================================
 */
public class P399_SurroundedRegions {

    private static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — Per-region flood, flip if not touching the border
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each unvisited 'O', I DFS its region, collecting cells and noting whether any is
    // ?    on the border. If none is, I flip all collected cells. Every cell is visited once:
    // ?    O(n*m), but I need a list per region."
    //
    // * DRY RUN (board = ["XXXX", "XOOX", "XXOX", "XOXX"])
    //   Each unvisited 'O' starts a flood that COLLECTS its whole region and records
    //   whether any of its cells sits on the border; only then is the verdict applied.
    //    region from | cells                   | touches border | action
    //    (1,1)       | (1,1), (1,2), (2,2)     | no             | all flipped to 'X'
    //    (3,1)       | (3,1)                   | yes (last row) | kept as 'O'
    //   -> ["XXXX", "XXXX", "XXXX", "XOXX"].
    //   Collecting first and deciding afterwards is what makes this correct: the border
    //   cell may be found at any point in the flood, so the region cannot be flipped as
    //   it is walked. The alternative — flooding inward from the border and flipping
    //   everything not reached — needs no per-region bookkeeping at all, which is why
    //   it is the version to present.
    //
    // =================================================================================
    static char[][] solveRegions(char[][] board) {
        char[][] b = copy(board);
        int n = b.length, m = b[0].length;
        boolean[][] vis = new boolean[n][m];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                if (b[i][j] == 'O' && !vis[i][j]) {
                    java.util.List<int[]> cells = new java.util.ArrayList<>();
                    boolean[] touches = {false};
                    collect(b, i, j, vis, cells, touches);
                    if (!touches[0]) for (int[] c : cells) b[c[0]][c[1]] = 'X';
                }
        return b;
    }

    private static void collect(char[][] b, int r, int c, boolean[][] vis, java.util.List<int[]> cells, boolean[] touches) {
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || vis[r][c] || b[r][c] != 'O') return;
        vis[r][c] = true;
        cells.add(new int[]{r, c});
        if (r == 0 || c == 0 || r == b.length - 1 || c == b[0].length - 1) touches[0] = true;
        for (int d = 0; d < 4; d++) collect(b, r + DR[d], c + DC[d], vis, cells, touches);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: mark border-connected 'O's, flip the rest
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk the four borders; for every 'O' there I DFS and mark its whole region as
    // ?    safe, temporarily as '#'. Then one pass over the grid: remaining 'O's are
    // ?    surrounded, so they become 'X', and '#' goes back to 'O'. O(n*m) time; recursion
    // ?    O(n*m) worst case."
    //
    // * DRY RUN (example): border 'O' only at (3,1) -> mark '#'. Then (1,1),(1,2),(2,2) are
    //   'O' -> 'X'; (3,1) '#' -> 'O'.
    //
    // ! EDGE CASES: 1 or 2 rows/cols means everything is border, so nothing flips.
    // * COMPLEXITY: Time O(n*m), Space O(n*m) recursion worst case.
    // =================================================================================
    static char[][] solve(char[][] board) {
        char[][] b = copy(board);
        int n = b.length, m = b[0].length;
        for (int i = 0; i < n; i++) { mark(b, i, 0); mark(b, i, m - 1); }   // left & right borders
        for (int j = 0; j < m; j++) { mark(b, 0, j); mark(b, n - 1, j); }   // top & bottom borders
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++) {
                if (b[i][j] == 'O') b[i][j] = 'X';         // surrounded
                else if (b[i][j] == '#') b[i][j] = 'O';    // safe, restore
            }
        return b;
    }

    private static void mark(char[][] b, int r, int c) {
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != 'O') return;
        b[r][c] = '#';
        for (int d = 0; d < 4; d++) mark(b, r + DR[d], c + DC[d]);
    }

    private static char[][] copy(char[][] a) {
        char[][] b = new char[a.length][];
        for (int i = 0; i < a.length; i++) b[i] = a[i].clone();
        return b;
    }

    public static void main(String[] args) {
        char[][] b = {"XXXX".toCharArray(), "XOOX".toCharArray(), "XXOX".toCharArray(), "XOXX".toCharArray()};
        System.out.println(Arrays.deepToString(solveRegions(b)));
        System.out.println(Arrays.deepToString(solve(b)));
    }
}
