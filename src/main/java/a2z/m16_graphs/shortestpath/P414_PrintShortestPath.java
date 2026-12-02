package a2z.m16_graphs.shortestpath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #414 Print Shortest Path
 * https://takeuforward.org/practice/dsa/print-shortest-path-
 * =====================================================================================
 *
 * PROBLEM
 *   Undirected weighted graph, vertices 1..n. Return [totalWeight, path...] of a shortest
 *   path from 1 to n, or [-1].
 *     n = 4, edges = [[1,2,2],[2,4,3],[1,3,1],[3,4,6]]  ->  [5, 1, 2, 4]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Dijkstra gives distances; to rebuild the path I store parent[v] = u whenever relaxing
 *  u -> v improves dist[v]. At the end I walk parent pointers from n back to 1 and reverse.
 *  O((V + E) log V) plus O(V) for the path."
 * =====================================================================================
 */
public class P414_PrintShortestPath {

    // =================================================================================
    // * APPROACH — Dijkstra + parent array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Standard heap Dijkstra from 1. parent[i] starts as i. Every successful relaxation
    // ?    sets parent[v] = u, so parent always points to the predecessor on the current best
    // ?    path. If dist[n] is infinity, return [-1]. Otherwise backtrack from n until
    // ?    parent[x] == x (that's the source), reverse, and prepend the weight."
    //
    // * DRY RUN: from 1: dist2=2 (p=1), dist3=1 (p=1) ; pop 3: dist4=7 (p=3) ; pop 2: dist4=5 (p=2)
    //   backtrack 4 -> 2 -> 1 -> reverse [1, 2, 4] -> [5, 1, 2, 4]
    //
    // * COMPLEXITY: Time O((V + E) log V), Space O(V + E).
    // =================================================================================
    static List<Integer> shortestPath(int n, int[][] edges) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) {
            adj.get(e[0]).add(new int[]{e[1], e[2]});
            adj.get(e[1]).add(new int[]{e[0], e[2]});
        }
        long[] dist = new long[n + 1];
        Arrays.fill(dist, Long.MAX_VALUE);
        int[] parent = new int[n + 1];
        for (int i = 0; i <= n; i++) parent[i] = i;
        dist[1] = 0;
        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        pq.add(new long[]{0, 1});
        while (!pq.isEmpty()) {
            long[] top = pq.poll();
            int u = (int) top[1];
            if (top[0] > dist[u]) continue;
            for (int[] e : adj.get(u)) {
                if (dist[u] + e[1] < dist[e[0]]) {
                    dist[e[0]] = dist[u] + e[1];
                    parent[e[0]] = u;                // remember where we came from
                    pq.add(new long[]{dist[e[0]], e[0]});
                }
            }
        }
        if (dist[n] == Long.MAX_VALUE) return List.of(-1);
        List<Integer> path = new ArrayList<>();
        for (int x = n; ; x = parent[x]) {
            path.add(x);
            if (parent[x] == x) break;               // reached source
        }
        Collections.reverse(path);
        path.add(0, (int) dist[n]);
        return path;
    }

    public static void main(String[] args) {
        System.out.println(shortestPath(4, new int[][]{{1, 2, 2}, {2, 4, 3}, {1, 3, 1}, {3, 4, 6}}));   // [5, 1, 2, 4]
        System.out.println(shortestPath(3, new int[][]{{1, 2, 2}}));                                    // [-1]
    }
}
