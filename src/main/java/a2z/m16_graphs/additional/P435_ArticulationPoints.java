package a2z.m16_graphs.additional;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #435 Articulation point in graph
 * https://takeuforward.org/practice/dsa/articulation-point-in-graph
 * =====================================================================================
 *
 * PROBLEM
 *   Vertices whose removal increases the number of components, ascending ([-1] if none).
 *     V = 5, edges 0-1, 1-2, 2-0, 2-3, 3-4  ->  [2, 3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: remove each vertex and count components: O(V * (V + E)).
 * TARJAN (like bridges, two differences):
 *   - Condition is low[v] >= tin[u] (>= because removing u itself cuts v's subtree off even
 *     if a back edge reaches exactly u).
 *   - The DFS ROOT is special: it's an articulation point iff it has >= 2 DFS children.
 *   - A vertex can satisfy the condition for several children, so use a boolean array to
 *     avoid duplicates.
 * O(V + E).
 * =====================================================================================
 */
public class P435_ArticulationPoints {

    static List<List<Integer>> adjacency(int V, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        return adj;
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: remove each vertex, count components
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Count components C0 initially. For each u, mark u as
    // ?   removed and recount over the other vertices; if the count grows beyond C0, u is an
    // ?   articulation point. O(V*(V+E))."
    //
    // * DRY RUN (V = 5, edges {0-1, 1-2, 2-0, 2-3, 3-4})
    //   The graph is connected, so the baseline component count is 1. Each vertex is
    //   removed in turn and the components recounted.
    //    removed | components | verdict
    //       0    |     1      | 1-2-3-4 still connected
    //       1    |     1      | 0-2-3-4 still connected
    //       2    |     2      | ARTICULATION — splits {0,1} from {3,4}
    //       3    |     2      | ARTICULATION — splits {0,1,2} from {4}
    //       4    |     1      | a leaf; removing it splits nothing
    //   -> [2, 3].
    //   Vertices 0 and 1 are safe because the triangle gives a way around each of them,
    //   and 4 is a leaf, which can never be an articulation point.
    //   (The bare triangle {0-1, 1-2, 2-0} has no articulation points at all, hence the
    //   [-1] convention the method returns for an empty result.)
    //   Cost: V recounts of O(V+E), so O(V*(V+E)). Tarjan's does it in one DFS, with the
    //   extra subtlety that the ROOT of the DFS tree is an articulation point exactly
    //   when it has more than one child — a case this brute force handles without any
    //   special reasoning, which is part of why it is worth seeing first.
    //
    // =================================================================================
    static List<Integer> apBrute(int V, int[][] edges) {
        List<List<Integer>> adj = adjacency(V, edges);
        int base = components(V, adj, -1);
        List<Integer> res = new ArrayList<>();
        for (int u = 0; u < V; u++) if (components(V, adj, u) > base) res.add(u);
        return res.isEmpty() ? List.of(-1) : res;
    }

    private static int components(int V, List<List<Integer>> adj, int removed) {
        boolean[] vis = new boolean[V];
        if (removed >= 0) vis[removed] = true;
        int c = 0;
        for (int i = 0; i < V; i++) if (!vis[i]) { c++; reach(i, adj, vis); }
        return c;
    }

    private static void reach(int u, List<List<Integer>> adj, boolean[] vis) {
        vis[u] = true;
        for (int v : adj.get(u)) if (!vis[v]) reach(v, adj, vis);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Tarjan tin/low
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same DFS as bridges, but low[u] uses tin[v] for back edges. For a non-root u and a
    // ?    child v: if low[v] >= tin[u], then v's subtree can't bypass u, so u is a cut
    // ?    vertex. For the root, count DFS children; 2 or more means it's a cut vertex. I
    // ?    collect with a boolean array and output ascending. O(V + E)."
    //
    // * DRY RUN: root 0 (tin 0) has one child (1) -> not an AP
    //   2 -> child 3: low3 = 3 >= tin2 = 2 -> 2 is an AP
    //   3 -> child 4: low4 = 4 >= tin3 = 3 -> 3 is an AP
    //   1 -> child 2: low2 = 0 < tin1 = 1 -> 1 is not  => [2, 3]
    //
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    private static int timer;

    static List<Integer> articulationPoints(int V, int[][] edges) {
        List<List<Integer>> adj = adjacency(V, edges);
        int[] tin = new int[V], low = new int[V];
        boolean[] vis = new boolean[V], isAp = new boolean[V];
        timer = 0;
        for (int i = 0; i < V; i++) if (!vis[i]) dfs(i, -1, adj, vis, tin, low, isAp);
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < V; i++) if (isAp[i]) res.add(i);
        return res.isEmpty() ? List.of(-1) : res;
    }

    private static void dfs(int u, int parent, List<List<Integer>> adj, boolean[] vis, int[] tin, int[] low, boolean[] isAp) {
        vis[u] = true;
        tin[u] = low[u] = timer++;
        int children = 0;
        for (int v : adj.get(u)) {
            if (v == parent) continue;
            if (!vis[v]) {
                dfs(v, u, adj, vis, tin, low, isAp);
                low[u] = Math.min(low[u], low[v]);
                if (low[v] >= tin[u] && parent != -1) isAp[u] = true;   // non-root rule
                children++;
            } else {
                low[u] = Math.min(low[u], tin[v]);
            }
        }
        if (parent == -1 && children > 1) isAp[u] = true;                // root rule
    }

    public static void main(String[] args) {
        int[][] e = {{0, 1}, {1, 2}, {2, 0}, {2, 3}, {3, 4}};
        System.out.println(apBrute(5, e) + " " + articulationPoints(5, e));   // [2, 3] [2, 3]
        int[][] cyc = {{0, 1}, {1, 2}, {2, 0}};
        System.out.println(apBrute(3, cyc) + " " + articulationPoints(3, cyc));   // [-1] [-1]
    }
}
