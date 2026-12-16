package a2z.m16_graphs.traversal;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * =====================================================================================
 * #394 Number of islands (8-directional)
 * https://takeuforward.org/practice/dsa/number-of-islands
 * =====================================================================================
 *
 * PROBLEM
 *   Count islands of '1' in a grid where land connects in all 8 directions.
 *     [["1","0","0"],["0","1","0"],["0","0","1"]]  ->  1   (diagonal chain)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "A grid is an implicit graph: each cell is a vertex, and neighbours are the 8 adjacent
 *  cells. Count connected components of land: scan cells, and for each unvisited land cell
 *  start a BFS/DFS that marks its whole island."
 * Both O(n * m) time; BFS O(min(n, m)) to O(n*m) queue, DFS O(n*m) recursion worst case.
 * =====================================================================================
 */
public class P394_NumberOfIslands {

    // =================================================================================
    // * APPROACH 1 — BFS flood from each new land cell
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I scan the grid. When I hit a land cell not visited yet, that's a new island: I
    // ?    increment the count and BFS from it, visiting all 8 neighbours that are in bounds,
    // ?    land, and unvisited. Every cell is enqueued at most once: O(n*m)."
    //
    // * DRY RUN: (0,0) land -> count 1 -> BFS reaches (1,1) diagonally, then (2,2) -> done
    // * COMPLEXITY: Time O(n * m * 8), Space O(n * m).
    // =================================================================================
    static int islandsBfs(char[][] grid) {
        int n = grid.length, m = grid[0].length, count = 0;
        boolean[][] vis = new boolean[n][m];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                if (grid[i][j] == '1' && !vis[i][j]) {
                    count++;
                    Queue<int[]> q = new ArrayDeque<>();
                    q.add(new int[]{i, j});
                    vis[i][j] = true;
                    while (!q.isEmpty()) {
                        int[] c = q.poll();
                        for (int dr = -1; dr <= 1; dr++) {
                            for (int dc = -1; dc <= 1; dc++) {   // all 8 directions (and self, skipped)
                                int r = c[0] + dr, cc = c[1] + dc;
                                if (r >= 0 && cc >= 0 && r < n && cc < m && grid[r][cc] == '1' && !vis[r][cc]) {
                                    vis[r][cc] = true;
                                    q.add(new int[]{r, cc});
                                }
                            }
                        }
                    }
                }
            }
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — DFS that sinks the island (in-place marking)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Alternatively, DFS from each land cell and overwrite visited land with '0' so it
    // ?    isn't counted again. No separate visited array, but it mutates the input, so I
    // ?    work on a copy. O(n*m)."
    //
    // * DRY RUN (grid = [['1','1','0','0'], ['0','0','0','1'], ['1','0','0','1']])
    //   The grid is cloned first, then each '1' found by the outer scan starts a sink
    //   that overwrites its whole island with '0'. No separate visited array is needed:
    //   the grid itself records what has been consumed.
    //    scan reaches | count | sink overwrites
    //    (0,0)        |   1   | (0,0), (0,1)
    //    (1,3)        |   2   | (1,3), (2,3)      (vertically adjacent)
    //    (2,0)        |   3   | (2,0)
    //   -> 3.
    //   The sink walks all 8 directions, so (2,0) stays its own island only because
    //   nothing touches it even diagonally, while (1,3) and (2,3) merge as neighbours.
    //   Cloning matters: without it the caller's grid would come back hollowed out.
    //   That is the trade against the BFS version — same O(n*m) time, but this one
    //   mutates (a copy of) the input instead of allocating a visited matrix, and pays
    //   O(n*m) recursion stack in the worst case of one big island.
    //
    // * COMPLEXITY: Time O(n * m), Space O(n * m) recursion worst case.
    // =================================================================================
    static int islandsDfs(char[][] grid) {
        char[][] g = new char[grid.length][];
        for (int i = 0; i < grid.length; i++) g[i] = grid[i].clone();
        int count = 0;
        for (int i = 0; i < g.length; i++) {
            for (int j = 0; j < g[0].length; j++) {
                if (g[i][j] == '1') {
                    count++;
                    sink(g, i, j);
                }
            }
        }
        return count;
    }

    private static void sink(char[][] g, int r, int c) {
        if (r < 0 || c < 0 || r >= g.length || c >= g[0].length || g[r][c] != '1') return;
        g[r][c] = '0';                               // mark visited
        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++)
                if (dr != 0 || dc != 0) sink(g, r + dr, c + dc);
    }

    public static void main(String[] args) {
        char[][] g = {{'1', '0', '0'}, {'0', '1', '0'}, {'0', '0', '1'}};
        char[][] g2 = {{'1', '1', '0', '0'}, {'0', '0', '0', '1'}, {'1', '0', '0', '1'}};
        System.out.println(islandsBfs(g) + " " + islandsDfs(g));     // 1 1
        System.out.println(islandsBfs(g2) + " " + islandsDfs(g2));   // 3 3
    }
}
