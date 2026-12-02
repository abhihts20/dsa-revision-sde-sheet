package patterns.t14_graphs;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q01 Pacific Atlantic Water Flow           PATTERN: reverse multi-source DFS from the targets
 * (LeetCode 417)
 * =====================================================================================
 *
 * PROBLEM
 *   Heights grid. The Pacific touches the top/left edges, the Atlantic the bottom/right.
 *   Water flows to a neighbour of EQUAL OR LOWER height. Return the cells that can reach
 *   BOTH oceans.
 *     [[1,2,2,3,5],[3,2,3,4,4],[2,4,5,3,1],[6,7,1,4,5],[5,1,1,2,4]]
 *       -> [[0,4],[1,3],[1,4],[2,2],[3,0],[3,1],[4,0]]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Which cells can reach a TARGET set?" Running a search from EVERY cell is O((nm)^2).
 * REVERSE the edges: start from the ocean border cells and climb UPHILL (to neighbours
 * with height >= current). Every cell reached can flow down to that ocean. Do it once per
 * ocean and intersect. (Same idea as Surrounded Regions / Enclaves.)
 *
 * | Approach                                      | Time        | Space  |
 * |-----------------------------------------------|-------------|--------|
 * | Brute: DFS from every cell to both oceans     | O((nm)^2)   | O(nm)  |
 * | Optimal: two reverse searches from the borders | O(nm)      | O(nm)  |
 * =====================================================================================
 */
public class Q01_PacificAtlantic {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static List<List<Integer>> brute(int[][] h) {
        int n = h.length, m = h[0].length;
        List<List<Integer>> res = new ArrayList<>();
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++) {
                boolean[] reach = new boolean[2];    // [pacific, atlantic]
                flowDown(h, i, j, new boolean[n][m], reach);
                if (reach[0] && reach[1]) res.add(List.of(i, j));
            }
        return res;
    }

    private static void flowDown(int[][] h, int r, int c, boolean[][] vis, boolean[] reach) {
        int n = h.length, m = h[0].length;
        vis[r][c] = true;
        if (r == 0 || c == 0) reach[0] = true;
        if (r == n - 1 || c == m - 1) reach[1] = true;
        for (int d = 0; d < 4; d++) {
            int nr = r + PatternGuide.DR[d], nc = c + PatternGuide.DC[d];
            if (nr >= 0 && nc >= 0 && nr < n && nc < m && !vis[nr][nc] && h[nr][nc] <= h[r][c]) flowDown(h, nr, nc, vis, reach);
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: climb uphill from each ocean
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "pac[][] and atl[][] mark the cells that can drain into each ocean. Seed a DFS from
    // ?    every Pacific border cell (row 0, col 0), moving only to neighbours at least as
    // ?    HIGH (the reversed flow). Same for the Atlantic (last row, last col). The answer is
    // ?    the cells marked in both. Each search touches each cell once: O(nm)."
    //
    // * DRY RUN (corner): (0,4) height 5 is a Pacific border (row 0) and an Atlantic border
    //   (last column) -> in both.
    // * COMPLEXITY: Time O(n*m), Space O(n*m).
    // =================================================================================
    static List<List<Integer>> optimal(int[][] h) {
        int n = h.length, m = h[0].length;
        boolean[][] pac = new boolean[n][m], atl = new boolean[n][m];
        for (int i = 0; i < n; i++) { climb(h, i, 0, pac); climb(h, i, m - 1, atl); }
        for (int j = 0; j < m; j++) { climb(h, 0, j, pac); climb(h, n - 1, j, atl); }
        List<List<Integer>> res = new ArrayList<>();
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++) if (pac[i][j] && atl[i][j]) res.add(List.of(i, j));
        return res;
    }

    private static void climb(int[][] h, int r, int c, boolean[][] seen) {
        if (seen[r][c]) return;
        seen[r][c] = true;
        for (int d = 0; d < 4; d++) {
            int nr = r + PatternGuide.DR[d], nc = c + PatternGuide.DC[d];
            if (nr >= 0 && nc >= 0 && nr < h.length && nc < h[0].length && h[nr][nc] >= h[r][c])   // reversed: go uphill
                climb(h, nr, nc, seen);
        }
    }

    public static void main(String[] args) {
        int[][] h = {{1, 2, 2, 3, 5}, {3, 2, 3, 4, 4}, {2, 4, 5, 3, 1}, {6, 7, 1, 4, 5}, {5, 1, 1, 2, 4}};
        System.out.println(brute(h) + "\n" + optimal(h));
    }
}
