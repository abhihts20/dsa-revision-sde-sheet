package a2z.m16_graphs.traversal;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * =====================================================================================
 * #396 Number of enclaves
 * https://takeuforward.org/practice/dsa/number-of-enclaves
 * =====================================================================================
 *
 * PROBLEM
 *   Grid of 1 (land) / 0 (sea). Count land cells from which you can NOT walk off the
 *   boundary using 4-directional moves over land.
 *     [[0,0,0,0],[0,1,1,0],[0,0,0,0],[1,1,0,0]]  ->  2
 *     (the middle pair is enclosed; the bottom pair touches the border)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * CLARIFY: 4-directional only? Can I modify the grid? (I'll use a visited array.)
 *
 * BRUTE: from every land cell run a BFS to check whether it can reach the border:
 *   O((n*m)^2).
 * OPTIMAL ("reverse thinking"): instead of asking "can this cell escape?", start from the
 *   BORDER. Every land cell reachable from a border land cell can escape. Multi-source BFS
 *   from all border land cells marks them; the answer is the land cells left unmarked.
 *   O(n*m).
 *
 * KEY INSIGHT: "Escape-ability is symmetric: a cell can reach the border iff the border can
 * reach it. So one flood from the border answers the question for every cell at once."
 * PATTERN: "Regions not connected to the boundary" (enclaves, surrounded regions) means
 * flooding from the boundary.
 *
 * | Approach                 | Time         | Space   |
 * |--------------------------|--------------|---------|
 * | BFS from each land cell  | O((n*m)^2)   | O(n*m)  |
 * | Multi-source from border | O(n*m)       | O(n*m)  |
 * =====================================================================================
 */
public class P396_NumberOfEnclaves {

    private static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — BRUTE: BFS from every land cell to test escape
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each land cell I BFS over land and see if I ever step on a border cell. If not,
    // ?    it's an enclave cell. Each BFS can touch the whole grid, so O((n*m)^2)."
    // ! BOTTLENECK -> NEXT STEP: cells of the same island repeat the same BFS. Flip the
    // !   question and flood once from the border.
    //
    // * DRY RUN (grid = [[0,0,0,0], [0,1,1,0], [0,0,0,0], [1,1,0,0]])
    //   Every land cell gets its OWN BFS, asking "can I reach the border from here?".
    //   A cell already on the border answers yes immediately.
    //    land cell | BFS reaches                  | canEscape | counted ?
    //    (1,1)     | (1,1), (1,2) then stuck      | false     | yes
    //    (1,2)     | (1,2), (1,1) then stuck      | false     | yes
    //    (3,0)     | on the border already        | true      | no
    //    (3,1)     | on the border already        | true      | no
    //   -> 2.
    //   The waste is visible: (1,1) and (1,2) are the same island, so the second BFS
    //   re-walks exactly the cells the first one did, and on a large island every one of
    //   its cells repeats the same flood. Flooding ONCE inward from the border and
    //   counting whatever is left turns this into a single O(n*m) pass.
    //
    // =================================================================================
    static int enclavesBrute(int[][] grid) {
        int n = grid.length, m = grid[0].length, count = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                if (grid[i][j] == 1 && !canEscape(grid, i, j)) count++;
        return count;
    }

    private static boolean canEscape(int[][] g, int sr, int sc) {
        int n = g.length, m = g[0].length;
        boolean[][] vis = new boolean[n][m];
        Queue<int[]> q = new ArrayDeque<>();
        q.add(new int[]{sr, sc});
        vis[sr][sc] = true;
        while (!q.isEmpty()) {
            int[] c = q.poll();
            if (c[0] == 0 || c[1] == 0 || c[0] == n - 1 || c[1] == m - 1) return true;   // on border
            for (int d = 0; d < 4; d++) {
                int r = c[0] + DR[d], cc = c[1] + DC[d];
                if (r >= 0 && cc >= 0 && r < n && cc < m && g[r][cc] == 1 && !vis[r][cc]) {
                    vis[r][cc] = true;
                    q.add(new int[]{r, cc});
                }
            }
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: multi-source BFS from border land
    // =================================================================================
    // ? INTUITION
    // ?   Any land touching the border escapes, and so does anything connected to it. Mark
    // ?   all of those in one sweep; what's left is trapped.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I push every land cell on the border into a queue and mark it visited. Then I run a
    // ?    BFS over 4-neighbours that are land and unvisited, marking them. At the end every
    // ?    marked cell can escape, so I count land cells that are NOT marked. Every cell is
    // ?    enqueued at most once, so it's O(n*m) time and space."
    //
    // * ALGORITHM
    //   1. For every border cell with value 1: mark it and enqueue it.
    //   2. BFS: pop; for each 4-neighbour that is land and unvisited, mark it and enqueue it.
    //   3. Count cells with grid = 1 and not visited.
    //
    // * DRY RUN (example)
    //   border land: (3,0), (3,1) -> marked; BFS from them finds no new land.
    //   unmarked land: (1,1), (1,2) -> answer 2
    //
    // WHY IT WORKS: reachability over undirected adjacency is symmetric, so "cell reaches
    //   border" equals "border reaches cell".
    // ! EDGE CASES: all water -> 0 ; 1-row or 1-column grid -> every cell is border -> 0.
    // * COMPLEXITY: Time O(n*m*4), Space O(n*m).
    // =================================================================================
    static int enclaves(int[][] grid) {
        int n = grid.length, m = grid[0].length;
        boolean[][] vis = new boolean[n][m];
        Queue<int[]> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                boolean border = i == 0 || j == 0 || i == n - 1 || j == m - 1;
                if (border && grid[i][j] == 1) {     // seed: border land
                    vis[i][j] = true;
                    q.add(new int[]{i, j});
                }
            }
        }
        while (!q.isEmpty()) {
            int[] c = q.poll();
            for (int d = 0; d < 4; d++) {
                int r = c[0] + DR[d], cc = c[1] + DC[d];
                if (r >= 0 && cc >= 0 && r < n && cc < m && grid[r][cc] == 1 && !vis[r][cc]) {
                    vis[r][cc] = true;               // connected to border -> escapes
                    q.add(new int[]{r, cc});
                }
            }
        }
        int count = 0;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                if (grid[i][j] == 1 && !vis[i][j]) count++;   // trapped land
        return count;
    }

    public static void main(String[] args) {
        int[][] g = {{0, 0, 0, 0}, {0, 1, 1, 0}, {0, 0, 0, 0}, {1, 1, 0, 0}};
        System.out.println(enclavesBrute(g) + " " + enclaves(g));   // 2 2
    }
}
