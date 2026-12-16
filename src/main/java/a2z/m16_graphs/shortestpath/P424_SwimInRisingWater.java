package a2z.m16_graphs.shortestpath;

import java.util.ArrayDeque;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * =====================================================================================
 * #424 Swim in Rising Water
 * https://takeuforward.org/practice/dsa/swim-in-rising-water
 * =====================================================================================
 *
 * PROBLEM
 *   n x n grid of distinct elevations 0..n^2-1. At time t you can swim between adjacent
 *   cells whose elevations are both <= t. Least time to get from (0,0) to (n-1,n-1).
 *     [[0,2],[1,3]]  ->  3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "The time for a route is the MAX elevation on it (including start and end). Minimise
 *  the max: a bottleneck path, same family as Path With Minimum Effort.
 *  1. Binary search t + BFS/DFS reachability: O(n^2 log n^2).
 *  2. Dijkstra / min-heap 'flood': always expand the lowest reachable cell, tracking the
 *     max seen. O(n^2 log n).
 *  (3. Union-Find, adding cells in increasing elevation until the corners connect.)"
 * =====================================================================================
 */
public class P424_SwimInRisingWater {

    private static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — Binary search on time + BFS
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If I can finish by time t, I can finish by any later t, so feasibility is monotonic.
    // ?    Search t in [grid[0][0], n^2 - 1] and check with a BFS over cells with elevation
    // ?    <= t. O(n^2 log n^2)."
    //
    // * DRY RUN (grid = [[0,2], [1,3]])
    //   Guess a time t, then ask whether the destination is reachable using only cells
    //   whose elevation is at most t. Reachability is monotone in t, so binary search
    //   applies; the range starts at grid[0][0] (you cannot start before your own cell
    //   floods) and ends at n*n - 1 (the largest elevation present).
    //    lo | hi | mid | canReach(mid) ?           | next
    //     0 |  3 |  1  | no — (1,1) holds 3        | lo = 2
    //     2 |  3 |  2  | no — still blocked by 3   | lo = 3
    //   lo == hi == 3 -> 3.
    //   At t = 3 the path is (0,0) -> (1,0) -> (1,1), elevations 0, 1, 3, all within the
    //   limit.
    //   Each probe is a fresh BFS, so the cost is O(n^2 log(n^2)); the Dijkstra-style
    //   "minimise the maximum elevation along the path" version does it in one pass.
    //   Starting lo at grid[0][0] rather than 0 matters on grids whose entry cell is
    //   itself high — with lo = 0 the first probes are wasted on times that cannot even
    //   reach the start.
    //
    // =================================================================================
    static int swimBinarySearch(int[][] g) {
        int n = g.length, lo = g[0][0], hi = n * n - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (canReach(g, mid)) hi = mid; else lo = mid + 1;
        }
        return lo;
    }

    private static boolean canReach(int[][] g, int t) {
        int n = g.length;
        if (g[0][0] > t) return false;
        boolean[][] vis = new boolean[n][n];
        Queue<int[]> q = new ArrayDeque<>();
        q.add(new int[]{0, 0});
        vis[0][0] = true;
        while (!q.isEmpty()) {
            int[] c = q.poll();
            if (c[0] == n - 1 && c[1] == n - 1) return true;
            for (int d = 0; d < 4; d++) {
                int r = c[0] + DR[d], cc = c[1] + DC[d];
                if (r >= 0 && cc >= 0 && r < n && cc < n && !vis[r][cc] && g[r][cc] <= t) {
                    vis[r][cc] = true;
                    q.add(new int[]{r, cc});
                }
            }
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: min-heap expansion (Dijkstra on max)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a min-heap of frontier cells keyed by elevation, starting at (0,0). I always
    // ?    pop the lowest cell; the answer so far is the max elevation popped. When I pop the
    // ?    bottom-right cell, that max is the minimum possible time, because I only ever went
    // ?    higher when forced to. O(n^2 log n)."
    //
    // * DRY RUN ([[0,2],[1,3]]): pop 0 (max 0) -> push 2, 1 ; pop 1 (max 1) -> push 3 ;
    //   pop 2 (max 2) ; pop 3 = target (max 3) -> 3
    // * COMPLEXITY: Time O(n^2 log n), Space O(n^2).
    // =================================================================================
    static int swim(int[][] g) {
        int n = g.length, ans = 0;
        boolean[][] vis = new boolean[n][n];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[]{g[0][0], 0, 0});
        vis[0][0] = true;
        while (!pq.isEmpty()) {
            int[] c = pq.poll();
            ans = Math.max(ans, c[0]);               // water must reach this height
            if (c[1] == n - 1 && c[2] == n - 1) return ans;
            for (int d = 0; d < 4; d++) {
                int r = c[1] + DR[d], cc = c[2] + DC[d];
                if (r >= 0 && cc >= 0 && r < n && cc < n && !vis[r][cc]) {
                    vis[r][cc] = true;
                    pq.add(new int[]{g[r][cc], r, cc});
                }
            }
        }
        return ans;
    }

    public static void main(String[] args) {
        int[][] g = {{0, 2}, {1, 3}};
        int[][] g2 = {{0, 1, 2, 3, 4}, {24, 23, 22, 21, 5}, {12, 13, 14, 15, 16}, {11, 17, 18, 19, 20}, {10, 9, 8, 7, 6}};
        System.out.println(swimBinarySearch(g) + " " + swim(g));     // 3 3
        System.out.println(swimBinarySearch(g2) + " " + swim(g2));   // 16 16
    }
}
