package a2z.m16_graphs.hard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #405 Find eventual safe states
 * https://takeuforward.org/practice/dsa/find-eventual-safe-states
 * =====================================================================================
 *
 * PROBLEM
 *   Directed graph. A node is SAFE if every path from it ends at a terminal node (no
 *   outgoing edges). Return the safe nodes in ascending order.
 *     adj = [[1,2],[2,3],[5],[0],[5],[],[]]  ->  [2, 4, 5, 6]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "A node is UNSAFE iff it is on a cycle or can reach a cycle. So safe nodes
 * are exactly those not touching any cycle."
 *   1. DFS with path-visited (cycle detection): nodes whose DFS finishes without finding
 *      a back edge are safe. O(V + E).
 *   2. Reverse graph + Kahn: terminal nodes are safe; in the REVERSED graph they have
 *      in-degree 0. Peel them off: a node becomes safe once ALL its original out-edges
 *      lead to safe nodes, i.e. its reversed in-degree drops to 0. O(V + E) and no
 *      recursion.
 * =====================================================================================
 */
public class P405_EventualSafeStates {

    // =================================================================================
    // * APPROACH 1 — DFS cycle detection (3 states)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I reuse directed-cycle DFS. state 1 = on the current path, 2 = proven safe. If DFS
    // ?    from u finds a back edge (or reaches a node that's unsafe), u is unsafe and I leave
    // ?    it at state 1. That's deliberate: anything reaching it later sees state 1 and is
    // ?    also unsafe. If all neighbours are safe, u becomes 2. The answer is the nodes with
    // ?    state 2. O(V + E)."
    //
    // * DRY RUN: dfs0 -> dfs1 -> dfs2 -> dfs5 (terminal, safe) -> 2 safe ; 1 -> 3 -> 0 on path
    //   -> cycle -> 3, 1, 0 unsafe ; 4 -> 5 safe -> 4 safe ; 6 terminal safe => [2, 4, 5, 6]
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    static List<Integer> safeDfs(List<List<Integer>> adj) {
        int V = adj.size();
        int[] state = new int[V];
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < V; i++) if (state[i] == 0) dfs(i, adj, state);
        for (int i = 0; i < V; i++) if (state[i] == 2) res.add(i);
        return res;
    }

    private static boolean dfs(int u, List<List<Integer>> adj, int[] state) {   // returns true if u is safe
        state[u] = 1;
        for (int v : adj.get(u)) {
            if (state[v] == 1) return false;         // cycle (or known unsafe), leave u marked 1
            if (state[v] == 0 && !dfs(v, adj, state)) return false;
        }
        state[u] = 2;
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — Reverse edges + Kahn's algorithm
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I reverse every edge. Now terminal nodes have in-degree 0 in the reversed graph
    // ?    (in-degree here is the original out-degree). I BFS from them: popping a safe node
    // ?    v, each predecessor u loses one 'unknown' out-edge; when u's count hits 0, all its
    // ?    out-edges lead to safe nodes, so u is safe. Nodes on or leading into cycles never
    // ?    reach 0. Sort the result. O(V + E + V log V)."
    //
    // * DRY RUN (adj = {0:[1,2], 1:[2,3], 2:[5], 3:[0], 4:[5], 5:[], 6:[]})
    //   A node is safe when every path from it ends at a terminal node. Reversing the
    //   edges turns that into Kahn's algorithm run on OUT-degrees: a node becomes safe
    //   once all of its successors are known safe.
    //    outdeg initially | [2, 2, 1, 1, 1, 0, 0]
    //    queue starts     | [5, 6] — the terminal nodes, outdeg 0
    //    pop 5            | predecessors 2 and 4 drop to 0 -> both become safe
    //    pop 6            | no predecessors
    //    pop 2            | predecessors 0 and 1 drop to 1 — not safe yet
    //    pop 4            | no predecessors
    //    queue empty      |
    //   -> [2, 4, 5, 6] after sorting.
    //   Nodes 0, 1 and 3 never reach outdeg 0: they sit on the cycle 0 -> 1 -> 3 -> 0,
    //   so a path from any of them can loop forever and none is safe.
    //   The result needs an explicit sort because the queue yields nodes in the order
    //   they became safe, not in index order.
    //
    // * COMPLEXITY: Time O(V + E), Space O(V + E).
    // =================================================================================
    static List<Integer> safeKahn(List<List<Integer>> adj) {
        int V = adj.size();
        List<List<Integer>> rev = new ArrayList<>();
        for (int i = 0; i < V; i++) rev.add(new ArrayList<>());
        int[] outdeg = new int[V];
        for (int u = 0; u < V; u++) {
            for (int v : adj.get(u)) rev.get(v).add(u);
            outdeg[u] = adj.get(u).size();
        }
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < V; i++) if (outdeg[i] == 0) q.add(i);   // terminal nodes
        List<Integer> res = new ArrayList<>();
        while (!q.isEmpty()) {
            int v = q.poll();
            res.add(v);
            for (int u : rev.get(v)) if (--outdeg[u] == 0) q.add(u);
        }
        Collections.sort(res);
        return res;
    }

    public static void main(String[] args) {
        List<List<Integer>> adj = List.of(List.of(1, 2), List.of(2, 3), List.of(5), List.of(0), List.of(5), List.of(), List.of());
        System.out.println(safeDfs(adj) + " " + safeKahn(adj));   // [2, 4, 5, 6] x2
    }
}
