package a2z.m16_graphs.shortestpath;

import java.util.Arrays;

/**
 * =====================================================================================
 * #421 Floyd warshall algorithm
 * https://takeuforward.org/practice/dsa/floyd-warshall-algorithm
 * =====================================================================================
 *
 * PROBLEM
 *   Directed weighted adjacency matrix (-1 = no edge). Compute all-pairs shortest
 *   distances in place (keeping -1 for unreachable).
 *     [[0,1,43],[1,0,6],[-1,-1,0]]  ->  [[0,1,7],[1,0,6],[-1,-1,0]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "All-pairs options: run Dijkstra from every vertex, O(V * E log V), with no negative
 *  edges; or Floyd-Warshall, O(V^3), which handles negative edges and detects negative
 *  cycles (dist[i][i] < 0).
 *  Floyd-Warshall is DP: after processing intermediate vertex k, dist[i][j] is the shortest
 *  path using only intermediates from {0..k}:
 *     dist[i][j] = min(dist[i][j], dist[i][k] + dist[k][j])."
 * The k loop MUST be outermost.
 * =====================================================================================
 */
public class P421_FloydWarshall {

    // =================================================================================
    // * APPROACH 1 — Dijkstra from every source (no negative weights)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each source run O(V^2) array Dijkstra on the matrix:
    // ?   O(V^3) total, the same as Floyd here but it can't handle negatives."
    //
    // * DRY RUN (matrix = [[0,1,43], [1,0,6], [-1,-1,0]], where -1 means no edge)
    //   Dijkstra is run once per source, each time producing one row of the result.
    //    source | resulting row
    //      0    | [0, 1, 7]     0 -> 1 costs 1, then 1 -> 2 costs 6, so 7 beats 43
    //      1    | [1, 0, 6]
    //      2    | [-1, -1, 0]   vertex 2 has no outgoing edges
    //   -> [[0,1,7], [1,0,6], [-1,-1,0]], the same matrix Floyd-Warshall produces.
    //   Both are O(V^3) here, since this Dijkstra is the O(V^2) array variant run V
    //   times. The real difference is negative weights: Dijkstra silently returns wrong
    //   answers on them, while Floyd-Warshall handles them and can even detect a
    //   negative cycle (a negative value appearing on the diagonal).
    //   Unreachable stays -1 rather than MAX_VALUE so the output matches the input's
    //   own convention for "no edge".
    //
    // =================================================================================
    static int[][] allPairsDijkstra(int[][] matrix) {
        int n = matrix.length;
        int[][] res = new int[n][n];
        for (int s = 0; s < n; s++) {
            int[] dist = new int[n];
            Arrays.fill(dist, Integer.MAX_VALUE);
            dist[s] = 0;
            boolean[] done = new boolean[n];
            for (int it = 0; it < n; it++) {
                int u = -1;
                for (int i = 0; i < n; i++) if (!done[i] && dist[i] != Integer.MAX_VALUE && (u == -1 || dist[i] < dist[u])) u = i;
                if (u == -1) break;
                done[u] = true;
                for (int v = 0; v < n; v++)
                    if (matrix[u][v] != -1 && dist[u] + matrix[u][v] < dist[v]) dist[v] = dist[u] + matrix[u][v];
            }
            for (int v = 0; v < n; v++) res[s][v] = dist[v] == Integer.MAX_VALUE ? -1 : dist[v];
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — Floyd-Warshall
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Replace -1 with a large INF. For each intermediate k, then each i, then each j,
    // ?    relax via k. Convert INF back to -1. Three nested loops: O(V^3) time, O(1) extra
    // ?    space (in place). If any dist[i][i] < 0 afterwards, there's a negative cycle."
    //
    // * DRY RUN
    //   k=0: dist[1][2] = min(6, 1 + 43) = 6
    //   k=1: dist[0][2] = min(43, dist[0][1] + dist[1][2] = 1 + 6) = 7
    //   k=2: row 2 is unreachable, nothing changes -> [[0,1,7],[1,0,6],[-1,-1,0]]
    //
    // * COMPLEXITY: Time O(V^3), Space O(1) extra.
    // =================================================================================
    static void floydWarshall(int[][] m) {
        int n = m.length, INF = (int) 1e9;
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (m[i][j] == -1) m[i][j] = INF;
        for (int k = 0; k < n; k++)                  // intermediate vertex (outermost!)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (m[i][k] != INF && m[k][j] != INF && m[i][k] + m[k][j] < m[i][j])
                        m[i][j] = m[i][k] + m[k][j];
        for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) if (m[i][j] == INF) m[i][j] = -1;
    }

    public static void main(String[] args) {
        int[][] m = {{0, 1, 43}, {1, 0, 6}, {-1, -1, 0}};
        System.out.println(Arrays.deepToString(allPairsDijkstra(m)));
        floydWarshall(m);
        System.out.println(Arrays.deepToString(m));   // [[0,1,7],[1,0,6],[-1,-1,0]]
    }
}
