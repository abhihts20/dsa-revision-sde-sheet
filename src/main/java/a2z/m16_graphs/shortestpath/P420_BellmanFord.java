package a2z.m16_graphs.shortestpath;

import java.util.Arrays;

/**
 * =====================================================================================
 * #420 Bellman ford algorithm
 * https://takeuforward.org/practice/dsa/bellman-ford-algorithm
 * =====================================================================================
 *
 * PROBLEM
 *   Directed weighted graph (negative weights allowed). Shortest distances from S (1e8 for
 *   unreachable), or [-1] if a negative cycle exists.
 *     V = 3, [[0,1,5],[1,2,-2],[0,2,4]], S = 0  ->  [0, 5, 3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Dijkstra fails with negative edges. Bellman-Ford relaxes ALL edges V - 1 times.
 *  Why V - 1? A shortest path without cycles has at most V - 1 edges, and after round i
 *  every shortest path using <= i edges is correct. Then one extra round: if anything still
 *  improves, there's a negative cycle reachable from S. O(V * E)."
 * Optimisation: stop early when a round makes no update. (SPFA is a queue-based variant.)
 * Works for undirected graphs only if you add both directions, and any negative undirected
 * edge already forms a negative cycle.
 * =====================================================================================
 */
public class P420_BellmanFord {

    static final int INF = (int) 1e8;

    // =================================================================================
    // * APPROACH — Bellman-Ford with early exit + negative-cycle check
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dist = 1e8, dist[S] = 0. Repeat V - 1 times: for each edge (u, v, w), if dist[u] is
    // ?    reachable and dist[u] + w < dist[v], update. If a full round changes nothing I can
    // ?    stop. Then do one more pass; any improvement proves a negative cycle, so return [-1]."
    //
    // * DRY RUN
    //   round 1: 0->1: 5 ; 1->2: 5-2=3 ; 0->2: 4 no improvement -> [0,5,3]
    //   round 2: no change -> early stop ; check pass: no change -> [0, 5, 3]
    //
    // WHY IT WORKS: induction on the number of edges in the shortest path.
    // * COMPLEXITY: Time O(V * E), Space O(V).
    // =================================================================================
    static int[] bellmanFord(int V, int[][] edges, int S) {
        int[] dist = new int[V];
        Arrays.fill(dist, INF);
        dist[S] = 0;
        for (int round = 1; round <= V - 1; round++) {
            boolean changed = false;
            for (int[] e : edges) {
                if (dist[e[0]] != INF && dist[e[0]] + e[2] < dist[e[1]]) {
                    dist[e[1]] = dist[e[0]] + e[2];
                    changed = true;
                }
            }
            if (!changed) break;                     // already optimal
        }
        for (int[] e : edges) {                      // V-th relaxation
            if (dist[e[0]] != INF && dist[e[0]] + e[2] < dist[e[1]]) return new int[]{-1};   // negative cycle
        }
        return dist;
    }

    public static void main(String[] args) {
        System.out.println(Arrays.toString(bellmanFord(3, new int[][]{{0, 1, 5}, {1, 2, -2}, {0, 2, 4}}, 0)));   // [0, 5, 3]
        System.out.println(Arrays.toString(bellmanFord(3, new int[][]{{0, 1, 1}, {1, 2, -2}, {2, 1, 1}}, 0)));   // [-1]
    }
}
