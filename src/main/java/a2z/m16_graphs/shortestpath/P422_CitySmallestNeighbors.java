package a2z.m16_graphs.shortestpath;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #422 Find the city with the smallest number of neighbors at a threshold distance
 * https://takeuforward.org/practice/dsa/find-the-city-with-the-smallest-number-of-neighbors
 * =====================================================================================
 *
 * PROBLEM
 *   Return the city reaching the fewest other cities within distanceThreshold (shortest
 *   path distance); on a tie, return the largest-numbered city.
 *     n = 4, [[0,1,3],[1,2,1],[1,3,4],[2,3,1]], threshold = 4  ->  3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "I need distances between ALL pairs, so: Floyd-Warshall O(n^3) (n <= 100, very simple),
 *  or Dijkstra from each city O(n * E log n), which is better on sparse graphs. Then for
 *  each city count dist <= threshold, and pick min count, iterating cities in increasing
 *  order with <= so ties go to the larger index."
 * =====================================================================================
 */
public class P422_CitySmallestNeighbors {

    // =================================================================================
    // * APPROACH 1 — Floyd-Warshall
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Build the dist matrix (INF, 0 on the diagonal, both directions for each edge), run
    // ?    Floyd-Warshall, then count reachable cities per row."
    //
    // * DRY RUN: counts -> city0: {1(3),2(4)} = 2 ; city1: 3 ; city2: 3 ; city3: {2(1),1(2)} = 2
    //   min 2, tie between 0 and 3 -> 3
    // * COMPLEXITY: Time O(n^3), Space O(n^2).
    // =================================================================================
    static int findCityFloyd(int n, int[][] edges, int threshold) {
        int INF = (int) 1e9;
        int[][] d = new int[n][n];
        for (int[] row : d) Arrays.fill(row, INF);
        for (int i = 0; i < n; i++) d[i][i] = 0;
        for (int[] e : edges) { d[e[0]][e[1]] = e[2]; d[e[1]][e[0]] = e[2]; }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (d[i][k] + d[k][j] < d[i][j]) d[i][j] = d[i][k] + d[k][j];   // INF+INF fits in int (2e9 < 2^31)
        return pick(d, threshold);
    }

    // =================================================================================
    // * APPROACH 2 — Dijkstra from every city
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Same counting, distances from n heap-Dijkstra runs.
    // ?   O(n * (n + E) log n), better for sparse graphs."
    //
    // * DRY RUN (n = 4, edges {0-1:3, 1-2:1, 1-3:4, 2-3:1}, threshold 4)
    //   One Dijkstra per city, then count how many OTHER cities fall within the
    //   threshold.
    //    city | distances to 0,1,2,3 | within 4 (excluding itself)
    //     0   | [0, 3, 4, 5]         | 1 and 2          -> 2
    //     1   | [3, 0, 1, 2]         | 0, 2 and 3       -> 3
    //     2   | [4, 1, 0, 1]         | 0, 1 and 3       -> 3
    //     3   | [5, 2, 1, 0]         | 1 and 2          -> 2
    //   -> 3. Cities 0 and 3 tie at 2 neighbours, and the problem asks for the LARGEST
    //   index among the tied minimum, so city 3 wins over city 0.
    //   That tie-break is the detail to get right — iterating upward and using >= rather
    //   than > keeps the later index, which is what "greatest number" requires.
    //   Note 0 -> 2 costs 4 via 0 -> 1 -> 2 (3 + 1) and counts, since the threshold is
    //   inclusive.
    //
    // =================================================================================
    static int findCityDijkstra(int n, int[][] edges, int threshold) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) { adj.get(e[0]).add(new int[]{e[1], e[2]}); adj.get(e[1]).add(new int[]{e[0], e[2]}); }
        int[][] d = new int[n][];
        for (int s = 0; s < n; s++) {
            int[] dist = new int[n];
            Arrays.fill(dist, (int) 1e9);
            dist[s] = 0;
            PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
            pq.add(new int[]{0, s});
            while (!pq.isEmpty()) {
                int[] t = pq.poll();
                if (t[0] > dist[t[1]]) continue;
                for (int[] e : adj.get(t[1]))
                    if (t[0] + e[1] < dist[e[0]]) { dist[e[0]] = t[0] + e[1]; pq.add(new int[]{dist[e[0]], e[0]}); }
            }
            d[s] = dist;
        }
        return pick(d, threshold);
    }

    private static int pick(int[][] d, int threshold) {
        int best = -1, bestCnt = Integer.MAX_VALUE;
        for (int i = 0; i < d.length; i++) {
            int cnt = 0;
            for (int j = 0; j < d.length; j++) if (i != j && d[i][j] <= threshold) cnt++;
            if (cnt <= bestCnt) { bestCnt = cnt; best = i; }   // <= -> larger index wins ties
        }
        return best;
    }

    public static void main(String[] args) {
        int[][] e = {{0, 1, 3}, {1, 2, 1}, {1, 3, 4}, {2, 3, 1}};
        System.out.println(findCityFloyd(4, e, 4) + " " + findCityDijkstra(4, e, 4));   // 3 3
    }
}
