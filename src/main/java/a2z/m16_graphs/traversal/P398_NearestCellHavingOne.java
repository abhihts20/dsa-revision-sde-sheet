package a2z.m16_graphs.traversal;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

/**
 * =====================================================================================
 * #398 Distance of nearest cell having one
 * https://takeuforward.org/practice/dsa/distance-of-nearest-cell-having-one
 * =====================================================================================
 *
 * PROBLEM
 *   For every cell of a binary grid, the Manhattan / 4-step distance to the nearest 1.
 *     [[0,0,0],[0,1,0],[0,0,0]]  ->  [[2,1,2],[1,0,1],[2,1,2]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: for every cell, compare with every 1: O((n*m)^2).
 * BETTER/OPTIMAL 1: multi-source BFS from all 1s (distance 0): O(n*m).
 * OPTIMAL 2: two-pass DP: the nearest 1 lies up/left or down/right. A top-left pass then
 *   a bottom-right pass, O(n*m) with no queue.
 *
 * KEY INSIGHT: "Don't BFS from each 0 to find a 1. Reverse it: start from ALL 1s at once,
 * and the first time BFS reaches a cell is its distance to the nearest 1."
 *
 * | Approach            | Time        | Space          |
 * |---------------------|-------------|----------------|
 * | Pairwise            | O((n*m)^2)  | O(1) extra     |
 * | Multi-source BFS    | O(n*m)      | O(n*m)         |
 * | Two-pass DP         | O(n*m)      | O(1) extra     |
 * =====================================================================================
 */
public class P398_NearestCellHavingOne {

    private static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — BRUTE: compare each cell with every 1
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Collect all 1-positions; for each cell, take the min
    // ?   |dr| + |dc| over them. On an obstacle-free grid the Manhattan distance equals the
    // ?   BFS distance. O((n*m)^2)."
    //
    // * DRY RUN (grid = [[0,0,0], [0,1,0], [0,0,0]], the single 1 at (1,1))
    //   For every cell, the entire grid is scanned for 1s and the smallest Manhattan
    //   distance |a-i| + |b-j| is kept.
    //    cell  | distance to the only 1 at (1,1) | res
    //    (0,0) | |1-0| + |1-0| = 2               |  2
    //    (0,1) | |1-0| + |1-1| = 1               |  1
    //    (1,1) | 0                               |  0
    //    (2,2) | |1-2| + |1-2| = 2               |  2
    //   -> [[2,1,2], [1,0,1], [2,1,2]].
    //   Each of the n*m cells scans all n*m cells, so this is O((n*m)^2) — 81 distance
    //   computations on a 3x3 grid, and over a trillion on a 1000x1000 one.
    //   It is also only correct because movement is unobstructed: Manhattan distance is
    //   the true shortest path here, but add a wall and the formula breaks while the BFS
    //   version keeps working.
    //
    // =================================================================================
    static int[][] nearestBrute(int[][] grid) {
        int n = grid.length, m = grid[0].length;
        int[][] res = new int[n][m];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++) {
                int best = Integer.MAX_VALUE;
                for (int a = 0; a < n; a++)
                    for (int b = 0; b < m; b++)
                        if (grid[a][b] == 1) best = Math.min(best, Math.abs(a - i) + Math.abs(b - j));
                res[i][j] = best;
            }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: multi-source BFS from every 1
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I put every 1 in the queue with distance 0 and mark it visited. Then a standard
    // ?    BFS: when I pop a cell at distance d, each unvisited neighbour gets d + 1 and is
    // ?    enqueued. Because BFS explores in increasing distance and all 1s start together,
    // ?    the first time a cell is reached is its distance to the nearest 1. O(n*m)."
    //
    // * DRY RUN (single 1 at the centre)
    //   level 0: (1,1) ; level 1: (0,1),(2,1),(1,0),(1,2) ; level 2: the four corners.
    //
    // * COMPLEXITY: Time O(n*m), Space O(n*m).
    // =================================================================================
    static int[][] nearestBfs(int[][] grid) {
        int n = grid.length, m = grid[0].length;
        int[][] dist = new int[n][m];
        boolean[][] vis = new boolean[n][m];
        Queue<int[]> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                if (grid[i][j] == 1) { vis[i][j] = true; q.add(new int[]{i, j}); }
        while (!q.isEmpty()) {
            int[] c = q.poll();
            for (int d = 0; d < 4; d++) {
                int r = c[0] + DR[d], cc = c[1] + DC[d];
                if (r >= 0 && cc >= 0 && r < n && cc < m && !vis[r][cc]) {
                    vis[r][cc] = true;
                    dist[r][cc] = dist[c[0]][c[1]] + 1;   // one step further than parent
                    q.add(new int[]{r, cc});
                }
            }
        }
        return dist;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (no queue): two-pass DP
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Any shortest path to the nearest 1 first goes in one vertical and one horizontal
    // ?    direction. Pass 1, top-left to bottom-right: dist = 0 for 1s, else
    // ?    min(top, left) + 1. Pass 2, bottom-right to top-left: dist = min(dist,
    // ?    bottom + 1, right + 1). Together they cover all four quadrants. O(n*m), with no
    // ?    extra space beyond the output."
    //
    // * DRY RUN (grid = [[0,0,0], [0,1,0], [0,0,0]])
    //   Two sweeps, each allowed to look only BACKWARD along its direction, together
    //   cover all four neighbours. INF is set to n + m, which exceeds any real distance
    //   in the grid and so can never win a min().
    //   Forward pass (top-left to bottom-right), looking up and left:
    //     [6, 6, 6]      row 0 sees nothing above or left of it, so it stays INF = 6
    //     [6, 0, 1]      (1,1) is a 1 -> 0 ; (1,2) takes 0 + 1
    //     [6, 1, 2]      (2,1) takes 0 + 1 ; (2,2) takes 1 + 1
    //   Backward pass (bottom-right to top-left), looking down and right:
    //     [2, 1, 2]      (0,1) takes dist[1][1] + 1 = 1 from below; (0,0) and (0,2)
    //                    then take their neighbour in that row, 1 + 1 = 2
    //     [1, 0, 1]      (1,0) takes dist[1][1] + 1 = 1
    //     [2, 1, 2]
    //   -> [[2,1,2], [1,0,1], [2,1,2]], matching BFS, in O(n*m) with no queue.
    //   Two passes suffice because any shortest Manhattan path can be split into a
    //   "up/left only" leg and a "down/right only" leg; each pass propagates one of
    //   them. This is the standard two-pass distance transform, and it works ONLY for
    //   obstacle-free Manhattan distance — with walls, use the BFS.
    //
    // * COMPLEXITY: Time O(n*m), Space O(1) extra.
    // =================================================================================
    static int[][] nearestDp(int[][] grid) {
        int n = grid.length, m = grid[0].length, INF = n + m;   // larger than any real distance
        int[][] dist = new int[n][m];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++) {
                if (grid[i][j] == 1) { dist[i][j] = 0; continue; }
                dist[i][j] = INF;
                if (i > 0) dist[i][j] = Math.min(dist[i][j], dist[i - 1][j] + 1);
                if (j > 0) dist[i][j] = Math.min(dist[i][j], dist[i][j - 1] + 1);
            }
        for (int i = n - 1; i >= 0; i--)
            for (int j = m - 1; j >= 0; j--) {
                if (i < n - 1) dist[i][j] = Math.min(dist[i][j], dist[i + 1][j] + 1);
                if (j < m - 1) dist[i][j] = Math.min(dist[i][j], dist[i][j + 1] + 1);
            }
        return dist;
    }

    public static void main(String[] args) {
        int[][] g = {{0, 0, 0}, {0, 1, 0}, {0, 0, 0}};
        System.out.println(Arrays.deepToString(nearestBrute(g)));
        System.out.println(Arrays.deepToString(nearestBfs(g)));
        System.out.println(Arrays.deepToString(nearestDp(g)));   // [[2,1,2],[1,0,1],[2,1,2]]
    }
}
