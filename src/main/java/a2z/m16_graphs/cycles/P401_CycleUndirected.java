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
