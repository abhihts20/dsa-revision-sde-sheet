package patterns.t14_graphs;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * =====================================================================================
 * PATTERN GUIDE — GRAPHS
 * =====================================================================================
 *
 * STEP 0 is always: "what are the NODES and EDGES?" Grids (cells, 4/8 neighbours), words
 * (one-letter edits), states (lock combinations), prerequisites (directed edges).
 *
 * | # | Pattern                       | Signal                                            | Cost            |
 * |---|-------------------------------|---------------------------------------------------|-----------------|
 * | 1 | DFS / flood fill              | connected components, islands, reachability      | O(V + E)        |
 * | 2 | BFS (shortest, unit weights)  | min steps / moves / transformations              | O(V + E)        |
 * | 3 | Multi-source BFS              | distance to NEAREST of many sources, spreading   | O(V + E)        |
 * |   | (and REVERSE thinking)        | (rot, fire) ; "which cells can reach the border/ |                 |
 * |   |                               | ocean" -> BFS from the targets instead           |                 |
 * | 4 | 0-1 BFS                       | edge weights only 0 or 1 (free moves vs cost 1)  | O(V + E), deque |
 * | 5 | Dijkstra                      | non-negative weights, min cost / min max-edge    | O(E log V)      |
 * | 6 | Topological sort (Kahn)       | prerequisites, ordering, DAG DP, cycle check     | O(V + E)        |
 * | 7 | Union-Find (DSU)              | dynamic connectivity, redundant edge, grouping,  | ~O(α) per op    |
 * |   |                               | Kruskal MST, "are a and b connected?"            |                 |
 * | 8 | Bipartite / 2-colouring       | split into two groups with conflicts             | O(V + E)        |
 *
 * WHERE THESE APPEAR IN THE SHEET: #391-#435 cover every pattern above (a2z.m16_graphs).
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Pacific Atlantic Water Flow          -> reverse multi-source DFS/BFS from the oceans
 *   Q02 As Far from Land as Possible         -> multi-source BFS
 *   Q03 Minimum Obstacle Removal             -> 0-1 BFS (vs Dijkstra)
 *   Q04 Redundant Connection                 -> union-find
 *   Q05 Parallel Courses (min semesters)     -> topological sort by levels
 *   Q06 Clone Graph                          -> DFS/BFS with an old -> new map
 * =====================================================================================
 */
public class PatternGuide {

    static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // * PATTERN 2/3 — multi-source BFS on a grid: distance from the nearest source cell
    static int[][] multiSourceBfs(int[][] g, int sourceValue) {
        int n = g.length, m = g[0].length;
        int[][] dist = new int[n][m];
        for (int[] row : dist) Arrays.fill(row, -1);
        Queue<int[]> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++)
            for (int j = 0; j < m; j++)
                if (g[i][j] == sourceValue) { dist[i][j] = 0; q.add(new int[]{i, j}); }   // all sources at once
        while (!q.isEmpty()) {
            int[] c = q.poll();
            for (int d = 0; d < 4; d++) {
                int r = c[0] + DR[d], cc = c[1] + DC[d];
                if (r >= 0 && cc >= 0 && r < n && cc < m && dist[r][cc] == -1) {
                    dist[r][cc] = dist[c[0]][c[1]] + 1;
                    q.add(new int[]{r, cc});
                }
            }
        }
        return dist;
    }

    // * PATTERN 5 — Dijkstra skeleton (adjacency list of {to, w})
    static long[] dijkstra(List<List<int[]>> adj, int src) {
        long[] dist = new long[adj.size()];
        Arrays.fill(dist, Long.MAX_VALUE);
        dist[src] = 0;
        PriorityQueue<long[]> pq = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        pq.add(new long[]{0, src});
        while (!pq.isEmpty()) {
            long[] t = pq.poll();
            int u = (int) t[1];
            if (t[0] > dist[u]) continue;            // stale entry
            for (int[] e : adj.get(u))
                if (dist[u] + e[1] < dist[e[0]]) { dist[e[0]] = dist[u] + e[1]; pq.add(new long[]{dist[e[0]], e[0]}); }
        }
        return dist;
    }

    // * PATTERN 6 — Kahn's topological sort ; returns fewer than n nodes if there's a cycle
    static List<Integer> topo(int n, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        int[] indeg = new int[n];
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); indeg[e[1]]++; }
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) q.add(i);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            for (int v : adj.get(u)) if (--indeg[v] == 0) q.add(v);
        }
        return order;
    }

    // * PATTERN 7 — DSU with path compression + union by size
    static class DSU {
        final int[] p, sz;
        int components;

        DSU(int n) {
            p = new int[n];
            sz = new int[n];
            components = n;
            for (int i = 0; i < n; i++) { p[i] = i; sz[i] = 1; }
        }

        int find(int x) {
            while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }
            return x;
        }

        boolean union(int a, int b) {                 // false if already connected
            a = find(a); b = find(b);
            if (a == b) return false;
            if (sz[a] < sz[b]) { int t = a; a = b; b = t; }
            p[b] = a;
            sz[a] += sz[b];
            components--;
            return true;
        }
    }

    public static void main(String[] args) {
        System.out.println(Arrays.deepToString(multiSourceBfs(new int[][]{{1, 0, 0}, {0, 0, 0}, {0, 0, 1}}, 1)));   // distances to the nearest 1
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < 3; i++) adj.add(new ArrayList<>());
        adj.get(0).add(new int[]{1, 4}); adj.get(0).add(new int[]{2, 1}); adj.get(2).add(new int[]{1, 2});
        System.out.println(Arrays.toString(dijkstra(adj, 0)));                  // [0, 3, 1]
        System.out.println(topo(4, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 3}}));   // [0, 1, 2, 3]
        DSU d = new DSU(4);
        d.union(0, 1); d.union(2, 3);
        System.out.println(d.components + " " + (d.find(0) == d.find(1)));     // 2 true
    }
}
