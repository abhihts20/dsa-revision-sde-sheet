package a2z.m16_graphs.shortestpath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #419 Number of ways to arrive at destination
 * https://takeuforward.org/practice/dsa/number-of-ways-to-arrive-at-destination
 * =====================================================================================
 *
 * PROBLEM
 *   Connected undirected weighted roads. Count the shortest-time routes from 0 to n - 1,
 *   mod 1e9+7.
 *     n = 4, [[0,1,1],[0,2,1],[1,3,1],[2,3,1]]  ->  2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Run Dijkstra and carry ways[v] = number of shortest paths to v. When
 * relaxing u -> v:
 *   - strictly shorter: dist[v] = new, ways[v] = ways[u]   (old paths are no longer shortest)
 *   - equal:            ways[v] += ways[u]                 (another set of shortest paths)
 * This is correct because vertices are finalised in distance order, so ways[u] is final
 * when u is popped."
 * Use long for distances (weights can be up to 1e9).
 * =====================================================================================
 */
public class P419_NumberOfWaysToArrive {

    static final int MOD = 1_000_000_007;

    // =================================================================================
    // * APPROACH — Dijkstra with path counting
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dist = INF, ways = 0; dist[0] = 0, ways[0] = 1. Heap Dijkstra; skip stale entries.
    // ?    On a strictly better distance I overwrite ways[v] with ways[u] and push; on an equal
    // ?    distance I add ways[u] to ways[v] mod 1e9+7 (no push needed, dist didn't change).
    // ?    The answer is ways[n - 1]. O((V + E) log V)."
    //
    // * DRY RUN: pop 0: dist1=1 ways1=1 ; dist2=1 ways2=1 ; pop 1: dist3=2 ways3=1 ;
    //   pop 2: 1 + 1 == dist3 -> ways3 = 2 ; answer 2
    //
    // * COMPLEXITY: Time O((V + E) log V), Space O(V + E).
    // =================================================================================
    static int countPaths(int n, int[][] roads) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] r : roads) {
            adj.get(r[0]).add(new int[]{r[1], r[2]});
            adj.get(r[1]).add(new int[]{r[0], r[2]});
        }
        long[] dist = new long[n];
        Arrays.fill(dist, Long.MAX_VALUE);
        long[] ways = new long[n];
        dist[0] = 0;
        ways[0] = 1;
        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        pq.add(new long[]{0, 0});
        while (!pq.isEmpty()) {
            long[] top = pq.poll();
            int u = (int) top[1];
            if (top[0] > dist[u]) continue;
            for (int[] e : adj.get(u)) {
                int v = e[0];
                long nd = dist[u] + e[1];
                if (nd < dist[v]) {                  // strictly shorter: reset count
                    dist[v] = nd;
                    ways[v] = ways[u];
                    pq.add(new long[]{nd, v});
                } else if (nd == dist[v]) {          // another shortest way
                    ways[v] = (ways[v] + ways[u]) % MOD;
                }
            }
        }
        return (int) (ways[n - 1] % MOD);
    }

    public static void main(String[] args) {
        System.out.println(countPaths(4, new int[][]{{0, 1, 1}, {0, 2, 1}, {1, 3, 1}, {2, 3, 1}}));   // 2
        System.out.println(countPaths(7, new int[][]{{0, 6, 7}, {0, 1, 2}, {1, 2, 3}, {1, 3, 3}, {6, 3, 3}, {3, 5, 1}, {6, 5, 1}, {2, 5, 1}, {0, 4, 5}, {4, 6, 2}}));   // 4
    }
}
