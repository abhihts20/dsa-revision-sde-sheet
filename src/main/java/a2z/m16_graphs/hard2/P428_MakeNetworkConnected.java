package a2z.m16_graphs.hard2;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #428 Number of operations to make network connected
 * https://takeuforward.org/practice/dsa/number-of-operations-to-make-network-connected
 * =====================================================================================
 *
 * PROBLEM
 *   An operation moves an existing edge to connect two other vertices. Minimum operations
 *   to connect all n vertices, or -1.
 *     n = 4, [[0,1],[0,2],[1,2]]  ->  1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "With C components I need exactly C - 1 new links. A cable can be moved
 * without disconnecting anything only if it's REDUNDANT (it closes a cycle). So:
 *   - if edges < n - 1, return -1 (not enough cables in total);
 *   - else the answer is C - 1 (there are always enough redundant edges then)."
 * Count components with DSU (and also count redundant edges) or DFS.
 * =====================================================================================
 */
public class P428_MakeNetworkConnected {

    // =================================================================================
    // * APPROACH 1 — DFS component count
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "If E < n - 1 return -1; else count components C with DFS
    // ?   and return C - 1. O(n + E)."
    //
    // * DRY RUN (n = 4, edges {0-1, 0-2, 1-2})
    //   Two checks, in order. First: connecting n computers needs at least n - 1 cables,
    //   so 3 edges for 4 computers is exactly enough — any fewer and the answer is -1
    //   regardless of how they are arranged.
    //   Then count components:
    //    start | component found
    //      0   | {0, 1, 2} — the triangle
    //      3   | {3} — isolated
    //   comps = 2, so -> comps - 1 = 1 cable to move.
    //   The triangle has one redundant cable (3 edges for 3 nodes), and moving it to
    //   node 3 joins everything. In general, joining c components needs exactly c - 1
    //   moves, and the edge-count check guarantees enough spare cables exist to make
    //   them — a component with k nodes and more than k - 1 edges always has a redundant
    //   one.
    //   (n = 6 with 4 edges fails the first check: 4 < 5, so -1 without any traversal.)
    //
    // =================================================================================
    static int makeConnectedDfs(int n, int[][] edges) {
        if (edges.length < n - 1) return -1;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        boolean[] vis = new boolean[n];
        int comps = 0;
        for (int i = 0; i < n; i++) if (!vis[i]) { comps++; dfs(i, adj, vis); }
        return comps - 1;
    }

    private static void dfs(int u, List<List<Integer>> adj, boolean[] vis) {
        vis[u] = true;
        for (int v : adj.get(u)) if (!vis[v]) dfs(v, adj, vis);
    }

    // =================================================================================
    // * APPROACH 2 — DSU: count extra edges and components
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each edge: if both ends already share a root, it's an extra (removable) edge;
    // ?    otherwise union them. Components = number of i with parent[i] == i. If extra >=
    // ?    C - 1, the answer is C - 1, else -1. O(E α(n))."
    //
    // * DRY RUN: (0,1) union ; (0,2) union ; (1,2) same root -> extra = 1 ; components {0,1,2},{3}
    //   C = 2 -> need 1 <= extra 1 -> 1
    // * COMPLEXITY: Time O(n + E α(n)), Space O(n).
    // =================================================================================
    static int makeConnected(int n, int[][] edges) {
        int[] p = new int[n];
        for (int i = 0; i < n; i++) p[i] = i;
        int extra = 0, comps = n;
        for (int[] e : edges) {
            int a = find(p, e[0]), b = find(p, e[1]);
            if (a == b) extra++;                     // redundant cable
            else { p[a] = b; comps--; }
        }
        return extra >= comps - 1 ? comps - 1 : -1;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }
        return x;
    }

    public static void main(String[] args) {
        int[][] e = {{0, 1}, {0, 2}, {1, 2}};
        System.out.println(makeConnectedDfs(4, e) + " " + makeConnected(4, e));   // 1 1
        int[][] e2 = {{0, 1}, {0, 2}, {0, 3}, {1, 2}};
        System.out.println(makeConnectedDfs(6, e2) + " " + makeConnected(6, e2)); // -1 -1
    }
}
