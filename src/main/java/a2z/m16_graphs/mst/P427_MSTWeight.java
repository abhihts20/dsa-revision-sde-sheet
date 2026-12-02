package a2z.m16_graphs.mst;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #427 Find the MST weight (+ #425 MST theory)
 * https://takeuforward.org/practice/dsa/find-the-mst-weight
 * =====================================================================================
 *
 * PROBLEM
 *   Total weight of a minimum spanning tree of a connected weighted undirected graph.
 *     V = 3, edges 0-1 (5), 1-2 (3), 0-2 (1)  ->  4
 *
 * -------------------------------------------------------------------------------------
 * MST THEORY (#425): WHAT TO SAY
 * -------------------------------------------------------------------------------------
 *   - Spanning tree: V - 1 edges connecting all V vertices, with no cycle. The MST has
 *     minimum total weight.
 *   - CUT PROPERTY: for any split of the vertices into two sides, the lightest edge
 *     crossing it belongs to some MST. Both greedy algorithms are applications of it.
 *   - Prim: grow ONE tree from a start vertex, always adding the cheapest edge leaving it.
 *     Heap: O(E log V). Good for dense graphs and adjacency lists.
 *   - Kruskal: sort ALL edges, then add each edge that doesn't form a cycle (checked with
 *     DSU). O(E log E). Good for edge lists and sparse graphs.
 * =====================================================================================
 */
public class P427_MSTWeight {

    // =================================================================================
    // * APPROACH 1 — Prim's algorithm (min-heap)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I push (0, start) into a min-heap. Pop the cheapest (w, u); if u is already in the
    // ?    MST, skip it (a stale, more expensive entry). Otherwise add u, add w to the total,
    // ?    and push (edgeWeight, v) for every neighbour v not in the MST. By the cut property,
    // ?    the cheapest edge leaving the current tree is always safe. O(E log V)."
    //
    // * DRY RUN: pop (0,0) -> push (5,1), (1,2) ; pop (1,2) total 1 -> push (3,1) ;
    //   pop (3,1) total 4 ; pop (5,1) stale -> 4
    // * COMPLEXITY: Time O(E log V), Space O(V + E).
    // =================================================================================
    static int primMST(int V, int[][] edges) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(new int[]{e[1], e[2]}); adj.get(e[1]).add(new int[]{e[0], e[2]}); }
        boolean[] inMst = new boolean[V];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[]{0, 0});
        int total = 0;
        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int w = top[0], u = top[1];
            if (inMst[u]) continue;                  // already connected more cheaply
            inMst[u] = true;
            total += w;
            for (int[] e : adj.get(u)) if (!inMst[e[0]]) pq.add(new int[]{e[1], e[0]});
        }
        return total;
    }

    // =================================================================================
    // * APPROACH 2 — Kruskal's algorithm (sort + DSU)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Sort edges by weight. For each edge, if its endpoints are in different DSU
    // ?    components, take it (add the weight, union them); otherwise it would make a cycle,
    // ?    so skip it. Stop after V - 1 edges. Sorting dominates: O(E log E)."
    //
    // * DRY RUN: sorted (0-2,1), (1-2,3), (0-1,5) -> take 1, take 3 -> 2 edges = V - 1 -> 4
    // * COMPLEXITY: Time O(E log E), Space O(V).
    // =================================================================================
    static int kruskalMST(int V, int[][] edges) {
        int[][] es = edges.clone();
        Arrays.sort(es, (a, b) -> a[2] - b[2]);
        P426_DisjointSet.DisjointSet ds = new P426_DisjointSet.DisjointSet(V);
        int total = 0, used = 0;
        for (int[] e : es) {
            if (ds.findParent(e[0]) != ds.findParent(e[1])) {
                ds.unionBySize(e[0], e[1]);
                total += e[2];
                if (++used == V - 1) break;
            }
        }
        return total;
    }

    public static void main(String[] args) {
        int[][] e = {{0, 1, 5}, {1, 2, 3}, {0, 2, 1}};
        System.out.println(primMST(3, e) + " " + kruskalMST(3, e));   // 4 4
    }
}
