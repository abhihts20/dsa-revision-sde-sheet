package a2z.m16_graphs.traversal;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * #400 Number of distinct islands
 * https://takeuforward.org/practice/dsa/number-of-distinct-islands
 * =====================================================================================
 *
 * PROBLEM
 *   Count distinct island SHAPES (4-directional), where two islands are the same iff one
 *   is a translation of the other (no rotation or reflection).
 *     [[1,1,0,1,1],[0,0,0,0,0],[1,1,0,0,1]]  ->  2   (three horizontal pairs + one single)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Canonicalise each island so translations look identical, then count
 * unique canonical forms with a HashSet."
 *   Way 1: store each cell's offset from the island's starting cell (base). Since we always
 *          start at the first cell in row-major order and explore in a fixed order, equal
 *          shapes produce identical offset lists.
 *   Way 2: encode the DFS path as a direction string, INCLUDING a "backtrack" marker
 *          (otherwise different shapes can produce the same string).
 * Both O(n*m) to traverse plus hashing (O(n*m log) worst case if using sorted sets).
 * =====================================================================================
 */
public class P400_NumberOfDistinctIslands {

    private static final int[] DR = {-1, 0, 1, 0}, DC = {0, 1, 0, -1};

    // =================================================================================
    // * APPROACH 1 — Relative offsets from the base cell
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I scan row by row; at an unvisited land cell (r0, c0) I DFS the island and record,
    // ?    for each cell, (r - r0, c - c0). That list is translation-invariant. I put it in a
    // ?    HashSet of lists; the set's size is the answer. Traversal is O(n*m)."
    //
    // * DRY RUN: island at (0,0),(0,1) -> [(0,0),(0,1)] ; island (0,3),(0,4) -> same list ;
    //   (2,0),(2,1) -> same ; (2,4) -> [(0,0)] -> set size 2.
    //
    // WHY IT WORKS: the DFS visiting order depends only on the shape (fixed direction order
    //   and a fixed start = top-left-most cell), so identical shapes give identical lists.
    // * COMPLEXITY: Time O(n*m) (+ hashing the lists), Space O(n*m).
    // =================================================================================
    static int distinctOffsets(int[][] grid) {
        int n = grid.length, m = grid[0].length;
        boolean[][] vis = new boolean[n][m];
        Set<List<String>> shapes = new HashSet<>();
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                if (grid[i][j] == 1 && !vis[i][j]) {
                    List<String> shape = new ArrayList<>();
                    dfsOffsets(grid, i, j, i, j, vis, shape);
                    shapes.add(shape);
                }
        return shapes.size();
    }

    private static void dfsOffsets(int[][] g, int r, int c, int r0, int c0, boolean[][] vis, List<String> shape) {
        vis[r][c] = true;
        shape.add((r - r0) + "," + (c - c0));        // translation-invariant coordinate
        for (int d = 0; d < 4; d++) {
            int nr = r + DR[d], nc = c + DC[d];
            if (nr >= 0 && nc >= 0 && nr < g.length && nc < g[0].length && g[nr][nc] == 1 && !vis[nr][nc])
                dfsOffsets(g, nr, nc, r0, c0, vis, shape);
        }
    }

    // =================================================================================
    // * APPROACH 2 — DFS path signature with backtrack markers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Alternatively, I record the move taken into each cell (U/R/D/L) and append 'b'
    // ?    when I return from it. Without the 'b' markers, an L-shape and a straight line can
    // ?    produce the same string. The signature string goes into a HashSet. O(n*m)."
    //
    // * DRY RUN (grid = [[1,1,0,1,1], [0,0,0,0,0], [1,1,0,0,1]])
    //   Each island is walked depth-first and its SHAPE recorded as the sequence of
    //   moves taken: 'o' for the origin, then U/R/D/L, and 'b' on every return.
    //    island at | signature | shape
    //    (0,0)     | "oRbb"    | two cells side by side
    //    (0,3)     | "oRbb"    | identical shape, different place
    //    (2,0)     | "oRbb"    | identical again
    //    (2,4)     | "ob"      | a single cell
    //   -> 2 distinct shapes: "oRbb" and "ob".
    //   The backtrack marker is the part that is easy to omit and impossible to do
    //   without. Consider an island that goes right-then-down versus one that goes right
    //   and separately down from the origin: both produce "oRD" without markers, but
    //   "oRDbbb" and "oRbDbb" with them. The 'b' records WHERE the walk returned to, so
    //   the string captures the tree structure and not just the move multiset.
    //   Translating every cell relative to the origin is the alternative; both are
    //   O(n*m), and this one avoids storing coordinate sets.
    //
    // * COMPLEXITY: Time O(n*m), Space O(n*m).
    // =================================================================================
    static int distinctPath(int[][] grid) {
        int n = grid.length, m = grid[0].length;
        boolean[][] vis = new boolean[n][m];
        Set<String> shapes = new HashSet<>();
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                if (grid[i][j] == 1 && !vis[i][j]) {
                    StringBuilder sb = new StringBuilder();
                    dfsPath(grid, i, j, 'o', vis, sb);
                    shapes.add(sb.toString());
                }
        return shapes.size();
    }

    private static void dfsPath(int[][] g, int r, int c, char move, boolean[][] vis, StringBuilder sb) {
        vis[r][c] = true;
        sb.append(move);
        char[] names = {'U', 'R', 'D', 'L'};
        for (int d = 0; d < 4; d++) {
            int nr = r + DR[d], nc = c + DC[d];
            if (nr >= 0 && nc >= 0 && nr < g.length && nc < g[0].length && g[nr][nc] == 1 && !vis[nr][nc])
                dfsPath(g, nr, nc, names[d], vis, sb);
        }
        sb.append('b');                              // backtrack marker
    }

    public static void main(String[] args) {
        int[][] g = {{1, 1, 0, 1, 1}, {0, 0, 0, 0, 0}, {1, 1, 0, 0, 1}};
        System.out.println(distinctOffsets(g) + " " + distinctPath(g));   // 2 2
    }
}
