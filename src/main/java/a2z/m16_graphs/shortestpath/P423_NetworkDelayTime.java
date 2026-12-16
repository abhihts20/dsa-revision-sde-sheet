package a2z.m16_graphs.shortestpath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #423 Network Delay Time
 * https://takeuforward.org/practice/dsa/network-delay-time
 * =====================================================================================
 *
 * PROBLEM
 *   A signal starts at k (nodes 1..n) along directed weighted edges. Time until all nodes
 *   receive it, or -1.
 *     times = [[2,1,1],[2,3,1],[3,4,1]], n = 4, k = 2  ->  2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "The signal reaches each node at its shortest-path distance from k, so the answer is the
 *  MAX shortest distance, or -1 if any node is unreachable. Non-negative weights, so I use
 *  Dijkstra: O(E log V). Bellman-Ford O(V*E) works too, as a simpler brute."
 * =====================================================================================
 */
public class P423_NetworkDelayTime {

    // =================================================================================
    // * APPROACH 1 — Bellman-Ford
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Relax every edge n - 1 times, then take the max. O(n * E)."
    //
    // * DRY RUN (times = [[2,1,1], [2,3,1], [3,4,1]], n = 4, source k = 2)
    //   Bellman-Ford relaxes EVERY edge, V - 1 = 3 times over, with no notion of which
    //   vertex is nearest.
    //    round | relaxations            | dist for nodes 1..4
    //      1   | 1 -> 1, 3 -> 1, 4 -> 2 | [1, 0, 1, 2]
    //      2   | nothing changes        | [1, 0, 1, 2]
    //      3   | nothing changes        | [1, 0, 1, 2]
    //   All four nodes are reachable, so the answer is the maximum, -> 2.
    //   One round sufficed here only because the edge list happens to be in path order;
    //   reverse it and round 1 would propagate just one hop. V - 1 rounds is the bound
    //   because a shortest path has at most V - 1 edges, so a round propagates at least
    //   one more hop of it.
    //   Any node still at MAX_VALUE means the signal never reaches it, hence the -1.
    //   Dijkstra is faster here (all weights are positive); Bellman-Ford's advantage is
    //   tolerating negative weights, which this problem does not have.
    //
    // =================================================================================
    static int delayBellman(int[][] times, int n, int k) {
        long[] dist = new long[n + 1];
        Arrays.fill(dist, Long.MAX_VALUE);
        dist[k] = 0;
        for (int r = 1; r < n; r++)
            for (int[] t : times)
                if (dist[t[0]] != Long.MAX_VALUE && dist[t[0]] + t[2] < dist[t[1]]) dist[t[1]] = dist[t[0]] + t[2];
        long ans = 0;
        for (int i = 1; i <= n; i++) {
            if (dist[i] == Long.MAX_VALUE) return -1;
            ans = Math.max(ans, dist[i]);
        }
        return (int) ans;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Dijkstra
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Heap Dijkstra from k. When it's done, any INF means unreachable, so return -1;
    // ?    otherwise the max distance is when the last node hears the signal."
    //
    // * DRY RUN: from 2: dist1=1, dist3=1 ; pop 1 ; pop 3: dist4=2 ; max(0,1,1,2) = 2
    // * COMPLEXITY: Time O((V + E) log V), Space O(V + E).
    // =================================================================================
    static int delayDijkstra(int[][] times, int n, int k) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) adj.add(new ArrayList<>());
        for (int[] t : times) adj.get(t[0]).add(new int[]{t[1], t[2]});
        int[] dist = new int[n + 1];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[k] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[]{0, k});
        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            if (top[0] > dist[top[1]]) continue;
            for (int[] e : adj.get(top[1])) {
                if (top[0] + e[1] < dist[e[0]]) {
                    dist[e[0]] = top[0] + e[1];
                    pq.add(new int[]{dist[e[0]], e[0]});
                }
            }
        }
        int ans = 0;
        for (int i = 1; i <= n; i++) {
            if (dist[i] == Integer.MAX_VALUE) return -1;
            ans = Math.max(ans, dist[i]);
        }
        return ans;
    }

    public static void main(String[] args) {
        int[][] t = {{2, 1, 1}, {2, 3, 1}, {3, 4, 1}};
        System.out.println(delayBellman(t, 4, 2) + " " + delayDijkstra(t, 4, 2));   // 2 2
    }
}
