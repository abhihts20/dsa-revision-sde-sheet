package a2z.m16_graphs.hard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #410 Shortest path in undirected graph with unit weights
 * https://takeuforward.org/practice/dsa/shortest-path-in-undirected-graph-with-unit-weights
 * =====================================================================================
 *
 * PROBLEM
 *   Undirected, every edge weight 1. Shortest distance from 0 to all (-1 if unreachable).
 *     N = 5, edges = [[0,1],[1,2],[0,3],[3,2]]  ->  [0, 1, 2, 1, -1]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "With unit weights, BFS IS the shortest-path algorithm: it discovers vertices in
 *  non-decreasing order of number of edges, so the first discovery is the shortest.
 *  O(V + E). DFS does NOT work (it can find a longer path first). Dijkstra works but costs
 *  O(E log V) for no gain."
 * =====================================================================================
 */
public class P410_ShortestPathUnitWeights {

    // =================================================================================
    // * APPROACH 1 — DFS exploring all paths with distance pruning (illustrates why BFS wins)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A DFS that updates dist[v] whenever it finds a shorter path and re-explores from v
    // ?    does reach the right answer, but it may revisit vertices many times, which is
    // ?    exponential in the worst case. That's why BFS is preferred."
    // =================================================================================
    static int[] shortestDfs(int N, int[][] edges) {
        List<List<Integer>> adj = adjacency(N, edges);
        int[] dist = new int[N];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dfs(0, 0, adj, dist);
        for (int i = 0; i < N; i++) if (dist[i] == Integer.MAX_VALUE) dist[i] = -1;
        return dist;
    }

    private static void dfs(int u, int d, List<List<Integer>> adj, int[] dist) {
        if (d >= dist[u]) return;                    // not an improvement
        dist[u] = d;
        for (int v : adj.get(u)) dfs(v, d + 1, adj, dist);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: BFS
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dist[] = infinity, dist[0] = 0, queue [0]. Pop u; for each neighbour v with
    // ?    dist[v] still infinity, set dist[v] = dist[u] + 1 and enqueue it. The infinity
    // ?    check doubles as the visited array. Unreached vertices become -1. O(V + E)."
    //
    // * DRY RUN: 0 -> dist1=1, dist3=1 ; 1 -> dist2=2 ; 3 -> 2 already set ; 2 ; 4 never -> -1
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    static int[] shortestBfs(int N, int[][] edges) {
        List<List<Integer>> adj = adjacency(N, edges);
        int[] dist = new int[N];
        Arrays.fill(dist, -1);
        dist[0] = 0;
        Queue<Integer> q = new ArrayDeque<>();
        q.add(0);
        while (!q.isEmpty()) {
            int u = q.poll();
            for (int v : adj.get(u)) {
                if (dist[v] == -1) {                 // first discovery = shortest
                    dist[v] = dist[u] + 1;
                    q.add(v);
                }
            }
        }
        return dist;
    }

    private static List<List<Integer>> adjacency(int N, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < N; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        return adj;
    }

    public static void main(String[] args) {
        int[][] e = {{0, 1}, {1, 2}, {0, 3}, {3, 2}};
        System.out.println(Arrays.toString(shortestDfs(5, e)) + " " + Arrays.toString(shortestBfs(5, e)));   // [0,1,2,1,-1]
    }
}
