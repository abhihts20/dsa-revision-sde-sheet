package patterns.t14_graphs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * Q04 Redundant Connection                  PATTERN: union-find (first edge closing a cycle)
 * (LeetCode 684)
 * =====================================================================================
 *
 * PROBLEM
 *   A tree of n nodes (1..n) plus one extra edge. Return the edge that can be removed to
 *   leave a tree (if several, the one appearing last in the input).
 *     [[1,2],[1,3],[2,3]] -> [2,3]       [[1,2],[2,3],[3,4],[1,4],[1,5]] -> [1,4]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Edges arrive one at a time and we ask "were these endpoints ALREADY connected?": dynamic
 * connectivity, so DSU. The first edge whose endpoints share a root closes the (only)
 * cycle. Being the latest edge on that cycle, it's the one the problem wants.
 *
 * | Approach                                           | Time        | Space |
 * |----------------------------------------------------|-------------|-------|
 * | Brute: for each edge (from the back), remove it and check connectivity | O(n^2) | O(n) |
 * | Better: before adding each edge, DFS to see if the endpoints are already connected | O(n^2) | O(n) |
 * | Optimal: DSU                                       | O(n α(n))   | O(n)  |
 * =====================================================================================
 */
public class Q04_RedundantConnection {

    // =================================================================================
    // * APPROACH 1 — DFS connectivity check before adding each edge
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Build the graph incrementally; before adding (u, v), DFS
    // ?   from u. If v is reachable, (u, v) closes a cycle: return it. O(n) per edge -> O(n^2)."
    // =================================================================================
    static int[] dfs(int[][] edges) {
        int n = edges.length;
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) {
            if (reachable(adj, e[0], e[1], new boolean[n + 1])) return e;
            adj.get(e[0]).add(e[1]);
            adj.get(e[1]).add(e[0]);
        }
        return new int[0];
    }

    private static boolean reachable(List<List<Integer>> adj, int u, int target, boolean[] vis) {
        if (u == target) return true;
        vis[u] = true;
        for (int v : adj.get(u)) if (!vis[v] && reachable(adj, v, target, vis)) return true;
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: union-find
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each edge, union(u, v). If union reports they were already in the same set,
    // ?    this edge creates the cycle, so return it. Path compression + union by size make
    // ?    each operation near O(1)."
    // * DRY RUN [[1,2],[1,3],[2,3]]: union 1-2, union 1-3, then 2 and 3 share a root -> [2,3]
    // * COMPLEXITY: Time O(n α(n)), Space O(n).
    // =================================================================================
    static int[] optimal(int[][] edges) {
        PatternGuide.DSU dsu = new PatternGuide.DSU(edges.length + 1);
        for (int[] e : edges) if (!dsu.union(e[0], e[1])) return e;   // already connected
        return new int[0];
    }

    public static void main(String[] args) {
        int[][] a = {{1, 2}, {1, 3}, {2, 3}}, b = {{1, 2}, {2, 3}, {3, 4}, {1, 4}, {1, 5}};
        System.out.println(Arrays.toString(dfs(a)) + Arrays.toString(optimal(a)));   // [2,3] x2
        System.out.println(Arrays.toString(dfs(b)) + Arrays.toString(optimal(b)));   // [1,4] x2
    }
}
