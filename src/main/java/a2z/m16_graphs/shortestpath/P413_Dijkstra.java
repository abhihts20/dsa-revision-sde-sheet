package a2z.m16_graphs.shortestpath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.TreeSet;

/**
 * =====================================================================================
 * #413 Dijkstra's algorithm
 * https://takeuforward.org/practice/dsa/dijkstra's-algorithm
 * =====================================================================================
 *
 * PROBLEM
 *   Undirected weighted graph with NON-NEGATIVE weights; shortest distance from S to all.
 *     V = 3, edges = [[0,1,4],[0,2,1],[2,1,2]], S = 0  ->  [0, 3, 1]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT (greedy): "Among unfinalised vertices, the one with the smallest tentative
 * distance is already optimal, because any other route to it would pass through a vertex
 * that is at least as far, plus non-negative edges. So I finalise it and relax its edges."
 *
 * Why non-negative? A negative edge could later make an already finalised vertex cheaper,
 * which breaks the greedy argument. (Use Bellman-Ford then.)
 *
 * | Implementation                  | Time              | Notes                         |
 * |---------------------------------|-------------------|-------------------------------|
 * | Array scan for min (classic)    | O(V^2)            | best for dense graphs         |
 * | Min-heap (lazy deletion)        | O((V + E) log V)  | standard in interviews        |
 * | TreeSet (decrease-key emulated) | O((V + E) log V)  | removes stale entries         |
 *
 * Why a priority queue and not a plain queue? A FIFO queue works but re-relaxes vertices
 * many times; the PQ ensures each vertex is finalised once, in distance order.
 * =====================================================================================
 */
public class P413_Dijkstra {

    static List<List<int[]>> adjacency(int V, int[][] edges) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) {
            adj.get(e[0]).add(new int[]{e[1], e[2]});
            adj.get(e[1]).add(new int[]{e[0], e[2]});
        }
        return adj;
    }

    // =================================================================================
    // * APPROACH 1 — O(V^2) array-based Dijkstra
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dist[] = infinity, dist[S] = 0. V times: pick the unfinalised vertex with the
    // ?    smallest dist by a linear scan, finalise it, and relax its edges. O(V^2 + E). On
    // ?    dense graphs (E ~ V^2) this is actually optimal."
    //
    // * DRY RUN (V = 3, edges 0-1 weight 4, 0-2 weight 1, 2-1 weight 2, source 0)
    //   No heap: each round scans all V vertices for the nearest unfinished one.
    //    iter | scan picks u | dist[u] | relaxations        | dist after
    //     0   |      0       |    0    | 1 -> 4, 2 -> 1     | [0, 4, 1]
    //     1   |      2       |    1    | 1 -> 1 + 2 = 3     | [0, 3, 1]
    //     2   |      1       |    3    | nothing improves   | [0, 3, 1]
    //   -> [0, 3, 1]. Vertex 1 ends at 3 via 0 -> 2 -> 1, beating the direct edge of 4.
    //   The u == -1 break handles unreachable vertices: once every remaining vertex is
    //   still at MAX_VALUE, no further progress is possible and the loop stops rather
    //   than overflowing on MAX_VALUE + weight.
    //   O(V^2) overall, which actually BEATS the heap version on dense graphs where
    //   E approaches V^2 — worth saying, since the heap is usually presented as
    //   strictly better.
    //
    // =================================================================================
    static int[] dijkstraArray(int V, int[][] edges, int S) {
        List<List<int[]>> adj = adjacency(V, edges);
        int[] dist = new int[V];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[S] = 0;
        boolean[] done = new boolean[V];
        for (int it = 0; it < V; it++) {
            int u = -1;
            for (int i = 0; i < V; i++)
                if (!done[i] && dist[i] != Integer.MAX_VALUE && (u == -1 || dist[i] < dist[u])) u = i;
            if (u == -1) break;                      // rest unreachable
            done[u] = true;
            for (int[] e : adj.get(u))
                if (dist[u] + e[1] < dist[e[0]]) dist[e[0]] = dist[u] + e[1];
        }
        return dist;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (sparse): min-heap with lazy deletion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I push (0, S) into a min-heap ordered by distance. Pop (d, u); if d > dist[u], it's
    // ?    a stale entry, so skip. Otherwise relax each edge (u, v, w): if dist[u] + w <
    // ?    dist[v], update dist[v] and push (dist[v], v). I don't delete old entries; the
    // ?    staleness check handles them. Each edge pushes at most once, so the heap holds
    // ?    O(E) entries: O(E log E) = O(E log V)."
    //
    // * ALGORITHM
    //   dist[*] = INF ; dist[S] = 0 ; pq.add((0, S))
    //   while pq: (d, u) = poll ; if d > dist[u] continue ; for (v, w): relax and push
    //
    // * DRY RUN (S = 0)
    //   pop (0,0): dist1 = 4, dist2 = 1 -> pq {(1,2),(4,1)}
    //   pop (1,2): dist1 = min(4, 1+2) = 3 -> push (3,1)
    //   pop (3,1): neighbours no improvement ; pop (4,1): stale (4 > 3) skip -> [0, 3, 1]
    //
    // WHY IT WORKS: the popped minimum can't be improved later, since all other paths go
    //   through vertices with distance >= d, plus non-negative edges.
    // ! EDGE CASES: unreachable vertices stay INF ; zero-weight edges are fine ; negative edges are NOT.
    // * COMPLEXITY: Time O((V + E) log V), Space O(V + E).
    // =================================================================================
    static int[] dijkstra(int V, int[][] edges, int S) {
        List<List<int[]>> adj = adjacency(V, edges);
        int[] dist = new int[V];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[S] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[0], b[0]));
        pq.add(new int[]{0, S});
        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int d = top[0], u = top[1];
            if (d > dist[u]) continue;               // stale entry
            for (int[] e : adj.get(u)) {
                int v = e[0], w = e[1];
                if (d + w < dist[v]) {               // relaxation
                    dist[v] = d + w;
                    pq.add(new int[]{dist[v], v});
                }
            }
        }
        return dist;
    }

    // =================================================================================
    // * APPROACH 3 — TreeSet (true decrease-key)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A TreeSet of (dist, node) lets me REMOVE the old entry before inserting the
    // ?    improved one, so the set never holds more than V entries. Same O((V + E) log V)
    // ?    and less memory. This is the C++ 'set' version of Dijkstra."
    //
    // * DRY RUN (V = 3, edges 0-1 weight 4, 0-2 weight 1, 2-1 weight 2, source 0)
    //   The TreeSet is kept ordered by (distance, vertex) and holds AT MOST one entry
    //   per vertex, because an improved distance erases the old key before inserting
    //   the new one — a true decrease-key, which a PriorityQueue cannot do.
    //    poll   | actions                        | set after    | dist
    //    (0,0)  | add (4,1), add (1,2)           | {(1,2),(4,1)}| [0, 4, 1]
    //    (1,2)  | erase (4,1), add (3,1)         | {(3,1)}      | [0, 3, 1]
    //    (3,1)  | nothing improves               | {}           | [0, 3, 1]
    //   -> [0, 3, 1].
    //   Compare the heap version on the same input: it leaves the stale (4,1) in place
    //   and discards it on pop, so the heap can grow to O(E) entries. The TreeSet stays
    //   at O(V).
    //   The comparator must break ties on the vertex id, not just the distance —
    //   a TreeSet treats "compares equal" as "is the same element", so two vertices at
    //   the same distance would silently collapse into one.
    //
    // =================================================================================
    static int[] dijkstraSet(int V, int[][] edges, int S) {
        List<List<int[]>> adj = adjacency(V, edges);
        int[] dist = new int[V];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[S] = 0;
        TreeSet<int[]> set = new TreeSet<>((a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1]));
        set.add(new int[]{0, S});
        while (!set.isEmpty()) {
            int[] top = set.pollFirst();
            int u = top[1];
            for (int[] e : adj.get(u)) {
                int v = e[0], w = e[1];
                if (dist[u] + w < dist[v]) {
                    if (dist[v] != Integer.MAX_VALUE) set.remove(new int[]{dist[v], v});   // erase old key
                    dist[v] = dist[u] + w;
                    set.add(new int[]{dist[v], v});
                }
            }
        }
        return dist;
    }

    public static void main(String[] args) {
        int[][] e = {{0, 1, 4}, {0, 2, 1}, {2, 1, 2}};
        System.out.println(Arrays.toString(dijkstraArray(3, e, 0)) + " " + Arrays.toString(dijkstra(3, e, 0)) + " " + Arrays.toString(dijkstraSet(3, e, 0)));
    }
}
