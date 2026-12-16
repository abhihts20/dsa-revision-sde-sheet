package a2z.m16_graphs.shortestpath;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.Queue;

/**
 * =====================================================================================
 * #416 Path with minimum effort
 * https://takeuforward.org/practice/dsa/path-with-minimum-effort
 * =====================================================================================
 *
 * PROBLEM
 *   Move 4-directionally from top-left to bottom-right. A route's effort is the MAX
 *   absolute height difference between consecutive cells. Minimise the effort.
 *     [[1,2,2],[3,8,2],[5,3,5]]  ->  2   (path 1,3,5,3,5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "This is a minimax (bottleneck) path. Two classic ways:
 *  1. Binary search on the answer E plus BFS: 'can I reach the end using only steps with
 *     diff <= E?' The predicate is monotonic. O(n*m log(maxH)).
 *  2. Modified Dijkstra: the cost of a path is max(edge) instead of sum. Dijkstra's greedy
 *     still holds because extending a path never DECREASES its max. O(n*m log(n*m))."
 * (A third option is Kruskal/DSU: add edges by increasing diff until start and end connect.)
 * =====================================================================================
 */
public class P416_PathWithMinimumEffort {

    private static final int[] DR = {-1, 1, 0, 0}, DC = {0, 0, -1, 1};

    // =================================================================================
    // * APPROACH 1 — Binary search on effort + BFS feasibility
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If effort E works, any larger E works too, so the answer is the smallest feasible E.
    // ?    I binary search E in [0, 10^6] and check feasibility with a BFS that only crosses
    // ?    edges with |diff| <= E. O(n*m * log(10^6))."
    //
    // * DRY RUN (heights = [[1,2,2], [3,8,2], [5,3,5]])
    //   Instead of minimising along the way, this GUESSES a maximum allowed step and
    //   asks a plain BFS whether the destination is reachable using only steps of that
    //   size or smaller. Feasibility is monotone — if a limit works, every larger limit
    //   works — so the answer can be binary searched.
    //    limit | reachable ?
    //      0   | no   (every move changes height)
    //      1   | no   (reaches (1,2) along the top, but 2 -> 5 is a step of 3)
    //      2   | YES  (1,2,2 across the top, then 2,2 down the right column)
    //   The search runs over [0, 1000000] and takes 20 iterations to converge:
    //    lo = 0, hi = 1000000, mid = 500000 -> reachable, hi = 500000
    //    lo = 0, hi = 500000,  mid = 250000 -> reachable, hi = 250000
    //    ... halving until lo == hi == 2
    //   -> 2.
    //   The cost is log(maxHeight) BFS passes rather than one Dijkstra, which is why
    //   the Dijkstra-on-effort version is preferred; this one is worth knowing because
    //   "binary search the answer, verify with BFS" generalises to problems where no
    //   single-pass formulation exists.
    //
    // =================================================================================
    static int minEffortBinarySearch(int[][] h) {
        int lo = 0, hi = 1_000_000;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (reachable(h, mid)) hi = mid;         // feasible -> try smaller
            else lo = mid + 1;
        }
        return lo;
    }

    private static boolean reachable(int[][] h, int limit) {
        int n = h.length, m = h[0].length;
        boolean[][] vis = new boolean[n][m];
        Queue<int[]> q = new ArrayDeque<>();
        q.add(new int[]{0, 0});
        vis[0][0] = true;
        while (!q.isEmpty()) {
            int[] c = q.poll();
            if (c[0] == n - 1 && c[1] == m - 1) return true;
            for (int d = 0; d < 4; d++) {
                int r = c[0] + DR[d], cc = c[1] + DC[d];
                if (r >= 0 && cc >= 0 && r < n && cc < m && !vis[r][cc] && Math.abs(h[r][cc] - h[c[0]][c[1]]) <= limit) {
                    vis[r][cc] = true;
                    q.add(new int[]{r, cc});
                }
            }
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Dijkstra on max-edge cost
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "effort[r][c] = the smallest maximum-step needed to reach (r, c). Start with 0 at the
    // ?    origin. Pop the cell with the smallest effort; for each neighbour, the candidate is
    // ?    max(current effort, |height diff|). If it's smaller than the neighbour's recorded
    // ?    effort, update and push. The first time I pop the destination, that effort is final.
    // ?    O(n*m log(n*m))."
    //
    // * DRY RUN (abridged): from (0,0) effort 0: (0,1) 1, (1,0) 2 ; the route through
    //   (1,0),(2,0),(2,1),(2,2) has diffs 2,2,2,2 -> 2 ; the route via 8 costs >= 5 ; answer 2
    //
    // WHY IT WORKS: Dijkstra needs costs that don't decrease along a path; max() satisfies that.
    // * COMPLEXITY: Time O(n*m log(n*m)), Space O(n*m).
    // =================================================================================
    static int minEffort(int[][] h) {
        int n = h.length, m = h[0].length;
        int[][] eff = new int[n][m];
        for (int[] row : eff) Arrays.fill(row, Integer.MAX_VALUE);
        eff[0][0] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[0] - b[0]);
        pq.add(new int[]{0, 0, 0});
        while (!pq.isEmpty()) {
            int[] c = pq.poll();
            int e = c[0], r = c[1], cc = c[2];
            if (e > eff[r][cc]) continue;
            if (r == n - 1 && cc == m - 1) return e;  // destination finalised
            for (int d = 0; d < 4; d++) {
                int nr = r + DR[d], nc = cc + DC[d];
                if (nr < 0 || nc < 0 || nr >= n || nc >= m) continue;
                int cand = Math.max(e, Math.abs(h[nr][nc] - h[r][cc]));   // path cost = max step
                if (cand < eff[nr][nc]) {
                    eff[nr][nc] = cand;
                    pq.add(new int[]{cand, nr, nc});
                }
            }
        }
        return 0;
    }

    public static void main(String[] args) {
        int[][] h = {{1, 2, 2}, {3, 8, 2}, {5, 3, 5}};
        System.out.println(minEffortBinarySearch(h) + " " + minEffort(h));   // 2 2
    }
}
