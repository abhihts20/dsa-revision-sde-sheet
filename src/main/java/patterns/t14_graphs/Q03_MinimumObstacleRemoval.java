package patterns.t14_graphs;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q03 Minimum Obstacle Removal to Reach Corner   PATTERN: 0-1 BFS
 * (LeetCode 2290)
 * =====================================================================================
 *
 * PROBLEM
 *   0 = empty, 1 = obstacle (removable). Move 4-directionally from (0,0) to (m-1,n-1).
 *   Minimum obstacles to remove.
 *     [[0,1,1],[1,1,0],[1,1,0]]  ->  2
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * A weighted shortest path where entering a cell costs its value: weights are ONLY 0 or 1.
 * Dijkstra works in O(E log V), but 0-1 BFS does it in O(V + E) with a DEQUE: a 0-edge
 * neighbour goes to the FRONT (same distance), a 1-edge neighbour to the BACK
 * (distance + 1). The deque stays sorted by distance, just like Dijkstra's heap.
 *
 * | Approach                                  | Time              | Space |
 * |-------------------------------------------|-------------------|-------|
 * | Better: Dijkstra with a priority queue    | O(nm log(nm))     | O(nm) |
 * | Optimal: 0-1 BFS with a deque             | O(nm)             | O(nm) |
 * (Plain BFS is WRONG here: it minimises steps, not obstacles.)
 * =====================================================================================
 */
public class Q03_MinimumObstacleRemoval {

    // =================================================================================
    // * APPROACH 1 — Dijkstra
    // =================================================================================
    static int dijkstra(int[][] g) {
        int n = g.length, m = g[0].length;
        int[][] dist = new int[n][m];
        for (int[] r : dist) Arrays.fill(r, Integer.MAX_VALUE);
        dist[0][0] = g[0][0];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[]{dist[0][0], 0, 0});
        while (!pq.isEmpty()) {
            int[] t = pq.poll();
            if (t[0] > dist[t[1]][t[2]]) continue;
            for (int d = 0; d < 4; d++) {
                int r = t[1] + PatternGuide.DR[d], c = t[2] + PatternGuide.DC[d];
                if (r < 0 || c < 0 || r >= n || c >= m) continue;
                int nd = t[0] + g[r][c];
                if (nd < dist[r][c]) { dist[r][c] = nd; pq.add(new int[]{nd, r, c}); }
            }
        }
        return dist[n - 1][m - 1];
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: 0-1 BFS
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dist = INF ; dist[start] = 0 ; deque [start]. Pop from the front. For each
    // ?    neighbour, the edge weight w = grid value. If dist + w improves it, update; push to
    // ?    the FRONT if w == 0, else to the BACK. Because the deque holds at most two distinct
    // ?    distances (d and d+1) in order, popping the front always gives the minimum, which
    // ?    is Dijkstra without the log. O(nm)."
    //
    // * DRY RUN: the start is free ; any route must cross at least two obstacles to reach the
    //   right column -> 2
    // * COMPLEXITY: Time O(n*m), Space O(n*m).
    // =================================================================================
    static int zeroOneBfs(int[][] g) {
        int n = g.length, m = g[0].length;
        int[][] dist = new int[n][m];
        for (int[] r : dist) Arrays.fill(r, Integer.MAX_VALUE);
        dist[0][0] = 0;
        Deque<int[]> dq = new ArrayDeque<>();
        dq.addFirst(new int[]{0, 0});
        while (!dq.isEmpty()) {
            int[] c = dq.pollFirst();
            for (int d = 0; d < 4; d++) {
                int r = c[0] + PatternGuide.DR[d], cc = c[1] + PatternGuide.DC[d];
                if (r < 0 || cc < 0 || r >= n || cc >= m) continue;
                int w = g[r][cc];
                if (dist[c[0]][c[1]] + w < dist[r][cc]) {
                    dist[r][cc] = dist[c[0]][c[1]] + w;
                    if (w == 0) dq.addFirst(new int[]{r, cc});   // same layer
                    else dq.addLast(new int[]{r, cc});           // next layer
                }
            }
        }
        return dist[n - 1][m - 1];
    }

    public static void main(String[] args) {
        int[][] a = {{0, 1, 1}, {1, 1, 0}, {1, 1, 0}}, b = {{0, 1, 0, 0, 0}, {0, 1, 0, 1, 0}, {0, 0, 0, 1, 0}};
        System.out.println(dijkstra(a) + " " + zeroOneBfs(a));   // 2 2
        System.out.println(dijkstra(b) + " " + zeroOneBfs(b));   // 0 0
    }
}
