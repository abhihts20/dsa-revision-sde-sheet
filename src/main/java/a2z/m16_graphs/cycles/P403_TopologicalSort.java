package a2z.m16_graphs.cycles;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #403 Topological sort or Kahn's algorithm
 * https://takeuforward.org/practice/dsa/topological-sort-or-kahns-algorithm
 * =====================================================================================
 *
 * PROBLEM
 *   Return any topological ordering of a DAG: for every edge u -> v, u comes before v.
 *     V = 4, adj = [[1,2],[3],[3],[]]  ->  [0, 1, 2, 3]  (one valid order)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Topological order exists only for DAGs. Two classic methods:
 *  1. DFS + stack: push a vertex AFTER all its descendants finish; reversing the finish
 *     order gives a topological order.
 *  2. Kahn's BFS: repeatedly output a vertex with in-degree 0, then remove its out-edges.
 *     If fewer than V vertices are output, the graph has a cycle (bonus cycle detection).
 *  Both O(V + E)."
 *
 * KEY INSIGHT: "A vertex with in-degree 0 has no prerequisites, so it can safely go first.
 * Removing it may free others."
 * =====================================================================================
 */
public class P403_TopologicalSort {

    // =================================================================================
    // * APPROACH 1 — DFS finish order (reverse post-order)
    // =================================================================================
    // ? INTUITION: when dfs(u) finishes, every vertex reachable from u has already finished
    // ?   and been pushed. Pushing u after them and then popping the stack puts u before all
    // ?   of them.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I DFS from every unvisited vertex; after exploring all of u's neighbours I push u
    // ?    on a stack. Popping the stack gives the order. O(V + E)."
    //
    // * DRY RUN: dfs(0) -> dfs(1) -> dfs(3) push 3 ; push 1 ; dfs(2) (3 visited) push 2 ; push 0
    //   stack top->bottom: 0, 2, 1, 3 -> [0, 2, 1, 3]  (valid)
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    static List<Integer> topoDfs(int V, List<List<Integer>> adj) {
        boolean[] vis = new boolean[V];
        Deque<Integer> stack = new ArrayDeque<>();
        for (int i = 0; i < V; i++) if (!vis[i]) dfs(i, adj, vis, stack);
        return new ArrayList<>(stack);               // ArrayDeque iterates from top (last pushed)
    }

    private static void dfs(int u, List<List<Integer>> adj, boolean[] vis, Deque<Integer> stack) {
        vis[u] = true;
        for (int v : adj.get(u)) if (!vis[v]) dfs(v, adj, vis, stack);
        stack.push(u);                               // all descendants already pushed
    }

    // =================================================================================
    // * APPROACH 2 — Kahn's algorithm (BFS on in-degrees)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I compute in-degrees and enqueue every vertex with in-degree 0. Then: pop u, append
    // ?    it to the answer, and for each edge u -> v decrement indeg[v]; if it hits 0, v's
    // ?    prerequisites are all done, so enqueue it. Every vertex and edge is handled once:
    // ?    O(V + E). If the answer has fewer than V vertices, there was a cycle."
    //
    // * ALGORITHM
    //   indeg[v] = number of incoming edges ; queue = {v : indeg[v] == 0}
    //   while the queue is non-empty: u = poll ; order.add(u) ; for v in adj[u]: if --indeg[v] == 0, push v
    //
    // * DRY RUN: indeg [0,1,1,2] ; q [0] -> out 0, indeg[1]=0, indeg[2]=0 -> q [1,2]
    //   out 1 -> indeg[3]=1 ; out 2 -> indeg[3]=0 -> q [3] ; out 3 => [0, 1, 2, 3]
    //
    // WHY IT WORKS: a vertex is emitted only after all its predecessors were emitted
    //   (its in-degree reached 0 by their removal).
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    static List<Integer> topoKahn(int V, List<List<Integer>> adj) {
        int[] indeg = new int[V];
        for (int u = 0; u < V; u++) for (int v : adj.get(u)) indeg[v]++;
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < V; i++) if (indeg[i] == 0) q.add(i);
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            for (int v : adj.get(u)) {
                if (--indeg[v] == 0) q.add(v);      // all prerequisites of v done
            }
        }
        return order;                                // size < V  <=> cycle
    }

    public static void main(String[] args) {
        List<List<Integer>> adj = List.of(List.of(1, 2), List.of(3), List.of(3), List.of());
        System.out.println(topoDfs(4, adj) + " " + topoKahn(4, adj));   // [0, 2, 1, 3] [0, 1, 2, 3]
    }
}
