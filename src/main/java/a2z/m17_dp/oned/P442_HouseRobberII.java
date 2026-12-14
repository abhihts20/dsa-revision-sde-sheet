package a2z.m17_dp.oned;

import java.util.Arrays;

/**
 * =====================================================================================
 * #442 House robber (circular)
 * https://takeuforward.org/practice/dsa/house-robber
 * =====================================================================================
 *
 * PROBLEM
 *   Houses in a CIRCLE (first and last are neighbours). Max money without robbing two
 *   adjacent houses.
 *     [2, 3, 2]  ->  3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "The first and last houses can't BOTH be robbed. So either exclude the last
 * (solve the linear problem on [0..n-2]) or exclude the first (solve on [1..n-1]). The
 * answer is the max of the two linear 'non-adjacent max sum' runs."
 * Edge case: n == 1 -> just that house.
 * Each linear run can be done by memo / tabulation / O(1) space: O(n).
 * =====================================================================================
 */
public class P442_HouseRobberII {

    // =================================================================================
    // * APPROACH 1 — Memoised linear robber on both ranges
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Run the memoised pick/not-pick on a[0..n-2] and on
    // ?   a[1..n-1]; return the max. O(n) time, O(n) space."
    //
    // * DRY RUN (a = [2, 3, 2], houses in a circle)
    //   House 0 and house n-1 are adjacent, so they can never both be robbed. The fix
    //   is to solve the LINEAR problem twice, each time excluding one of them, and
    //   take the better result.
    //    range                        | linear robber result
    //    a[0..n-2] = [2, 3]           | max(2, 3) = 3   (house 0 excluded from the end)
    //    a[1..n-1] = [3, 2]           | max(3, 2) = 3   (house 0 excluded from the start)
    //   -> max(3, 3) = 3, robbing house 1 alone.
    //   Each range runs the memoised linear solution on its own fresh dp array, so the
    //   two never share cached state. The n == 1 guard comes first: with a single
    //   house, copyOfRange(a, 0, 0) would be empty and the linear solver would have no
    //   base case to return.
    //   ([1, 2, 3, 1]: [1, 2, 3] gives 4 and [2, 3, 1] gives 3 -> 4.)
    //
    // =================================================================================
    static int robMemo(int[] a) {
        int n = a.length;
        if (n == 1) return a[0];
        return Math.max(linearMemo(Arrays.copyOfRange(a, 0, n - 1)), linearMemo(Arrays.copyOfRange(a, 1, n)));
    }

    private static int linearMemo(int[] a) {
        int[] dp = new int[a.length];
        Arrays.fill(dp, -1);
        return f(a.length - 1, a, dp);
    }

    private static int f(int i, int[] a, int[] dp) {
        if (i < 0) return 0;
        if (i == 0) return a[0];
        if (dp[i] != -1) return dp[i];
        return dp[i] = Math.max(a[i] + f(i - 2, a, dp), f(i - 1, a, dp));
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: two O(1)-space linear passes
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same split, but each linear pass keeps only prev and prev2. O(n) time, O(1) space."
    //
    // * DRY RUN ([2,3,2]): range [2,3] -> 3 ; range [3,2] -> 3 -> max 3
    // =================================================================================
    static int rob(int[] a) {
        int n = a.length;
        if (n == 1) return a[0];
        return Math.max(linear(a, 0, n - 2), linear(a, 1, n - 1));
    }

    private static int linear(int[] a, int lo, int hi) {
        int prev = 0, prev2 = 0;
        for (int i = lo; i <= hi; i++) {
            int cur = Math.max(a[i] + prev2, prev);
            prev2 = prev;
            prev = cur;
        }
        return prev;
    }

    public static void main(String[] args) {
        System.out.println(robMemo(new int[]{2, 3, 2}) + " " + rob(new int[]{2, 3, 2}));             // 3 3
        System.out.println(robMemo(new int[]{1, 2, 3, 1}) + " " + rob(new int[]{1, 2, 3, 1}));       // 4 4
    }
}
