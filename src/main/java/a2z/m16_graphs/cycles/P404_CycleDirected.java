package a2z.m16_graphs.cycles;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #404 Detect a cycle in a directed graph
 * https://takeuforward.org/practice/dsa/detect-a-cycle-in-a-directed-graph
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if the directed graph has a cycle.
 *     V = 3, adj = [[1],[2],[0]]  ->  true
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * PITFALL TO MENTION: "The undirected trick (visited and not parent) is WRONG here. In
 * 0->1, 0->2, 2->1, vertex 1 is visited twice with no cycle. In a directed graph, a cycle
 * means reaching a vertex that is still ON THE CURRENT DFS PATH (recursion stack)."
 *
 * Approaches:
 *   1. DFS with vis[] + pathVis[] (or a 3-colour state: 0 unvisited, 1 on path, 2 done).
 *   2. Kahn's algorithm: if the topological order has fewer than V vertices, there is a
 *      cycle (vertices on a cycle never reach in-degree 0).
 *   Both O(V + E).
 * =====================================================================================
 */
public class P404_CycleDirected {

    // =================================================================================
    // * APPROACH 1 — DFS with path-visited (3-state colouring)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "state[u]: 0 = unvisited, 1 = on the current path, 2 = fully explored. In dfs(u) I
    // ?    set state 1, then for each neighbour: state 1 means a back edge into the current
    // ?    path, so a cycle; state 0 means recurse. When u finishes I set it to 2, because
    // ?    paths through a finished vertex were already proven cycle-free. O(V + E)."
    //
    // * DRY RUN (0->1->2->0): dfs0 state[0]=1 -> dfs1 state[1]=1 -> dfs2 state[2]=1 ->
    //   neighbour 0 has state 1 -> cycle.
    // * DRY RUN (0->1, 0->2, 2->1): dfs0 -> dfs1 (done, 2) -> dfs2 -> neighbour 1 state 2, not 1
    //   -> no cycle (the undirected trick would wrongly say yes).
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    static boolean hasCycleDfs(int V, List<List<Integer>> adj) {
        int[] state = new int[V];
        for (int i = 0; i < V; i++)
            if (state[i] == 0 && dfs(i, adj, state)) return true;
        return false;
    }

    private static boolean dfs(int u, List<List<Integer>> adj, int[] state) {
        state[u] = 1;                                // on current path
        for (int v : adj.get(u)) {
            if (state[v] == 1) return true;          // back edge
            if (state[v] == 0 && dfs(v, adj, state)) return true;
        }
        state[u] = 2;                                // finished, leave the path
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — Kahn's algorithm count
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Run Kahn's topological sort and count the vertices popped. Vertices on a cycle
    // ?    always keep in-degree >= 1, so they never get popped. count < V means a cycle.
    // ?    O(V + E), iterative, no recursion depth risk."
    //
    // * DRY RUN (cycle 0 -> 1 -> 2 -> 0)
    //   Kahn's algorithm repeatedly removes a vertex with no remaining incoming edges.
    //   In a cycle no vertex ever qualifies.
    //    indegrees | [1, 1, 1]
    //    queue     | starts EMPTY — every vertex has an incoming edge
    //    popped    | 0
    //   popped (0) < V (3) -> true, a cycle exists.
    //   Contrast the DAG 0 -> 1, 0 -> 2, 2 -> 1:
    //    indegrees | [0, 2, 1]
    //    queue     | starts [0]
    //    pop 0     | decrements indeg[1] to 1 and indeg[2] to 0 -> enqueue 2
    //    pop 2     | decrements indeg[1] to 0 -> enqueue 1
    //    pop 1     | nothing left
    //    popped    | 3
    //   popped (3) == V -> false, no cycle; [0, 2, 1] is a valid topological order.
    //   The counting form is the useful part: Kahn's does not need a separate cycle
    //   check, because "fewer vertices came out than went in" IS the cycle condition.
    //   Any vertex left behind is on, or downstream of, a cycle.
    //
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    static boolean hasCycleKahn(int V, List<List<Integer>> adj) {
        int[] indeg = new int[V];
        for (int u = 0; u < V; u++) for (int v : adj.get(u)) indeg[v]++;
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < V; i++) if (indeg[i] == 0) q.add(i);
        int popped = 0;
        while (!q.isEmpty()) {
            int u = q.poll();
            popped++;
            for (int v : adj.get(u)) if (--indeg[v] == 0) q.add(v);
        }
        return popped < V;
    }

    public static void main(String[] args) {
        List<List<Integer>> cyc = List.of(List.of(1), List.of(2), List.of(0));
        List<List<Integer>> dag = List.of(List.of(1, 2), List.of(), List.of(1));
        System.out.println(hasCycleDfs(3, cyc) + " " + hasCycleKahn(3, cyc));   // true true
        System.out.println(hasCycleDfs(3, dag) + " " + hasCycleKahn(3, dag));   // false false
    }
}
