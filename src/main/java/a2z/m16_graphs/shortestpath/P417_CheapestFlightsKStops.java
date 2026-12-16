package a2z.m16_graphs.shortestpath;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

/**
 * =====================================================================================
 * #417 Cheapest flight within K stops
 * https://takeuforward.org/practice/dsa/cheapest-flight-within-k-stops
 * =====================================================================================
 *
 * PROBLEM
 *   Directed flights [from, to, price]. Cheapest price src -> dst using at most k
 *   intermediate stops (so at most k + 1 edges); -1 if none.
 *     n = 3, [[0,1,100],[1,2,100],[0,2,500]], 0 -> 2, k = 0  ->  500
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * PITFALL: "Plain Dijkstra by price fails. It would settle node 1 via the cheap route and
 * then reject a pricier route that uses FEWER stops, which could be the only valid one.
 * The constraint is on STOPS, so I prioritise by stops."
 *
 * 1. BFS level-by-stops (Striver): queue of (stops, node, cost); since stops increase by
 *    1 per level, a plain queue is ordered by stops. Relax dist[v] when cost improves and
 *    stops <= k. O(E * k) roughly.
 * 2. Bellman-Ford limited to k + 1 rounds, using a COPY of dist per round so one round
 *    extends paths by exactly one edge. O(k * E). Very clean.
 * =====================================================================================
 */
public class P417_CheapestFlightsKStops {

    // =================================================================================
    // * APPROACH 1 — BFS by number of stops
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Queue holds (stops, node, cost), starting with (0, src, 0). Pop; if stops > k, skip
    // ?    it (we can't extend further). For each flight u -> v with price p, if cost + p <
    // ?    dist[v], update dist[v] and push (stops + 1, v, cost + p). Because the queue is
    // ?    ordered by stops, a cheaper-but-longer path never blocks a valid shorter one. The
    // ?    answer is dist[dst]."
    //
    // * DRY RUN (k = 0): pop (0,0,0): dist1=100 push (1,1,100) ; dist2=500 push (1,2,500)
    //   pop (1,1,100): stops 1 > k=0 -> skip ; pop (1,2,500) skip -> dist2 = 500
    //
    // NOTE: pushing (stops+1) for v then skipping when stops > k means the last edge used has
    //   stops <= k intermediate cities: correct.
    // * COMPLEXITY: Time O(E * k) in practice, Space O(n + E).
    // =================================================================================
    static int cheapestBfs(int n, int[][] flights, int src, int dst, int k) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] f : flights) adj.get(f[0]).add(new int[]{f[1], f[2]});
        int[] dist = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[src] = 0;
        Queue<int[]> q = new ArrayDeque<>();
        q.add(new int[]{0, src, 0});
        while (!q.isEmpty()) {
            int[] c = q.poll();
            int stops = c[0], u = c[1], cost = c[2];
            if (stops > k) continue;                 // can't add another edge
            for (int[] e : adj.get(u)) {
                if (cost + e[1] < dist[e[0]]) {
                    dist[e[0]] = cost + e[1];
                    q.add(new int[]{stops + 1, e[0], cost + e[1]});
                }
            }
        }
        return dist[dst] == Integer.MAX_VALUE ? -1 : dist[dst];
    }

    // =================================================================================
    // * APPROACH 2 — Bellman-Ford with k + 1 rounds
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "After round i, dist holds the cheapest cost using at most i edges, provided each
    // ?    round reads from the PREVIOUS round's array (otherwise one round could chain
    // ?    several edges). k stops = k + 1 edges = k + 1 rounds. O(k * E)."
    //
    // * DRY RUN (flights = [[0,1,100], [1,2,100], [0,2,500]], src 0, dst 2)
    //   Rounds are the point: with at most k stops a path may use at most k + 1 edges,
    //   so exactly k + 1 relaxation rounds are run.
    //   k = 0 (one edge allowed):
    //    round 0 | dist = [0, 100, 500]   -> answer 500, the direct flight
    //   k = 1 (two edges allowed):
    //    round 0 | dist = [0, 100, 500]
    //    round 1 | dist = [0, 100, 200]   -> answer 200, via 0 -> 1 -> 2
    //   The clone is what enforces the hop limit: each round reads only the PREVIOUS
    //   round's distances, so a single round can never chain two edges together. Relax
    //   in place instead and 0 -> 1 -> 2 would both complete in round 0, returning 200
    //   even when k = 0 forbids it.
    //   That one line is the difference between this and textbook Bellman-Ford, and it
    //   is the thing an interviewer is checking for.
    //
    // * COMPLEXITY: Time O(k * E), Space O(n).
    // =================================================================================
    static int cheapestBellman(int n, int[][] flights, int src, int dst, int k) {
        int[] dist = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[src] = 0;
        for (int round = 0; round <= k; round++) {
            int[] next = dist.clone();               // read from previous round only
            for (int[] f : flights)
                if (dist[f[0]] != Integer.MAX_VALUE && dist[f[0]] + f[2] < next[f[1]]) next[f[1]] = dist[f[0]] + f[2];
            dist = next;
        }
        return dist[dst] == Integer.MAX_VALUE ? -1 : dist[dst];
    }

    public static void main(String[] args) {
        int[][] f = {{0, 1, 100}, {1, 2, 100}, {0, 2, 500}};
        System.out.println(cheapestBfs(3, f, 0, 2, 0) + " " + cheapestBellman(3, f, 0, 2, 0));   // 500 500
        System.out.println(cheapestBfs(3, f, 0, 2, 1) + " " + cheapestBellman(3, f, 0, 2, 1));   // 200 200
    }
}
