package a2z.m16_graphs.shortestpath;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

/**
 * =====================================================================================
 * #415 Shortest Distance in a Binary Maze
 * https://takeuforward.org/practice/dsa/shortest-path-with-minimum-effort
 * =====================================================================================
 *
 * PROBLEM
 *   Move 4-directionally only through cells with value 1. Return the fewest steps from
 *   source to destination, or -1.
 *     [[1,1,0],[0,1,1],[0,0,1]], (0,0) -> (2,2)  ->  4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Unit-weight grid, so BFS is optimal. (Striver frames it as Dijkstra with a plain queue:
 *  since all edges are 1, the queue is already sorted by distance, so the PQ is
 *  unnecessary.) O(n*m)."
 * Edge cases: source == destination -> 0 ; source or destination is 0 -> -1.
 * =====================================================================================
 */
public class P415_ShortestDistanceBinaryMaze {

    private static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — Dijkstra with a priority queue (works, but log factor wasted)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Treat each move as weight 1 and run Dijkstra. Correct,
    // ?   O(n*m log(n*m))."
    //
    // * DRY RUN (grid = [[1,1,0], [0,1,1], [0,0,1]], from (0,0) to (2,2))
    //   Every step costs exactly 1, so the priority queue never reorders anything —
    //   it pops cells in the same sequence a plain queue would.
    //    poll dist | cell  | pushes
    //        0     | (0,0) | (0,1) at 1
    //        1     | (0,1) | (1,1) at 2
    //        2     | (1,1) | (1,2) at 3
    //        3     | (1,2) | (2,2) at 4
    //        4     | (2,2) | destination -> return 4
    //   -> 4.
    //   That is the point of the "works, but overkill" label: with uniform edge weights
    //   the heap's ordering work is wasted, and BFS gives the same answer in O(n*m)
    //   instead of O(n*m log(n*m)). Reach for Dijkstra only once the steps cost
    //   different amounts.
    //   The `if (c[0] > dist[...]) continue` line is still needed here — the queue can
    //   hold a stale, larger entry for a cell whose distance was improved after it was
    //   pushed.
    //
    // =================================================================================
    static int shortestDijkstra(int[][] g, int[] src, int[] dst) {
        int n = g.length, m = g[0].length;
        if (g[src[0]][src[1]] == 0 || g[dst[0]][dst[1]] == 0) return -1;
        int[][] dist = new int[n][m];
        for (int[] row : dist) Arrays.fill(row, Integer.MAX_VALUE);
        dist[src[0]][src[1]] = 0;
        java.util.PriorityQueue<int[]> pq = new java.util.PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[]{0, src[0], src[1]});
        while (!pq.isEmpty()) {
            int[] c = pq.poll();
            if (c[0] > dist[c[1]][c[2]]) continue;
            if (c[1] == dst[0] && c[2] == dst[1]) return c[0];
            for (int d = 0; d < 4; d++) {
                int r = c[1] + DR[d], cc = c[2] + DC[d];
                if (r >= 0 && cc >= 0 && r < n && cc < m && g[r][cc] == 1 && c[0] + 1 < dist[r][cc]) {
                    dist[r][cc] = c[0] + 1;
                    pq.add(new int[]{dist[r][cc], r, cc});
                }
            }
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: BFS
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "BFS from the source with distance 0. For each popped cell, every in-bounds
    // ?    neighbour that is 1 and has a larger recorded distance gets dist + 1 and is
    // ?    enqueued. The first time I pop or set the destination, that's the answer. O(n*m)."
    //
    // * DRY RUN: (0,0)d0 -> (0,1)d1 -> (1,1)d2 -> (1,2)d3 -> (2,2)d4 -> answer 4
    // * COMPLEXITY: Time O(n*m), Space O(n*m).
    // =================================================================================
    static int shortestBfs(int[][] g, int[] src, int[] dst) {
        int n = g.length, m = g[0].length;
        if (g[src[0]][src[1]] == 0 || g[dst[0]][dst[1]] == 0) return -1;
        if (src[0] == dst[0] && src[1] == dst[1]) return 0;
        int[][] dist = new int[n][m];
        for (int[] row : dist) Arrays.fill(row, -1);
        dist[src[0]][src[1]] = 0;
        Queue<int[]> q = new ArrayDeque<>();
        q.add(src);
        while (!q.isEmpty()) {
            int[] c = q.poll();
            for (int d = 0; d < 4; d++) {
                int r = c[0] + DR[d], cc = c[1] + DC[d];
                if (r >= 0 && cc >= 0 && r < n && cc < m && g[r][cc] == 1 && dist[r][cc] == -1) {
                    dist[r][cc] = dist[c[0]][c[1]] + 1;
                    if (r == dst[0] && cc == dst[1]) return dist[r][cc];   // early exit
                    q.add(new int[]{r, cc});
                }
            }
        }
        return -1;
    }

    public static void main(String[] args) {
        int[][] g = {{1, 1, 0}, {0, 1, 1}, {0, 0, 1}};
        System.out.println(shortestDijkstra(g, new int[]{0, 0}, new int[]{2, 2}) + " " + shortestBfs(g, new int[]{0, 0}, new int[]{2, 2}));   // 4 4
    }
}
