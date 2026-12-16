package a2z.m16_graphs.traversal;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #392 Connected Components
 * https://takeuforward.org/practice/dsa/connected-components
 * =====================================================================================
 *
 * PROBLEM
 *   Number of connected components of an undirected graph.
 *     V = 5, edges = [[0,1],[1,2],[3,4]]  ->  2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Loop over all vertices; every time I find an UNVISITED vertex, it starts a
 * new component. A BFS/DFS from it marks the whole component visited."
 * Approaches: BFS/DFS O(V + E); Disjoint Set Union, where components = V - successful
 * unions: O(E α(V)).
 * =====================================================================================
 */
public class P392_ConnectedComponents {

    // =================================================================================
    // * APPROACH 1 — Traversal from each unvisited vertex
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I build the adjacency list. Then for each vertex, if it isn't visited yet, I
    // ?    increment the component count and BFS from it to mark everything reachable. Each
    // ?    vertex and edge is processed once overall: O(V + E)."
    //
    // * DRY RUN: 0 unvisited -> count 1, BFS marks 0,1,2 ; 3 unvisited -> count 2, marks 3,4
    // * COMPLEXITY: Time O(V + E), Space O(V + E).
    // =================================================================================
    static int countBfs(int V, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        boolean[] vis = new boolean[V];
        int count = 0;
        for (int s = 0; s < V; s++) {
            if (vis[s]) continue;
            count++;                                 // new component found
            Queue<Integer> q = new ArrayDeque<>();
            q.add(s);
            vis[s] = true;
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int v : adj.get(u)) if (!vis[v]) { vis[v] = true; q.add(v); }
            }
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — Disjoint Set Union
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With union-find, I start with V separate components. Each edge whose endpoints are
    // ?    in different sets merges two components, so the count drops by one. The final
    // ?    count is the answer. Near-linear time with path compression and union by size."
    //
    // * DRY RUN (V = 5, edges {0-1, 1-2, 3-4})
    //   Start with every vertex its own component, so comps = V = 5, and decrement on
    //   each union that actually merges two different roots.
    //    edge | roots found | action                        | comps
    //    0-1  | 0 and 1     | size tie, so 1 joins 0        |   4
    //    1-2  | 0 and 2     | size[0]=2 > size[2]=1, 2 -> 0 |   3
    //    3-4  | 3 and 4     | size tie, so 4 joins 3        |   2
    //   parent ends as [0, 0, 0, 3, 3] -> 2 components: {0,1,2} and {3,4}.
    //   Union by size is what keeps find() shallow: the smaller tree always hangs under
    //   the larger, so no chain can exceed O(log V) even before path compression. Note
    //   the swap is on SIZE, not on vertex number — attaching by index would let a long
    //   chain form from edges like 0-1, 1-2, 2-3.
    //   An edge whose endpoints already share a root is skipped without touching comps,
    //   which is also how the same DSU detects a cycle.
    //
    // * COMPLEXITY: Time O(E α(V)), Space O(V).
    // =================================================================================
    static int countDsu(int V, int[][] edges) {
        int[] parent = new int[V], size = new int[V];
        for (int i = 0; i < V; i++) { parent[i] = i; size[i] = 1; }
        int comps = V;
        for (int[] e : edges) {
            int a = find(parent, e[0]), b = find(parent, e[1]);
            if (a == b) continue;
            if (size[a] < size[b]) { int t = a; a = b; b = t; }
            parent[b] = a;                           // union by size
            size[a] += size[b];
            comps--;
        }
        return comps;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }   // path halving
        return x;
    }

    public static void main(String[] args) {
        int[][] e = {{0, 1}, {1, 2}, {3, 4}};
        System.out.println(countBfs(5, e) + " " + countDsu(5, e));   // 2 2
    }
}
