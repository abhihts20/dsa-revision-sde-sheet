package a2z.m16_graphs.traversal;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #391 Traversal Techniques (DFS & BFS)
 * https://takeuforward.org/practice/dsa/traversal-techniques
 * =====================================================================================
 *
 * PROBLEM
 *   Undirected connected graph (edge list). Return DFS and BFS orders from vertex 0,
 *   visiting neighbours in adjacency order.
 *     V = 4, edges = [[0,1],[0,2],[1,3]]  ->  DFS [0, 1, 3, 2], BFS [0, 1, 2, 3]
 *
 * -------------------------------------------------------------------------------------
 * GRAPH BASICS TO SAY IN AN INTERVIEW (applies to the whole module)
 * -------------------------------------------------------------------------------------
 *   - Representation: adjacency LIST (O(V + E) space) is the default; an adjacency
 *     matrix (O(V^2)) only for dense graphs or O(1) edge lookups.
 *   - Always keep a VISITED array; graphs (unlike trees) can have cycles.
 *   - BFS (queue): explores in layers -> shortest paths in unweighted graphs.
 *   - DFS (recursion/stack): goes deep -> cycles, topological order, components.
 *   - Both are O(V + E) time, O(V) space.
 * =====================================================================================
 */
public class P391_GraphTraversals {

    static List<List<Integer>> adjacency(int V, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) {
            adj.get(e[0]).add(e[1]);                 // undirected: add both directions
            adj.get(e[1]).add(e[0]);
        }
        return adj;
    }

    // =================================================================================
    // * APPROACH 1 — DFS (recursive)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "DFS from a node: mark it visited, record it, then for each neighbour in order,
    // ?    recurse into it if it hasn't been visited. The visited array prevents infinite
    // ?    loops on cycles. Every vertex is visited once and every edge looked at twice in an
    // ?    undirected graph: O(V + E) time, O(V) for visited plus recursion."
    //
    // * DRY RUN (adj: 0:[1,2], 1:[0,3], 2:[0], 3:[1])
    //   dfs(0) -> 0 ; neighbour 1 -> dfs(1) -> 1 ; neighbour 0 visited, 3 -> dfs(3) -> 3
    //   back to 0 -> neighbour 2 -> dfs(2) -> 2        => [0, 1, 3, 2]
    //
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    static List<Integer> dfs(int V, int[][] edges) {
        List<List<Integer>> adj = adjacency(V, edges);
        List<Integer> order = new ArrayList<>();
        dfsRec(0, adj, new boolean[V], order);
        return order;
    }

    private static void dfsRec(int u, List<List<Integer>> adj, boolean[] vis, List<Integer> order) {
        vis[u] = true;
        order.add(u);
        for (int v : adj.get(u)) {
            if (!vis[v]) dfsRec(v, adj, vis, order);
        }
    }

    // =================================================================================
    // * APPROACH 1b — DFS (iterative with an explicit stack)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To avoid recursion depth issues, I use a stack. To match the recursive order, I
    // ?    push neighbours in reverse so the first neighbour is processed first, and I mark a
    // ?    node visited when I pop it."
    //
    // * DRY RUN (V = 4, edges {0-1, 0-2, 1-3}, so adj = {0:[1,2], 1:[0,3], 2:[0], 3:[1]})
    //   The visited mark is set on POP, not on push, so a vertex can sit in the stack
    //   more than once; the `if (vis[u]) continue` guard discards the stale copies.
    //    pop | action                      | stack after
    //     0  | visit, push 2 then 1        | [1, 2]   (1 on top)
    //     1  | visit, push 3               | [3, 2]
    //     3  | visit, nothing new to push  | [2]
    //     2  | visit, nothing new to push  | []
    //   -> order [0, 1, 3, 2], the same sequence the recursive version produces.
    //   Neighbours are pushed in REVERSE order (the loop counts down) precisely so the
    //   smallest-numbered neighbour ends up on top and is explored first — push them
    //   forward and the traversal still works but visits [0, 2, 1, 3] instead.
    //
    // * COMPLEXITY: Time O(V + E), Space O(V + E) (stack may hold duplicates).
    // =================================================================================
    static List<Integer> dfsIterative(int V, int[][] edges) {
        List<List<Integer>> adj = adjacency(V, edges);
        boolean[] vis = new boolean[V];
        List<Integer> order = new ArrayList<>();
        Deque<Integer> st = new ArrayDeque<>();
        st.push(0);
        while (!st.isEmpty()) {
            int u = st.pop();
            if (vis[u]) continue;
            vis[u] = true;
            order.add(u);
            List<Integer> nb = adj.get(u);
            for (int i = nb.size() - 1; i >= 0; i--) if (!vis[nb.get(i)]) st.push(nb.get(i));
        }
        return order;
    }

    // =================================================================================
    // * APPROACH 2 — BFS (queue)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "BFS uses a queue. I mark the start visited and enqueue it. Then I repeatedly dequeue
    // ?    a node, record it, and enqueue each unvisited neighbour, marking it visited AT
    // ?    ENQUEUE TIME so it can't be added twice. Nodes come out in order of distance from
    // ?    the start. O(V + E)."
    //
    // * DRY RUN: queue [0] -> 0 (add 1, 2) -> 1 (add 3) -> 2 -> 3     => [0, 1, 2, 3]
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    static List<Integer> bfs(int V, int[][] edges) {
        List<List<Integer>> adj = adjacency(V, edges);
        boolean[] vis = new boolean[V];
        List<Integer> order = new ArrayList<>();
        Queue<Integer> q = new ArrayDeque<>();
        q.add(0);
        vis[0] = true;
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(u);
            for (int v : adj.get(u)) {
                if (!vis[v]) {
                    vis[v] = true;                   // mark when enqueued
                    q.add(v);
                }
            }
        }
        return order;
    }

    public static void main(String[] args) {
        int[][] e = {{0, 1}, {0, 2}, {1, 3}};
        System.out.println("DFS " + dfs(4, e) + " " + dfsIterative(4, e) + "  BFS " + bfs(4, e));
    }
}
