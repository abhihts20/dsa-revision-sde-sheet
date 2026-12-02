package patterns.t15_dp;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Queue;

/**
 * =====================================================================================
 * Q03 Perfect Squares                       PATTERN: unbounded knapsack (min coins) / BFS
 * (LeetCode 279)
 * =====================================================================================
 *
 * PROBLEM
 *   Least number of perfect squares summing to n.
 *     12 -> 3 (4+4+4)      13 -> 2 (4+9)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Fewest items, each usable unlimited times, summing exactly to n" means coin change
 * (min coins) with coins = 1, 4, 9, ... <= n. dp[t] = 1 + min dp[t - s*s].
 * Alternative view: BFS over remainders (each edge subtracts a square); the first time we
 * reach 0 is the minimum. Math bonus: Lagrange's four-square theorem says the answer is
 * always <= 4 (Legendre: it's 4 iff n = 4^a (8b+7)).
 *
 * | Approach                         | Time          | Space |
 * |----------------------------------|---------------|-------|
 * | Recursion                        | exponential   | O(n)  |
 * | DP (unbounded knapsack)          | O(n sqrt n)   | O(n)  |
 * | BFS over remainders              | O(n sqrt n)   | O(n)  |
 * | Math (four-square theorem)       | O(sqrt n)     | O(1)  |
 * =====================================================================================
 */
public class Q03_PerfectSquares {

    // * APPROACH 1 — recursion (try every square)
    static int recursion(int n) {
        if (n == 0) return 0;
        int best = Integer.MAX_VALUE;
        for (int s = 1; s * s <= n; s++) best = Math.min(best, 1 + recursion(n - s * s));
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — DP
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "dp[0] = 0 ; for t = 1..n: dp[t] = 1 + min over squares
    // ?   s*s <= t of dp[t - s*s]. O(n sqrt n)."
    // * DRY RUN: dp[4] = 1, dp[8] = 2, dp[12] = 1 + dp[8] = 3
    // =================================================================================
    static int dp(int n) {
        int[] dp = new int[n + 1];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;
        for (int t = 1; t <= n; t++)
            for (int s = 1; s * s <= t; s++) dp[t] = Math.min(dp[t], dp[t - s * s] + 1);
        return dp[n];
    }

    // =================================================================================
    // * APPROACH 3 — BFS: level = number of squares used
    // =================================================================================
    static int bfs(int n) {
        boolean[] seen = new boolean[n + 1];
        Queue<Integer> q = new ArrayDeque<>();
        q.add(n);
        seen[n] = true;
        for (int level = 1; !q.isEmpty(); level++) {
            for (int sz = q.size(); sz > 0; sz--) {
                int r = q.poll();
                for (int s = 1; s * s <= r; s++) {
                    int next = r - s * s;
                    if (next == 0) return level;
                    if (!seen[next]) { seen[next] = true; q.add(next); }
                }
            }
        }
        return -1;
    }

    // =================================================================================
    // * APPROACH 4 — Math: the answer is 1, 2, 3 or 4
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "1 if n is a square. 4 if n = 4^a (8b + 7) (Legendre's three-square theorem). 2 if
    // ?    some square s*s has n - s*s also a square. Otherwise 3. O(sqrt n). Mention it as a
    // ?    bonus; the DP is what interviewers expect."
    // =================================================================================
    static int math(int n) {
        if (isSquare(n)) return 1;
        int m = n;
        while (m % 4 == 0) m /= 4;
        if (m % 8 == 7) return 4;
        for (int s = 1; s * s <= n; s++) if (isSquare(n - s * s)) return 2;
        return 3;
    }

    private static boolean isSquare(int x) {
        int r = (int) Math.sqrt(x);
        return r * r == x;
    }

    public static void main(String[] args) {
        for (int n : new int[]{12, 13, 7, 1})
            System.out.print(recursion(n) + "/" + dp(n) + "/" + bfs(n) + "/" + math(n) + " ");   // 3 2 4 1
        System.out.println();
    }
}
