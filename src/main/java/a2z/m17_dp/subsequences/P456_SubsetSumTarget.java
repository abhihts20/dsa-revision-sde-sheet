package a2z.m17_dp.subsequences;

import java.util.Arrays;

/**
 * =====================================================================================
 * #456 Subset sum equals to target
 * https://takeuforward.org/practice/dsa/subset-sum-equals-to-target
 * =====================================================================================
 *
 * PROBLEM
 *   Is there a subset summing exactly to target? (non-negative values)
 *     [3, 34, 4, 12, 5, 2], target = 9  ->  true   (4 + 5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "This is the foundation for 'DP on subsequences'. State f(i, t) = can I form sum t using
 *  elements 0..i?
 *    notTake = f(i-1, t)
 *    take    = a[i] <= t ? f(i-1, t - a[i]) : false
 *    base: t == 0 -> true ; i == 0 -> a[0] == t
 *  Recursion O(2^n) -> memo O(n*T) -> tabulation O(n*T) -> one row O(T) space."
 * Also mention the bitset trick: bits |= bits << a[i], which is O(n*T/64).
 * =====================================================================================
 */
public class P456_SubsetSumTarget {

    // =================================================================================
    // * APPROACH 1 — Recursion (take / not take)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Each element is in or out: 2^n subsets. O(2^n)."
    // =================================================================================
    static boolean recursion(int[] a, int target) {
        return rec(a.length - 1, target, a);
    }

    private static boolean rec(int i, int t, int[] a) {
        if (t == 0) return true;
        if (i == 0) return a[0] == t;
        boolean notTake = rec(i - 1, t, a);
        boolean take = a[i] <= t && rec(i - 1, t - a[i], a);
        return notTake || take;
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation dp[i][t]
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "n*(T+1) states, O(1) each: O(n*T) time and space."
    // =================================================================================
    static boolean memo(int[] a, int target) {
        int[][] dp = new int[a.length][target + 1];  // -1 unknown, 0 false, 1 true
        for (int[] r : dp) Arrays.fill(r, -1);
        return memo(a.length - 1, target, a, dp);
    }

    private static boolean memo(int i, int t, int[] a, int[][] dp) {
        if (t == 0) return true;
        if (i == 0) return a[0] == t;
        if (dp[i][t] != -1) return dp[i][t] == 1;
        boolean res = memo(i - 1, t, a, dp) || (a[i] <= t && memo(i - 1, t - a[i], a, dp));
        dp[i][t] = res ? 1 : 0;
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[i][0] = true for all i; dp[0][a[0]] = true (if a[0] <= T). Then fill the rows
    // ?    with dp[i][t] = dp[i-1][t] || dp[i-1][t-a[i]]. O(n*T)."
    // =================================================================================
    static boolean tabulation(int[] a, int target) {
        int n = a.length;
        boolean[][] dp = new boolean[n][target + 1];
        for (int i = 0; i < n; i++) dp[i][0] = true;
        if (a[0] <= target) dp[0][a[0]] = true;
        for (int i = 1; i < n; i++)
            for (int t = 1; t <= target; t++)
                dp[i][t] = dp[i - 1][t] || (a[i] <= t && dp[i - 1][t - a[i]]);
        return dp[n - 1][target];
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: 1D array, iterate t downward
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Keep one boolean row. For each element, iterate t from T down to a[i] so that
    // ?    dp[t - a[i]] still holds the PREVIOUS row's value (each item used at most once).
    // ?    O(n*T) time, O(T) space."
    //
    // * DRY RUN (target 9): start {0} ; +3 -> {0,3} ; +34 skip ; +4 -> {0,3,4,7} ; +12 skip ;
    //   +5 -> {...,5,8,9,12>9} -> 9 reachable -> true
    // =================================================================================
    static boolean optimal(int[] a, int target) {
        boolean[] dp = new boolean[target + 1];
        dp[0] = true;
        for (int x : a)
            for (int t = target; t >= x; t--) dp[t] = dp[t] || dp[t - x];   // downward: 0/1 usage
        return dp[target];
    }

    public static void main(String[] args) {
        int[] a = {3, 34, 4, 12, 5, 2};
        System.out.println(recursion(a, 9) + " " + memo(a, 9) + " " + tabulation(a, 9) + " " + optimal(a, 9));       // true x4
        System.out.println(recursion(a, 30) + " " + memo(a, 30) + " " + tabulation(a, 30) + " " + optimal(a, 30));   // false x4
    }
}
