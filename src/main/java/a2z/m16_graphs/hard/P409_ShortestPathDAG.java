package a2z.m16_graphs.hard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * #409 Shortest path in DAG
 * https://takeuforward.org/practice/dsa/shortest-path-in-dag
 * =====================================================================================
 *
 * PROBLEM
 *   Weighted DAG; shortest distance from 0 to every vertex (-1 if unreachable).
 *     N = 4, edges = [[0,1,3],[0,2,1],[2,1,1],[1,3,2]]  ->  [0, 2, 1, 4]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "In a DAG, if I relax vertices in TOPOLOGICAL order, then by the time I
 * process u, every edge INTO u has already been relaxed, so dist[u] is final. One pass
 * over all edges suffices: O(V + E). It even works with negative weights, which
 * Dijkstra can't handle."
 *
 * | Approach                     | Time            | Notes                      |
 * |------------------------------|-----------------|----------------------------|
 * | Bellman-Ford                 | O(V * E)        | general, ignores DAG-ness  |
 * | Dijkstra                     | O(E log V)      | needs non-negative weights |
 * | Topo order + relax           | O(V + E)        | optimal for DAGs           |
 * =====================================================================================
 */
public class P409_ShortestPathDAG {

    static final int INF = Integer.MAX_VALUE;

    // =================================================================================
    // * APPROACH 1 — Bellman-Ford style: relax all edges V - 1 times
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Without using the DAG property, relaxing every edge V - 1
    // ?   times guarantees shortest paths (each pass extends correct paths by one edge).
    // ?   O(V*E)."
    //
    // * DRY RUN (N = 4, edges 0->1 (3), 0->2 (1), 2->1 (1), 1->3 (2), source 0)
    //   Bellman-Ford ignores the DAG structure entirely and just relaxes every edge
    //   N - 1 = 3 times.
    //    round | relaxations                        | dist
    //      1   | 1 -> 3, 2 -> 1, 1 -> 2, 3 -> 4     | [0, 2, 1, 4]
    //      2   | nothing changes                    | [0, 2, 1, 4]
    //      3   | nothing changes                    | [0, 2, 1, 4]
    //   -> [0, 2, 1, 4].
    //   Round 1 happened to settle everything because the edge list is in a convenient
    //   order: 0->2 was relaxed before 2->1, so vertex 1 improved from 3 to 2 within the
    //   same round. Reorder the list and more rounds would be needed — the algorithm
    //   cannot rely on that and so always runs all N - 1.
    //   For a DAG this is wasteful: one topological order lets each edge be relaxed
    //   exactly ONCE, giving O(V + E) against this O(V * E). Bellman-Ford's generality
    //   (negative weights, no ordering needed) buys nothing here, because a DAG can
    //   always be ordered.
    //
    // =================================================================================
    static int[] shortestBellman(int N, int[][] edges) {
        int[] dist = new int[N];
        Arrays.fill(dist, INF);
        dist[0] = 0;
        for (int i = 0; i < N - 1; i++)
            for (int[] e : edges)
                if (dist[e[0]] != INF && dist[e[0]] + e[2] < dist[e[1]]) dist[e[1]] = dist[e[0]] + e[2];
        for (int i = 0; i < N; i++) if (dist[i] == INF) dist[i] = -1;
        return dist;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: topological sort, then relax in that order
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First I get a topological order with DFS and a stack. dist[0] = 0, everything else
    // ?    infinity. Then I pop vertices in topo order; for a reachable u, I relax every
    // ?    outgoing edge: dist[v] = min(dist[v], dist[u] + w). Since all predecessors of u
    // ?    come before u, dist[u] is final when I use it. Finally, unreachable vertices become
    // ?    -1. O(V + E)."
    //
    // * DRY RUN: topo order 0, 2, 1, 3
    //   u=0: dist1=3, dist2=1 ; u=2: dist1=min(3, 1+1)=2 ; u=1: dist3=2+2=4 ; u=3 -> [0,2,1,4]
    //
    // * COMPLEXITY: Time O(V + E), Space O(V + E).
    // =================================================================================
    static int[] shortestTopo(int N, int[][] edges) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < N; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) adj.get(e[0]).add(new int[]{e[1], e[2]});
        boolean[] vis = new boolean[N];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < N; i++) if (!vis[i]) topo(i, adj, vis, st);
        int[] dist = new int[N];
        Arrays.fill(dist, INF);
        dist[0] = 0;
        while (!st.isEmpty()) {
            int u = st.pop();
            if (dist[u] == INF) continue;            // unreachable from source
            for (int[] e : adj.get(u)) {
                if (dist[u] + e[1] < dist[e[0]]) dist[e[0]] = dist[u] + e[1];   // relax
            }
        }
        for (int i = 0; i < N; i++) if (dist[i] == INF) dist[i] = -1;
        return dist;
    }

    private static void topo(int u, List<List<int[]>> adj, boolean[] vis, Deque<Integer> st) {
        vis[u] = true;
        for (int[] e : adj.get(u)) if (!vis[e[0]]) topo(e[0], adj, vis, st);
        st.push(u);
    }

    public static void main(String[] args) {
        int[][] e = {{0, 1, 3}, {0, 2, 1}, {2, 1, 1}, {1, 3, 2}};
        System.out.println(Arrays.toString(shortestBellman(4, e)) + " " + Arrays.toString(shortestTopo(4, e)));   // [0,2,1,4]
    }
}
