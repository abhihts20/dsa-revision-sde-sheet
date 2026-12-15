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
    //
    // * DRY RUN (a = [3, 34, 4, 12, 5, 2], target = 9, entered as rec(5, 9))
    //   At each index: skip the element, or take it and reduce the target by its value.
    //   Only the branches that matter are shown; the others mirror them.
    //     rec(5, 9)  -> notTake rec(4, 9) OR take (2 <= 9) rec(4, 7)
    //      |- rec(4, 9) -> rec(3, 9) OR rec(3, 4)
    //      |   |- rec(3, 9) -> rec(2, 9) OR (12 > 9, so no take)
    //      |   |   |- rec(2, 9) -> rec(1, 9) OR rec(1, 5)
    //      |   |       |- rec(1, 9) -> rec(0, 9) = (3 == 9) false
    //      |   |       |              OR (34 > 9, no take)   -> false
    //      |   |       +- rec(1, 5) -> rec(0, 5) = false, 34 > 5 -> false
    //      |   |       -> false
    //      |   +- rec(3, 4) -> rec(2, 4) -> rec(1, 4) false OR rec(1, 0) = TRUE
    //      |                -> TRUE   (target hit exactly: 3 + 4 + 2 = 9)
    //      -> true
    //   -> true. The t == 0 base case is checked FIRST, before i == 0, so an exhausted
    //   target succeeds no matter how many elements are left unexamined.
    //   The take branch is guarded by a[i] <= t: without it the target would go
    //   negative and index into nothing.
    //   Every (i, t) pair can be reached down many routes, so the tree is O(2^n) while
    //   there are only n * (target+1) distinct states.
    //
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
    //
    // * DRY RUN (a = [3, 34, 4, 12, 5, 2], target = 9, dp filled with -1)
    //   dp stores an int, not a boolean, because three values are needed: -1 unknown,
    //   0 false, 1 true. A plain boolean[][] could not tell "false" from "not yet
    //   computed".
    //   States completed, in order:
    //    order | (i, t) | result | why
    //      1   | (1, 9) | false  | 3 != 9, and 34 > 9 so it cannot be taken
    //      2   | (1, 5) | false  | 3 != 5, 34 > 5
    //      3   | (2, 9) | false  | neither (1,9) nor (1,5) works
    //      4   | (3, 9) | false  | 12 > 9, so only (2,9) applies
    //      5   | (1, 4) | false  | 3 != 4, 34 > 4
    //      6   | (2, 4) | TRUE   | take 4 -> (1, 0), and t == 0 returns true
    //      7   | (3, 4) | TRUE   | inherits from (2, 4)
    //      8   | (4, 9) | TRUE   | take 5 -> (3, 4) is true
    //      9   | (5, 9) | TRUE   | inherits from (4, 9)
    //   -> true, with only 9 of the 6 * 10 = 60 slots ever filled.
    //   No cache hit occurred on this input: the answer is found before any state
    //   repeats. The saving appears on inputs where many subsets collide on the same
    //   remaining target — the win is a guarantee about the worst case, not about
    //   every input.
    //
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
    //
    // * DRY RUN (a = [3, 34, 4, 12, 5, 2], target = 9)
    //   dp[i][t] = "can some subset of a[0..i] sum to exactly t". Column 0 is seeded
    //   true (the empty subset), and row 0 gets one more true at t = a[0].
    //   T marks true, . marks false; columns are t = 0..9:
    //    i | a[i] | t: 0123456789
    //    0 |   3  |    T..T......    the empty subset, and {3}
    //    1 |  34  |    T..T......    34 > 9, so nothing new can be reached
    //    2 |   4  |    T..TT..T..    adds {4} at t=4 and {3,4} at t=7
    //    3 |  12  |    T..TT..T..    12 > 9, unchanged again
    //    4 |   5  |    T..TTT.TTT    adds 5 to each reachable t: 5, 8, 9 (= 4+5)
    //    5 |   2  |    T.TTTTTTTT    adds 2 to each: 2, 5, 6, 9, ...
    //   -> dp[n-1][target] = dp[5][9] = T.
    //   Each row is the row above OR that row shifted right by a[i], which is why an
    //   element larger than the target leaves its row identical to the previous one.
    //   The answer first becomes reachable at i = 4 via 4 + 5; the earlier 3 + 4 + 2
    //   route shows up in the last row. Both are valid — the table records whether a
    //   subset exists, not which one.
    //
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
