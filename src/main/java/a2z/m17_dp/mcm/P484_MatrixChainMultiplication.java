package a2z.m17_dp.mcm;

import java.util.Arrays;

/**
 * =====================================================================================
 * #484 Matrix chain multiplication
 * https://takeuforward.org/practice/dsa/matrix-chain-multiplication
 * =====================================================================================
 *
 * PROBLEM
 *   Matrix i (1-based) is nums[i-1] x nums[i]. Minimum scalar multiplications for the chain.
 *     [1, 2, 3, 4]  ->  18   ((A1·A2)·A3 = 1*2*3 + 1*3*4 = 6 + 12)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW: THE "PARTITION DP" TEMPLATE
 * -------------------------------------------------------------------------------------
 *   1. State is a RANGE f(i, j) (solve the subarray / substring i..j).
 *   2. Try every partition point k in the range: the cost of the left part + the right part
 *      + the cost of combining them.
 *   3. Take the best over k.
 * For MCM: f(i, j) = min cost to multiply A_i..A_j
 *          = min over k in [i, j-1] of f(i, k) + f(k+1, j) + nums[i-1]*nums[k]*nums[j]
 *          f(i, i) = 0.
 * Recursion exponential -> memo O(n^3) time / O(n^2) space -> tabulation by increasing i
 * from the back (i from n-1 down, j from i+1 up).
 * =====================================================================================
 */
public class P484_MatrixChainMultiplication {

    // =================================================================================
    // * APPROACH 1 — Recursion
    //
    // * DRY RUN (a = [1, 2, 3, 4], i.e. matrices A1 = 1x2, A2 = 2x3, A3 = 3x4)
    //   The dimension array is shared between neighbours: matrix Ai is a[i-1] x a[i].
    //   rec(i, j) is the cheapest way to multiply Ai..Aj, and k is the position of the
    //   LAST multiplication, splitting the chain into Ai..Ak and Ak+1..Aj. Joining
    //   those two results costs a[i-1] * a[k] * a[j].
    //     rec(1, 3): tries both split points
    //      |- k = 1: rec(1,1) + rec(2,3) + 1*2*4 = 0 + 24 + 8 = 32
    //      |   rec(2,3): k = 2 only -> 0 + 0 + 2*3*4 = 24
    //      +- k = 2: rec(1,2) + rec(3,3) + 1*3*4 = 6 + 0 + 12 = 18   <- better
    //          rec(1,2): k = 1 only -> 0 + 0 + 1*2*3 = 6
    //     -> min(32, 18) = 18
    //   -> 18, i.e. (A1 A2) A3: 6 to form the 1x3 intermediate, then 12 to finish.
    //   i == j returns 0 because a single matrix needs no multiplication. Note the
    //   recursion starts at i = 1, not 0: a[0] is only ever a row count, never a
    //   chain position.
    //   ([10, 20, 30, 40, 50] gives 38000.)
    //
    // =================================================================================
    static int recursion(int[] nums) {
        return rec(1, nums.length - 1, nums);
    }

    private static int rec(int i, int j, int[] a) {
        if (i == j) return 0;                        // single matrix: no multiplication
        int best = Integer.MAX_VALUE;
        for (int k = i; k < j; k++) best = Math.min(best, rec(i, k, a) + rec(k + 1, j, a) + a[i - 1] * a[k] * a[j]);
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "O(n^2) ranges x O(n) split points = O(n^3)."
    //
    // * DRY RUN (a = [1, 2, 3, 4], dp over ranges (i, j))
    //   Ranges completed, shortest first, with every split point considered:
    //    range  | split options k -> cost                  | dp[i][j]
    //    (2, 3) | k=2: 0 + 0 + 2*3*4 = 24                  |   24
    //    (1, 2) | k=1: 0 + 0 + 1*2*3 = 6                   |    6
    //    (1, 3) | k=1: 0 + 24 + 1*2*4 = 32                 |
    //           | k=2: 6 + 0 + 1*3*4 = 18                  |   18
    //   -> dp[1][3] = 18.
    //   Only 3 ranges exist for a 3-matrix chain, so memoisation saves little here; the
    //   win scales as O(n^2) ranges each re-reached by O(n) parents. The important
    //   property is that a range is only ever asked about by a LONGER range, so the
    //   recursion can never revisit a range mid-computation — no cycle, hence plain
    //   memoisation is sound without any ordering care.
    //
    // =================================================================================
    static int memo(int[] nums) {
        int n = nums.length;
        int[][] dp = new int[n][n];
        for (int[] r : dp) Arrays.fill(r, -1);
        return memo(1, n - 1, nums, dp);
    }

    private static int memo(int i, int j, int[] a, int[][] dp) {
        if (i == j) return 0;
        if (dp[i][j] != -1) return dp[i][j];
        int best = Integer.MAX_VALUE;
        for (int k = i; k < j; k++) best = Math.min(best, memo(i, k, a, dp) + memo(k + 1, j, a, dp) + a[i - 1] * a[k] * a[j]);
        return dp[i][j] = best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (iterative): tabulation
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "f(i, j) needs f(i, k) (same i, smaller j) and f(k+1, j)
    // ?   (larger i). So loop i from n-1 down to 1 and j from i+1 up to n-1."
    //
    // * DRY RUN ([1,2,3,4]): dp[1][2] = 1*2*3 = 6 ; dp[2][3] = 2*3*4 = 24 ;
    //   dp[1][3] = min(k=1: 0 + 24 + 1*2*4 = 32, k=2: 6 + 0 + 1*3*4 = 18) = 18
    // =================================================================================
    static int tabulation(int[] nums) {
        int n = nums.length;
        int[][] dp = new int[n][n];
        for (int i = n - 1; i >= 1; i--)
            for (int j = i + 1; j < n; j++) {
                dp[i][j] = Integer.MAX_VALUE;
                for (int k = i; k < j; k++)
                    dp[i][j] = Math.min(dp[i][j], dp[i][k] + dp[k + 1][j] + nums[i - 1] * nums[k] * nums[j]);
            }
        return dp[1][n - 1];
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 4};
        int[] b = {10, 20, 30, 40, 50};
        System.out.println(recursion(a) + " " + memo(a) + " " + tabulation(a));   // 18 18 18
        System.out.println(recursion(b) + " " + memo(b) + " " + tabulation(b));   // 38000 x3
    }
}
