package a2z.m16_graphs.cycles;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #402 Bipartite graph
 * https://takeuforward.org/practice/dsa/bipartite-graph
 * =====================================================================================
 *
 * PROBLEM
 *   Can the vertices be split into two sets so every edge crosses between them? That is,
 *   is the graph 2-colourable?
 *     V = 3, edges = [[0,1],[1,2],[2,0]]  ->  false   (odd cycle)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Try to 2-colour greedily: give the start colour 0, its neighbours colour 1,
 * theirs 0, and so on. The colouring is FORCED, so if I ever see an edge with both ends the
 * same colour, the graph isn't bipartite. Equivalently, a graph is bipartite iff it has
 * no ODD-length cycle."
 * Approaches: BFS colouring, DFS colouring (both O(V + E)); DSU (union each vertex's
 *   neighbours together, and fail if a vertex ends up in its neighbour's set).
 * Remember: handle disconnected graphs by starting from every uncoloured vertex.
 * =====================================================================================
 */
public class P402_BipartiteGraph {

    static List<List<Integer>> adjacency(int V, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(e[1]); adj.get(e[1]).add(e[0]); }
        return adj;
    }

    // =================================================================================
    // * APPROACH 1 — BFS 2-colouring
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "colour[] starts at -1. For each uncoloured vertex I colour it 0 and BFS. For each
    // ?    neighbour: if uncoloured, give it 1 - colour[u] and enqueue; if it already has the
    // ?    SAME colour as u, return false. If all BFS runs finish, it's bipartite. O(V + E)."
    //
    // * DRY RUN (triangle): 0 -> colour 0 ; 1, 2 -> colour 1 ; pop 1: neighbour 2 has colour 1
    //   == colour[1] -> false.
    // * COMPLEXITY: Time O(V + E), Space O(V).
    // =================================================================================
    static boolean isBipartiteBfs(int V, int[][] edges) {
        List<List<Integer>> adj = adjacency(V, edges);
        int[] colour = new int[V];
        Arrays.fill(colour, -1);
        for (int s = 0; s < V; s++) {
            if (colour[s] != -1) continue;
            colour[s] = 0;
            Queue<Integer> q = new ArrayDeque<>();
            q.add(s);
            while (!q.isEmpty()) {
                int u = q.poll();
                for (int v : adj.get(u)) {
                    if (colour[v] == -1) {
                        colour[v] = 1 - colour[u];   // forced opposite colour
                        q.add(v);
                    } else if (colour[v] == colour[u]) {
                        return false;                // conflicting edge
                    }
                }
            }
        }
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — DFS 2-colouring
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "dfs(u, c): colour u with c; for each neighbour, if it's
    // ?   uncoloured recurse with 1 - c; if it has colour c, fail. O(V + E)."
    //
    // * DRY RUN (triangle: edges {0-1, 1-2, 2-0})
    //   Colour the start 0, then every neighbour the opposite colour (1 - c). A
    //   neighbour already holding the SAME colour means an odd cycle, so not bipartite.
    //    at | neighbour | colour state | verdict
    //     0 | —         | [0, -1, -1]  | start coloured 0
    //     1 | from 0    | [0, 1, -1]   | coloured 1
    //     2 | from 1    | [0, 1, 0]    | coloured 0
    //     2 |     0     | [0, 1, 0]    | 0 already has colour 0 -> CONFLICT
    //   -> false.
    //   On the square {0-1, 1-2, 2-3, 3-0} the colouring is [0, 1, 0, 1] and no conflict
    //   arises -> true. That is the general rule: a graph is bipartite exactly when it
    //   has no odd-length cycle, and the triangle is the smallest odd cycle.
    //   The outer loop over s is needed for disconnected graphs — each component gets
    //   its own colouring, and the colours of one component say nothing about another.
    //
    // * COMPLEXITY: Time O(V + E), Space O(V) recursion.
    // =================================================================================
    static boolean isBipartiteDfs(int V, int[][] edges) {
        List<List<Integer>> adj = adjacency(V, edges);
        int[] colour = new int[V];
        Arrays.fill(colour, -1);
        for (int s = 0; s < V; s++)
            if (colour[s] == -1 && !dfs(s, 0, adj, colour)) return false;
        return true;
    }

    private static boolean dfs(int u, int c, List<List<Integer>> adj, int[] colour) {
        colour[u] = c;
        for (int v : adj.get(u)) {
            if (colour[v] == -1) {
                if (!dfs(v, 1 - c, adj, colour)) return false;
            } else if (colour[v] == c) {
                return false;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        int[][] tri = {{0, 1}, {1, 2}, {2, 0}};
        int[][] sq = {{0, 1}, {1, 2}, {2, 3}, {3, 0}};
        System.out.println(isBipartiteBfs(3, tri) + " " + isBipartiteDfs(3, tri));   // false false
        System.out.println(isBipartiteBfs(4, sq) + " " + isBipartiteDfs(4, sq));     // true true
    }
}
