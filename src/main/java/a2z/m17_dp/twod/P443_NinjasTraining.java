package a2z.m17_dp.twod;

import java.util.Arrays;

/**
 * =====================================================================================
 * #443 Ninja's training
 * https://takeuforward.org/practice/dsa/ninja's-training
 * =====================================================================================
 *
 * PROBLEM
 *   Each day pick one of 3 activities (points[day][act]); you can't repeat the same
 *   activity on consecutive days. Maximise the total.
 *     [[1,2,5],[3,1,1],[3,3,3]]  ->  11   (5 + 3 + 3)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * WHY GREEDY FAILS: "Picking each day's max may force a bad choice the next day:
 * [[10,50,1],[5,100,11]] -> greedy 50 + 11 = 61, but 10 + 100 = 110."
 *
 * STATE: f(day, last) = best total for days 0..day, given that activity 'last' is
 * forbidden on 'day' (last = 3 means no restriction).
 *   f(day, last) = max over act != last of points[day][act] + f(day-1, act)
 * This is the first "2D DP": the state needs the index AND what was done previously.
 * States n*4, transitions 3: O(n*4*3) time.
 * =====================================================================================
 */
public class P443_NinjasTraining {

    // =================================================================================
    // * APPROACH 1 — Recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "From the last day with last = 3, try each allowed
    // ?   activity and recurse with day-1 and that activity as forbidden. O(3^n)."
    // =================================================================================
    static int recursion(int[][] p) {
        return rec(p.length - 1, 3, p);
    }

    private static int rec(int day, int last, int[][] p) {
        int best = 0;
        for (int act = 0; act < 3; act++) {
            if (act == last) continue;
            int val = p[day][act] + (day > 0 ? rec(day - 1, act, p) : 0);
            best = Math.max(best, val);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation dp[day][last]
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Cache by (day, last): n*4 states x 3 work. O(12n)."
    // =================================================================================
    static int memo(int[][] p) {
        int[][] dp = new int[p.length][4];
        for (int[] r : dp) Arrays.fill(r, -1);
        return memo(p.length - 1, 3, p, dp);
    }

    private static int memo(int day, int last, int[][] p, int[][] dp) {
        if (dp[day][last] != -1) return dp[day][last];
        int best = 0;
        for (int act = 0; act < 3; act++) {
            if (act == last) continue;
            best = Math.max(best, p[day][act] + (day > 0 ? memo(day - 1, act, p, dp) : 0));
        }
        return dp[day][last] = best;
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Base: dp[0][last] = max of points[0][act] for act != last. Then for each day and
    // ?    each last, dp[day][last] = max over act != last of points[day][act] +
    // ?    dp[day-1][act]. The answer is dp[n-1][3]."
    //
    // * DRY RUN
    //   day0: dp0 = [max(2,5)=5, max(1,5)=5, max(1,2)=2, 5]
    //   day1: last=0 -> max(1+5, 1+2)=6 ; last=1 -> max(3+5, 1+2)=8 ; last=2 -> max(3+5,1+5)=8 ; last=3 -> 8
    //   day2: last=3 -> max(3+6, 3+8, 3+8) = 11
    // =================================================================================
    static int tabulation(int[][] p) {
        int n = p.length;
        int[][] dp = new int[n][4];
        for (int last = 0; last < 4; last++)
            for (int act = 0; act < 3; act++)
                if (act != last) dp[0][last] = Math.max(dp[0][last], p[0][act]);
        for (int day = 1; day < n; day++)
            for (int last = 0; last < 4; last++)
                for (int act = 0; act < 3; act++)
                    if (act != last) dp[day][last] = Math.max(dp[day][last], p[day][act] + dp[day - 1][act]);
        return dp[n - 1][3];
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: keep only the previous day's row
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Each day depends only on the previous day, so I keep a
    // ?   4-element array. O(n) time, O(1) space."
    // =================================================================================
    static int optimal(int[][] p) {
        int[] prev = new int[4];
        for (int last = 0; last < 4; last++)
            for (int act = 0; act < 3; act++)
                if (act != last) prev[last] = Math.max(prev[last], p[0][act]);
        for (int day = 1; day < p.length; day++) {
            int[] cur = new int[4];
            for (int last = 0; last < 4; last++)
                for (int act = 0; act < 3; act++)
                    if (act != last) cur[last] = Math.max(cur[last], p[day][act] + prev[act]);
            prev = cur;
        }
        return prev[3];
    }

    public static void main(String[] args) {
        int[][] p = {{1, 2, 5}, {3, 1, 1}, {3, 3, 3}};
        System.out.println(recursion(p) + " " + memo(p) + " " + tabulation(p) + " " + optimal(p));   // 11 x4
    }
}
