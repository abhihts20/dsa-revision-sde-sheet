package patterns.t15_dp;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q07 Travelling Salesman (shortest Hamiltonian cycle)   PATTERN: bitmask DP (Held-Karp)
 * (classic; small n)
 * =====================================================================================
 *
 * PROBLEM
 *   dist[i][j] between n cities (n <= 16). Start at city 0, visit every city exactly once,
 *   return to 0. Minimum total distance.
 *     dist = [[0,10,15,20],[10,0,35,25],[15,35,0,30],[20,25,30,0]]  ->  80  (0-1-3-2-0)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Visit all / assign all" with tiny n (<= 20) means the SET of visited items is part of the
 * state, so encode it as a bitmask. The order inside the set no longer matters, only WHICH
 * cities are visited and WHERE we stand:
 *   dp[mask][last] = min cost to start at 0, visit exactly 'mask', and end at 'last'
 *   dp[mask | 1<<next][next] = min(.., dp[mask][last] + dist[last][next])
 * That turns n! permutations into 2^n * n states.
 *
 * | Approach                         | Time          | Space     |
 * |----------------------------------|---------------|-----------|
 * | Brute: all (n-1)! tours          | O(n!)         | O(n)      |
 * | Optimal: Held-Karp bitmask DP    | O(2^n * n^2)  | O(2^n * n)|
 * =====================================================================================
 */
public class Q07_TravellingSalesmanBitmask {

    // =================================================================================
    // * APPROACH 1 — BRUTE: permutations of cities 1..n-1
    // =================================================================================
    static int brute(int[][] d) {
        int n = d.length;
        return perm(d, 0, 1, 1, 0, n);
    }

    private static int perm(int[][] d, int last, int mask, int count, int cost, int n) {
        if (count == n) return cost + d[last][0];     // return home
        int best = Integer.MAX_VALUE;
        for (int c = 1; c < n; c++)
            if ((mask >> c & 1) == 0) best = Math.min(best, perm(d, c, mask | 1 << c, count + 1, cost + d[last][c], n));
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: Held-Karp
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[mask][last]: mask = cities visited (always containing 0), last = the city I'm
    // ?    in. Start with dp[1][0] = 0. For every reachable state, extend to any unvisited
    // ?    city. The answer is min over last of dp[full][last] + dist[last][0]. 2^n * n states,
    // ?    n transitions each: O(2^n n^2). n = 16 means about 16M ops."
    //
    // * DRY RUN (n = 4): the best full path 0 -> 1 -> 3 -> 2 costs 10 + 25 + 30 = 65 ; + d[2][0] = 15 -> 80
    // * COMPLEXITY: Time O(2^n * n^2), Space O(2^n * n).
    // =================================================================================
    static int optimal(int[][] d) {
        int n = d.length, FULL = (1 << n) - 1, INF = Integer.MAX_VALUE / 2;
        int[][] dp = new int[1 << n][n];
        for (int[] row : dp) Arrays.fill(row, INF);
        dp[1][0] = 0;
        for (int mask = 1; mask <= FULL; mask++) {
            if ((mask & 1) == 0) continue;            // every tour starts at city 0
            for (int last = 0; last < n; last++) {
                if (dp[mask][last] >= INF || (mask >> last & 1) == 0) continue;
                for (int next = 0; next < n; next++) {
                    if ((mask >> next & 1) == 1) continue;
                    int nm = mask | 1 << next;
                    dp[nm][next] = Math.min(dp[nm][next], dp[mask][last] + d[last][next]);
                }
            }
        }
        int best = INF;
        for (int last = 1; last < n; last++) best = Math.min(best, dp[FULL][last] + d[last][0]);
        return best;
    }

    public static void main(String[] args) {
        int[][] d = {{0, 10, 15, 20}, {10, 0, 35, 25}, {15, 35, 0, 30}, {20, 25, 30, 0}};
        System.out.println(brute(d) + " " + optimal(d));   // 80 80
    }
}
