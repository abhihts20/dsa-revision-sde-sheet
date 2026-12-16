package a2z.m16_graphs.additional;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * #433 Kosaraju's algorithm (Strongly Connected Components)
 * https://takeuforward.org/practice/dsa/kosaraju's-algorithm
 * =====================================================================================
 *
 * PROBLEM
 *   Number of strongly connected components (every vertex reaches every other) in a
 *   directed graph.
 *     V = 4, adj = [[1],[2],[0],[]]  ->  2   ({0,1,2}, {3})
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * BRUTE: for every pair check mutual reachability: O(V * (V + E)) by DFS from each vertex.
 * KOSARAJU (3 steps, O(V + E)):
 *   1. DFS the graph and push vertices onto a stack by FINISH time.
 *   2. REVERSE all edges.
 *   3. Pop vertices; each unvisited pop starts a DFS in the reversed graph, and everything
 *      it reaches is one SCC.
 * WHY: the vertex finishing last lies in a "source" SCC of the condensation DAG. In the
 * reversed graph that SCC becomes a sink, so a DFS from it can't leak into other SCCs.
 * Processing in decreasing finish time peels SCCs one at a time.
 * (Tarjan's algorithm does it in one DFS with low-link values.)
 * =====================================================================================
 */
public class P433_Kosaraju {

    // =================================================================================
    // * APPROACH 1 — BRUTE: reachability matrix
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "DFS from every vertex to get reach[u][v]. u and v are in
    // ?   the same SCC iff reach[u][v] && reach[v][u]. Group greedily. O(V*(V+E)) time, O(V^2) space."
    //
    // * DRY RUN (adj = {0:[1], 1:[2], 2:[0], 3:[]} — a 3-cycle plus an isolated vertex)
    //   Reachability is computed from every vertex, giving a V x V matrix:
    //          0  1  2  3
    //     0 [  1, 1, 1, 0 ]
    //     1 [  1, 1, 1, 0 ]
    //     2 [  1, 1, 1, 0 ]
    //     3 [  0, 0, 0, 1 ]
    //   Two vertices are in the same SCC exactly when each reaches the other, so the
    //   components are read off by intersecting row u with column u:
    //    u | vertices v with reach[u][v] && reach[v][u] | component
    //    0 | 0, 1, 2                                    | {0,1,2}
    //    3 | 3                                          | {3}
    //   -> 2 strongly connected components.
    //   Every vertex reaches itself, so the diagonal is always 1 and a lone vertex is
    //   always its own SCC.
    //   The cost is V traversals to build the matrix plus V^2 to read it: O(V*(V+E)),
    //   and O(V^2) memory. Kosaraju gets the same answer in two passes, O(V+E) — the
    //   brute force is here to make "mutually reachable" concrete before the two-pass
    //   trick is introduced.
    //
    // =================================================================================
    static int sccBrute(int V, List<List<Integer>> adj) {
        boolean[][] reach = new boolean[V][V];
        for (int s = 0; s < V; s++) mark(s, adj, reach[s]);
        boolean[] assigned = new boolean[V];
        int count = 0;
        for (int u = 0; u < V; u++) {
            if (assigned[u]) continue;
            count++;
            for (int v = 0; v < V; v++) if (reach[u][v] && reach[v][u]) assigned[v] = true;
        }
        return count;
    }

    private static void mark(int u, List<List<Integer>> adj, boolean[] seen) {
        seen[u] = true;
        for (int v : adj.get(u)) if (!seen[v]) mark(v, adj, seen);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Kosaraju
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First DFS pass on the original graph, pushing each vertex after its children
    // ?    (finish order). Then I build the transpose graph. Then I pop from the stack: if
    // ?    the vertex is unvisited (in the second visited array), I DFS it in the transpose
    // ?    and count one SCC. Two DFS passes plus a transpose: O(V + E)."
    //
    // * DRY RUN: pass 1 from 0: 0 -> 1 -> 2 (0 visited) ; finish 2, 1, 0 ; then 3 finishes.
    //   stack top: 3, 0, 1, 2
    //   transpose: 1->0, 2->1, 0->2
    //   pop 3 -> dfs {3} -> SCC 1 ; pop 0 -> dfs 0 -> 2 -> 1 -> SCC 2 ; pops 1, 2 visited -> 2
    //
    // * COMPLEXITY: Time O(V + E), Space O(V + E).
    // =================================================================================
    static int kosaraju(int V, List<List<Integer>> adj) {
        boolean[] vis = new boolean[V];
        Deque<Integer> stack = new ArrayDeque<>();
        for (int i = 0; i < V; i++) if (!vis[i]) order(i, adj, vis, stack);
        List<List<Integer>> rev = new ArrayList<>();
        for (int i = 0; i < V; i++) rev.add(new ArrayList<>());
        for (int u = 0; u < V; u++) for (int v : adj.get(u)) rev.get(v).add(u);   // transpose
        boolean[] vis2 = new boolean[V];
        int count = 0;
        while (!stack.isEmpty()) {
            int u = stack.pop();
            if (!vis2[u]) {
                count++;                             // new SCC
                mark2(u, rev, vis2);
            }
        }
        return count;
    }

    private static void order(int u, List<List<Integer>> adj, boolean[] vis, Deque<Integer> st) {
        vis[u] = true;
        for (int v : adj.get(u)) if (!vis[v]) order(v, adj, vis, st);
        st.push(u);                                  // finish time
    }

    private static void mark2(int u, List<List<Integer>> rev, boolean[] vis) {
        vis[u] = true;
        for (int v : rev.get(u)) if (!vis[v]) mark2(v, rev, vis);
    }

    public static void main(String[] args) {
        List<List<Integer>> adj = List.of(List.of(1), List.of(2), List.of(0), List.of());
        List<List<Integer>> adj2 = List.of(List.of(2, 3), List.of(0), List.of(1), List.of(4), List.of());
        System.out.println(sccBrute(4, adj) + " " + kosaraju(4, adj));     // 2 2
        System.out.println(sccBrute(5, adj2) + " " + kosaraju(5, adj2));   // 3 3
    }
}
