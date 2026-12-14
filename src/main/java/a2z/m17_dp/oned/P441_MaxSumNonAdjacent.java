package a2z.m17_dp.oned;

import java.util.Arrays;

/**
 * =====================================================================================
 * #441 Maximum sum of non adjacent elements
 * https://takeuforward.org/practice/dsa/maximum-sum-of-non-adjacent-elements
 * =====================================================================================
 *
 * PROBLEM
 *   Max sum of a subsequence with no two picked elements adjacent.
 *     [2, 1, 4, 9]  ->  11   (2 + 9)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "This is the 'pick / not pick' pattern on subsequences. At index i:
 *    pick:     nums[i] + f(i-2)    (can't take i-1)
 *    not pick: f(i-1)
 *  f(i) = max(pick, notPick), f(0) = nums[0], f(negative) = 0.
 *  Recursion O(2^n) -> memo O(n) -> tabulation O(n) -> two variables O(1) space."
 * WHY NOT GREEDY (take the biggest, skip neighbours)? [5, 6, 5] -> greedy takes 6, but
 * 5 + 5 = 10 is better.
 * =====================================================================================
 */
public class P441_MaxSumNonAdjacent {

    // =================================================================================
    // * APPROACH 1 — Recursion (pick / not pick)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "f(i) = max(nums[i] + f(i-2), f(i-1)). O(2^n)."
    //
    // * DRY RUN (a = [2, 1, 4, 9], called as rec(3))
    //   At each house: either take it and skip to i-2, or skip it and move to i-1.
    //     rec(3) = max(9 + rec(1), rec(2))
    //      |- rec(1) = max(1 + rec(-1), rec(0)) = max(1 + 0, 2) = 2
    //      +- rec(2) = max(4 + rec(0), rec(1))
    //          |- rec(0) = 2 (base: only the first house left)
    //          +- rec(1) = 2        <- RECOMPUTED
    //          -> rec(2) = max(4 + 2, 2) = 6
    //     rec(3) = max(9 + 2, 6) = 11
    //   -> 11, taking houses 0 and 3 (2 + 9), which are not adjacent.
    //   Two base cases carry the rules: i < 0 returns 0 (nothing left to rob) and
    //   i == 0 returns a[0] (one house left, always worth taking since values are
    //   non-negative). rec(1) is already computed twice on four houses.
    //
    // =================================================================================
    static int recursion(int[] a) {
        return rec(a.length - 1, a);
    }

    private static int rec(int i, int[] a) {
        if (i < 0) return 0;
        if (i == 0) return a[0];                     // only element left: take it
        return Math.max(a[i] + rec(i - 2, a), rec(i - 1, a));
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Cache f(i). O(n) time, O(n) space + stack."
    //
    // * DRY RUN (a = [2, 1, 4, 9], dp = [-1, -1, -1, -1])
    //    call   | dp[i] on entry | work                        | dp after
    //   memo(3) |      -1        | needs memo(1) and memo(2)   |
    //   memo(1) |      -1        | max(1 + 0, 2) = 2           | dp[1] = 2
    //   memo(2) |      -1        | needs memo(0) and memo(1)   |
    //   memo(0) |   base case    | returns a[0] = 2, unstored  |
    //   memo(1) |       2        | CACHE HIT -> 2              | unchanged
    //   memo(2) |  resumes       | max(4 + 2, 2) = 6           | dp[2] = 6
    //   memo(3) |  resumes       | max(9 + 2, 6) = 11          | dp[3] = 11
    //   -> 11, with dp = [-1, 2, 6, 11].
    //   dp[0] is never written because i == 0 returns before the store — the base case
    //   is checked ahead of the cache lookup, so index 0 is recomputed (trivially) on
    //   every visit rather than cached.
    //
    // =================================================================================
    static int memo(int[] a) {
        int[] dp = new int[a.length];
        Arrays.fill(dp, -1);
        return memo(a.length - 1, a, dp);
    }

    private static int memo(int i, int[] a, int[] dp) {
        if (i < 0) return 0;
        if (i == 0) return a[0];
        if (dp[i] != -1) return dp[i];
        return dp[i] = Math.max(a[i] + memo(i - 2, a, dp), memo(i - 1, a, dp));
    }

    // =================================================================================
    // * APPROACH 3 — Tabulation
    // =================================================================================
    // * DRY RUN ([2,1,4,9]): dp0=2, dp1=max(1+0, 2)=2, dp2=max(4+2, 2)=6, dp3=max(9+2, 6)=11
    // =================================================================================
    static int tabulation(int[] a) {
        int n = a.length;
        int[] dp = new int[n];
        dp[0] = a[0];
        for (int i = 1; i < n; i++) {
            int pick = a[i] + (i > 1 ? dp[i - 2] : 0);
            int notPick = dp[i - 1];
            dp[i] = Math.max(pick, notPick);
        }
        return dp[n - 1];
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: O(1) space
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Keep prev = dp[i-1], prev2 = dp[i-2]. O(n) time, O(1) space."
    //
    // * DRY RUN (a = [2, 1, 4, 9])
    //   prev is dp[i-1] (best up to the previous house), prev2 is dp[i-2] (best up to
    //   the one before that, i.e. what is available if house i is taken).
    //   prev starts at a[0] = 2 and prev2 at 0.
    //    i | a[i] | prev2 | prev | cur = max(a[i] + prev2, prev) | after shifting
    //    1 |  1   |   0   |  2   | max(1 + 0, 2) = 2             | prev2=2, prev=2
    //    2 |  4   |   2   |  2   | max(4 + 2, 2) = 6             | prev2=2, prev=6
    //    3 |  9   |   2   |  6   | max(9 + 2, 6) = 11            | prev2=6, prev=11
    //   -> prev = 11, houses 0 and 3.
    //   At i = 1 both options tie at 2; the tie is harmless because only the value is
    //   ever needed, never the choice. O(1) space in place of the O(n) table.
    //
    // =================================================================================
    static int optimal(int[] a) {
        int prev = a[0], prev2 = 0;
        for (int i = 1; i < a.length; i++) {
            int cur = Math.max(a[i] + prev2, prev);
            prev2 = prev;
            prev = cur;
        }
        return prev;
    }

    public static void main(String[] args) {
        int[] a = {2, 1, 4, 9};
        System.out.println(recursion(a) + " " + memo(a) + " " + tabulation(a) + " " + optimal(a));   // 11 x4
    }
}
