package a2z.m07_recursion.hard;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #189 Rat in a Maze
 * https://takeuforward.org/practice/dsa/rat-in-a-maze
 * =====================================================================================
 *
 * PROBLEM
 *   A rat starts at (0,0) of an n x n grid (1 = open, 0 = blocked) and must reach
 *   (n-1,n-1) moving U/D/L/R without revisiting cells. Return all paths as direction
 *   strings in SORTED order.
 *     grid = [[1, 1], [1, 1]]  ->  ["DR", "RD"]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Approach: "DFS/backtracking from (0,0). At each cell mark it visited, try each
 *    direction into an open, unvisited, in-bounds cell, append the direction letter,
 *    recurse, then undo. When I reach the destination, record the path."
 * 2. Sorted output for free: "Try directions in alphabetical order D, L, R, U."
 * 3. Edge cases: start or end cell blocked -> no paths.
 * 4. Two coding styles (same complexity): four explicit if-blocks, or direction arrays.
 * 5. Complexity: O(4^(n*n)) loose upper bound (each cell visited once per path; more
 *    precisely O(3^(n^2)) since we never step back onto the previous cell); Space
 *    O(n^2) for visited + recursion.
 * =====================================================================================
 */
public class P189_RatInAMaze {

    // =================================================================================
    // * APPROACH 1 — Backtracking with explicit direction checks
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Starting at (0,0) if it's open, I keep a visited grid and the current path string.
    // ?    In each call, if I'm at (n-1, n-1) I record the path. Otherwise I try moving Down,
    // ?    Left, Right and Up, in that order for lexicographic output. For each move I check
    // ?    bounds, that the cell is open and unvisited, then mark it, recurse with the letter
    // ?    appended, and unmark it. Exponential in the worst case."
    //
    // * DRY RUN (grid [[1,1],[1,1]])
    //   (0,0): D -> (1,0): D out, L out, R -> (1,1) DEST "DR" ✓ ; U visited
    //          L out ; R -> (0,1): D -> (1,1) DEST "RD" ✓ ...
    //   result ["DR", "RD"]
    //
    // * COMPLEXITY: Time O(3^(n^2)) worst, Space O(n^2).
    // =================================================================================
    static List<String> findPaths(int[][] grid) {
        int n = grid.length;
        List<String> res = new ArrayList<>();
        if (grid[0][0] == 0 || grid[n - 1][n - 1] == 0) return res;
        boolean[][] vis = new boolean[n][n];
        vis[0][0] = true;
        explicit(grid, 0, 0, new StringBuilder(), vis, res);
        return res;
    }

    private static void explicit(int[][] g, int r, int c, StringBuilder path, boolean[][] vis, List<String> res) {
        int n = g.length;
        if (r == n - 1 && c == n - 1) {
            res.add(path.toString());                // reached the destination
            return;
        }
        if (r + 1 < n && !vis[r + 1][c] && g[r + 1][c] == 1) {     // Down
            vis[r + 1][c] = true; path.append('D');
            explicit(g, r + 1, c, path, vis, res);
            vis[r + 1][c] = false; path.deleteCharAt(path.length() - 1);
        }
        if (c - 1 >= 0 && !vis[r][c - 1] && g[r][c - 1] == 1) {    // Left
            vis[r][c - 1] = true; path.append('L');
            explicit(g, r, c - 1, path, vis, res);
            vis[r][c - 1] = false; path.deleteCharAt(path.length() - 1);
        }
        if (c + 1 < n && !vis[r][c + 1] && g[r][c + 1] == 1) {     // Right
            vis[r][c + 1] = true; path.append('R');
            explicit(g, r, c + 1, path, vis, res);
            vis[r][c + 1] = false; path.deleteCharAt(path.length() - 1);
        }
        if (r - 1 >= 0 && !vis[r - 1][c] && g[r - 1][c] == 1) {    // Up
            vis[r - 1][c] = true; path.append('U');
            explicit(g, r - 1, c, path, vis, res);
            vis[r - 1][c] = false; path.deleteCharAt(path.length() - 1);
        }
    }

    // =================================================================================
    // * APPROACH 2 — Same backtracking with direction arrays (cleaner)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To avoid four copies of the same block, I store the moves in arrays ordered
    // ?    D, L, R, U with their row/column deltas and loop over them. The logic and
    // ?    complexity are identical."
    // * COMPLEXITY: Same as approach 1.
    // =================================================================================
    private static final int[] DR = {1, 0, 0, -1};
    private static final int[] DC = {0, -1, 1, 0};
    private static final char[] DIR = {'D', 'L', 'R', 'U'};   // alphabetical order

    static List<String> findPathsArrays(int[][] grid) {
        int n = grid.length;
        List<String> res = new ArrayList<>();
        if (grid[0][0] == 0 || grid[n - 1][n - 1] == 0) return res;
        boolean[][] vis = new boolean[n][n];
        vis[0][0] = true;
        dfs(grid, 0, 0, new StringBuilder(), vis, res);
        return res;
    }

    private static void dfs(int[][] g, int r, int c, StringBuilder path, boolean[][] vis, List<String> res) {
        int n = g.length;
        if (r == n - 1 && c == n - 1) {
            res.add(path.toString());
            return;
        }
        for (int d = 0; d < 4; d++) {
            int nr = r + DR[d], nc = c + DC[d];
            if (nr < 0 || nc < 0 || nr >= n || nc >= n || vis[nr][nc] || g[nr][nc] == 0) continue;
            vis[nr][nc] = true;
            path.append(DIR[d]);
            dfs(g, nr, nc, path, vis, res);
            path.deleteCharAt(path.length() - 1);    // backtrack
            vis[nr][nc] = false;
        }
    }

    public static void main(String[] args) {
        int[][] g = {{1, 1}, {1, 1}};
        int[][] g2 = {{1, 0, 0, 0}, {1, 1, 0, 1}, {1, 1, 0, 0}, {0, 1, 1, 1}};
        System.out.println("Explicit: " + findPaths(g));        // [DR, RD]
        System.out.println("Arrays  : " + findPathsArrays(g2)); // [DDRDRR, DRDDRR]
    }
}
