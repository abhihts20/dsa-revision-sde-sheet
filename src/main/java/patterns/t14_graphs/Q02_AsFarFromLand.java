package patterns.t14_graphs;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * =====================================================================================
 * Q02 As Far from Land as Possible          PATTERN: multi-source BFS
 * (LeetCode 1162)
 * =====================================================================================
 *
 * PROBLEM
 *   0 = water, 1 = land. Find the water cell whose distance (Manhattan) to the NEAREST land
 *   is maximal; return that distance, or -1 if there's no land or no water.
 *     [[1,0,1],[0,0,0],[1,0,1]]  ->  2   (the centre)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Distance to the NEAREST of many sources" means multi-source BFS: push ALL land cells at
 * distance 0. The BFS layer index when the last water cell is reached is the answer.
 *
 * | Approach                                | Time          | Space |
 * |-----------------------------------------|---------------|-------|
 * | Brute: for each water, scan all land    | O((nm)^2)     | O(1)  |
 * | Better: BFS from each water cell        | O((nm)^2)     | O(nm) |
 * | Optimal: one multi-source BFS           | O(nm)         | O(nm) |
 * =====================================================================================
 */
public class Q02_AsFarFromLand {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int[][] g) {
        int n = g.length, best = -1;
        boolean anyLand = false;
        for (int[] row : g) for (int v : row) if (v == 1) anyLand = true;
        if (!anyLand) return -1;
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                if (g[i][j] == 1) continue;
                int near = Integer.MAX_VALUE;
                for (int a = 0; a < n; a++)
                    for (int b = 0; b < n; b++) if (g[a][b] == 1) near = Math.min(near, Math.abs(a - i) + Math.abs(b - j));
                best = Math.max(best, near);
            }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: multi-source BFS from all land
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I enqueue every land cell with distance 0. If there's no land or no water, return
    // ?    -1. Then BFS level by level: each water cell gets its distance the first time it's
    // ?    reached, which is its distance to the nearest land (all sources expand at the
    // ?    same pace). The distance of the last cell dequeued is the maximum. O(n^2) for an
    // ?    n x n grid."
    //
    // * DRY RUN: four corners at 0 ; the edge midpoints at 1 ; the centre at 2 -> 2
    // * COMPLEXITY: Time O(nm), Space O(nm).
    // =================================================================================
    static int optimal(int[][] g) {
        int n = g.length;
        int[][] dist = new int[n][n];
        Queue<int[]> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++) {
                if (g[i][j] == 1) q.add(new int[]{i, j});
                else dist[i][j] = -1;
            }
        if (q.isEmpty() || q.size() == n * n) return -1;
        int last = 0;
        while (!q.isEmpty()) {
            int[] c = q.poll();
            last = dist[c[0]][c[1]];
            for (int d = 0; d < 4; d++) {
                int r = c[0] + PatternGuide.DR[d], cc = c[1] + PatternGuide.DC[d];
                if (r >= 0 && cc >= 0 && r < n && cc < n && dist[r][cc] == -1) {
                    dist[r][cc] = dist[c[0]][c[1]] + 1;
                    q.add(new int[]{r, cc});
                }
            }
        }
        return last;
    }

    public static void main(String[] args) {
        int[][] a = {{1, 0, 1}, {0, 0, 0}, {1, 0, 1}}, b = {{1, 0, 0}, {0, 0, 0}, {0, 0, 0}};
        System.out.println(brute(a) + " " + optimal(a));   // 2 2
        System.out.println(brute(b) + " " + optimal(b));   // 4 4
    }
}
