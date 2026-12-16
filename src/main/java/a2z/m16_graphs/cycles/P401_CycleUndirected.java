package a2z.m16_graphs.cycles;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #401 Detect a cycle in an undirected graph
 * https://takeuforward.org/practice/dsa/detect-a-cycle-in-an-undirected-graph
 * =====================================================================================
 *
 * PROBLEM
 *   Given adjacency lists of an undirected graph (possibly disconnected), return true if
 *   it has a cycle.
 *     V = 4, adj = [[1],[0,2],[1,3],[2]]  ->  false   (a simple path 0-1-2-3)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * CLARIFY: Disconnected? (Yes, so run from every unvisited vertex.) Self-loops or
 *   parallel edges? (Assume none.)
 *
 * KEY INSIGHT: "In an undirected traversal, reaching an ALREADY VISITED vertex that is NOT
 * the parent I came from means there are two different paths to it, which is a cycle.
 * The parent check matters because every undirected edge is seen from both sides."
 *
 * Approaches:
 *   1. BFS with (node, parent) pairs.        O(V + E)
 *   2. DFS with a parent parameter.          O(V + E)
 *   3. Disjoint Set Union: if an edge joins two vertices already in the same set, it
 *      closes a cycle. O(E α(V)) and needs an edge list.
 *   4. Counting check (forest property): an acyclic graph has E = V - components.
 * =====================================================================================
 */
public class P401_CycleUndirected {

    // =================================================================================
    // * APPROACH 1 — BFS tracking the parent
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each unvisited vertex I start a BFS where the queue holds (node, parent). For
    // ?    each neighbour: if unvisited, I mark it and enqueue it with the current node as
    // ?    parent; if it's visited AND it isn't my parent, then someone else already reached
    // ?    it, so there's a second path and a cycle. O(V + E)."
    //
    // * DRY RUN (cycle 0-1-2-0): pop (0,-1) -> push 1, 2 ; pop (1,0): neighbour 2 visited and
    //   2 != parent 0 -> cycle.
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    static boolean hasCycleBfs(int V, List<List<Integer>> adj) {
        boolean[] vis = new boolean[V];
        for (int s = 0; s < V; s++) {
            if (vis[s]) continue;
            Queue<int[]> q = new ArrayDeque<>();
            q.add(new int[]{s, -1});
            vis[s] = true;
            while (!q.isEmpty()) {
                int[] cur = q.poll();
                int u = cur[0], parent = cur[1];
                for (int v : adj.get(u)) {
                    if (!vis[v]) {
                        vis[v] = true;
                        q.add(new int[]{v, u});
                    } else if (v != parent) {
                        return true;                 // visited by another path
                    }
                }
            }
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — DFS with a parent parameter
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same idea in DFS: dfs(u, parent). For each neighbour v: if unvisited, recurse and
    // ?    propagate true; else if v != parent, it's a back edge, so a cycle. O(V + E)."
    //
    // * DRY RUN (triangle: adj = {0:[1,2], 1:[0,2], 2:[0,1]}, entered as dfs(0, -1))
    //   Each call carries the vertex it came FROM, so the edge back to the parent can be
    //   ignored without mistaking it for a cycle.
    //    at | neighbour | verdict
    //     0 |     1     | unvisited -> recurse into 1 with parent 0
    //     1 |     0     | visited, but it IS the parent -> ignore
    //     1 |     2     | unvisited -> recurse into 2 with parent 1
    //     2 |     0     | visited and NOT the parent -> cycle found
    //   -> true.
    //   The parent check is the whole correctness argument, and it is why -1 is passed
    //   at the top: the start vertex has no parent, so no neighbour is exempt.
    //   It also assumes no parallel edges. With two edges between u and v, the second
    //   one is a genuine cycle but looks exactly like the parent edge, so this would
    //   wrongly report false — worth stating if the interviewer asks about multigraphs.
    //   (On the path 0-1-2-3 every back-edge is the parent, so it returns false.)
    //
    // * COMPLEXITY: Time O(V + E), Space O(V) recursion.
    // =================================================================================
    static boolean hasCycleDfs(int V, List<List<Integer>> adj) {
        boolean[] vis = new boolean[V];
        for (int s = 0; s < V; s++)
            if (!vis[s] && dfs(s, -1, adj, vis)) return true;
        return false;
    }

    private static boolean dfs(int u, int parent, List<List<Integer>> adj, boolean[] vis) {
        vis[u] = true;
        for (int v : adj.get(u)) {
            if (!vis[v]) {
                if (dfs(v, u, adj, vis)) return true;
            } else if (v != parent) {
                return true;                         // back edge
            }
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 3 — Disjoint Set Union
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I process each edge once (u < v to avoid duplicates). If find(u) == find(v), u and v
    // ?    are already connected, and this edge closes a cycle. Otherwise I union them.
    // ?    O(E α(V))."
    //
    // * DRY RUN (triangle: adj = {0:[1,2], 1:[0,2], 2:[0,1]})
    //   Union each edge; if its two endpoints are ALREADY in the same set, that edge
    //   closes a cycle. The u > v guard processes each undirected edge once rather than
    //   twice (as 0-1 and again as 1-0).
    //    edge | roots   | action                  | parent after
    //    0-1  | 0 and 1 | different -> union      | [1, 1, 2, 3]
    //    0-2  | 1 and 2 | different -> union      | [1, 2, 2, 3]
    //    1-2  | 2 and 2 | SAME -> cycle found     | —
    //   -> true.
    //   Note the roots for edge 0-2: find(0) walks 0 -> 1 and returns 1, not 0. That
    //   chain is why the production version adds path compression; without it find()
    //   degrades to O(V) on a long chain.
    //   This version unions blindly (p[a] = b) with no balancing, which is fine for
    //   cycle detection but is the thing to fix if asked for a general-purpose DSU.
    //
    // * COMPLEXITY: Time O(V + E α(V)), Space O(V).
    // =================================================================================
    static boolean hasCycleDsu(int V, List<List<Integer>> adj) {
        int[] p = new int[V];
        for (int i = 0; i < V; i++) p[i] = i;
        for (int u = 0; u < V; u++) {
            for (int v : adj.get(u)) {
                if (u > v) continue;                 // each undirected edge once
                int a = find(p, u), b = find(p, v);
                if (a == b) return true;
                p[a] = b;
            }
        }
        return false;
    }

    private static int find(int[] p, int x) {
        while (p[x] != x) { p[x] = p[p[x]]; x = p[x]; }
        return x;
    }

    public static void main(String[] args) {
        List<List<Integer>> path = List.of(List.of(1), List.of(0, 2), List.of(1, 3), List.of(2));
        List<List<Integer>> tri = List.of(List.of(1, 2), List.of(0, 2), List.of(0, 1), List.of());
        System.out.println(hasCycleBfs(4, path) + " " + hasCycleDfs(4, path) + " " + hasCycleDsu(4, path));   // false x3
        System.out.println(hasCycleBfs(4, tri) + " " + hasCycleDfs(4, tri) + " " + hasCycleDsu(4, tri));      // true x3
    }
}
