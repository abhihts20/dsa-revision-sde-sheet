package a2z.m16_graphs.additional;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #434 Bridges in graph (Tarjan)
 * https://takeuforward.org/practice/dsa/bridges-in-graph
 * =====================================================================================
 *
 * PROBLEM
 *   All bridges (edges whose removal disconnects the graph) in an undirected connected
 *   graph.
 *     V = 5, E = [[0,1],[1,2],[2,0],[2,3],[3,4]]  ->  [[2,3],[3,4]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: remove each edge and check connectivity: O(E * (V + E)).
 * TARJAN (one DFS, O(V + E)):
 *   tin[u]  = DFS discovery time
 *   low[u]  = the smallest tin reachable from u's subtree using at most ONE back edge
 *             (not using the edge to the parent)
 *   Tree edge (u, v) is a BRIDGE iff low[v] > tin[u]: nothing in v's subtree can reach u
 *   or above, except through this very edge.
 * KEY INSIGHT: "An edge is a bridge iff it's not on any cycle. low[] detects whether v's
 * subtree has a back edge climbing past u."
 * =====================================================================================
 */
public class P434_BridgesInGraph {

    static List<List<Integer>> adjacency(int V, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        return adj;
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: remove each edge, test connectivity
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each edge, DFS from one endpoint while ignoring that
    // ?   edge; if the other endpoint is unreachable, it's a bridge. O(E*(V+E))."
    //
    // * DRY RUN (V = 5, edges {0-1, 1-2, 2-0, 2-3, 3-4})
    //   Each edge in turn is removed, and the graph is re-traversed to see whether its
    //   two endpoints are still connected.
    //    removed | is the far endpoint still reachable ? | verdict
    //     0-1    | yes, via 0-2-1                        | not a bridge
    //     1-2    | yes, via 1-0-2                        | not a bridge
    //     2-0    | yes, via 2-1-0                        | not a bridge
    //     2-3    | no                                    | BRIDGE
    //     3-4    | no                                    | BRIDGE
    //   -> [[2,3], [3,4]].
    //   The triangle 0-1-2 has no bridges: every one of its edges has an alternative
    //   path around the cycle. That is the general rule — an edge is a bridge exactly
    //   when it lies on no cycle.
    //   Cost: E traversals of O(V+E) each, so O(E*(V+E)). Tarjan's algorithm finds all
    //   bridges in ONE DFS by comparing each subtree's lowest reachable discovery time
    //   against the parent's, which is the version to present; this one is worth walking
    //   through first because it makes the definition unambiguous.
    //
    // =================================================================================
    static List<List<Integer>> bridgesBrute(int V, int[][] edges) {
        List<List<Integer>> res = new ArrayList<>();
        for (int skip = 0; skip < edges.length; skip++) {
            List<List<Integer>> adj = new ArrayList<>();
            for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
            for (int k = 0; k < edges.length; k++) if (k != skip) { adj.get(edges[k][0]).add(edges[k][1]); adj.get(edges[k][1]).add(edges[k][0]); }
            boolean[] vis = new boolean[V];
            reach(edges[skip][0], adj, vis);
            if (!vis[edges[skip][1]]) res.add(List.of(Math.min(edges[skip][0], edges[skip][1]), Math.max(edges[skip][0], edges[skip][1])));
        }
        res.sort((a, b) -> a.get(0) != b.get(0).intValue() ? a.get(0) - b.get(0) : a.get(1) - b.get(1));
        return res;
    }

    private static void reach(int u, List<List<Integer>> adj, boolean[] vis) {
        vis[u] = true;
        for (int v : adj.get(u)) if (!vis[v]) reach(v, adj, vis);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Tarjan's tin/low
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "DFS with a timer. On entering u: tin[u] = low[u] = timer++. For each neighbour v
    // ?    except the parent: if unvisited, recurse, then low[u] = min(low[u], low[v]); and if
    // ?    low[v] > tin[u], edge u-v is a bridge. If v is already visited, it's a back edge,
    // ?    so low[u] = min(low[u], tin[v]). O(V + E)."
    //
    // * DRY RUN
    //   dfs0 tin0 -> dfs1 tin1 -> dfs2 tin2: back edge to 0 -> low2 = 0
    //     dfs3 tin3 -> dfs4 tin4: low4 = 4 > tin3 = 3 -> bridge (3,4)
    //     low3 = 3 > tin2 = 2 -> bridge (2,3)
    //   low1 = 0 (not > tin0) -> (0,1),(1,2) are not bridges -> [[2,3],[3,4]]
    //
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    private static int timer;

    static List<List<Integer>> bridges(int V, int[][] edges) {
        List<List<Integer>> adj = adjacency(V, edges);
        int[] tin = new int[V], low = new int[V];
        boolean[] vis = new boolean[V];
        List<List<Integer>> res = new ArrayList<>();
        timer = 0;
        for (int i = 0; i < V; i++) if (!vis[i]) dfs(i, -1, adj, vis, tin, low, res);
        res.sort((a, b) -> a.get(0) != b.get(0).intValue() ? a.get(0) - b.get(0) : a.get(1) - b.get(1));
        return res;
    }

    private static void dfs(int u, int parent, List<List<Integer>> adj, boolean[] vis, int[] tin, int[] low, List<List<Integer>> res) {
        vis[u] = true;
        tin[u] = low[u] = timer++;
        for (int v : adj.get(u)) {
            if (v == parent) continue;               // don't use the edge we came from
            if (!vis[v]) {
                dfs(v, u, adj, vis, tin, low, res);
                low[u] = Math.min(low[u], low[v]);
                if (low[v] > tin[u]) res.add(List.of(Math.min(u, v), Math.max(u, v)));   // bridge
            } else {
                low[u] = Math.min(low[u], tin[v]);   // back edge
            }
        }
    }

    public static void main(String[] args) {
        int[][] e = {{0, 1}, {1, 2}, {2, 0}, {2, 3}, {3, 4}};
        System.out.println(bridgesBrute(5, e) + " " + bridges(5, e));   // [[2, 3], [3, 4]]
    }
}
