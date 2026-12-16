package a2z.m17_dp.mcm;

import java.util.Arrays;

/**
 * =====================================================================================
 * #485 Burst balloons
 * https://takeuforward.org/practice/dsa/burst-balloons
 * =====================================================================================
 *
 * PROBLEM
 *   Bursting balloon i earns nums[i-1]*nums[i]*nums[i+1] (out-of-range neighbours = 1).
 *   Maximise the coins.
 *     [1, 5]  ->  10   (burst 1: 1*1*5 = 5, then 5: 1*5*1 = 5)
 *     [3, 1, 5, 8] -> 167
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * THE TRICK: "If I choose which balloon to burst FIRST, the two halves aren't independent
 * (their neighbours change). Instead choose which balloon k in [i..j] is burst LAST. When
 * it bursts, everything else in i..j is gone, so its neighbours are the fixed boundaries
 * a[i-1] and a[j+1]. The halves i..k-1 and k+1..j are independent."
 *   Pad the array with 1 at both ends.
 *   f(i, j) = max over k of a[i-1]*a[k]*a[j+1] + f(i, k-1) + f(k+1, j);  f(i, j) = 0 if i > j.
 * O(n^3) time, O(n^2) space.
 * BRUTE: try all n! burst orders.
 * =====================================================================================
 */
public class P485_BurstBalloons {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every burst order (backtracking on a list)
    //
    // * DRY RUN (balloons = [1, 5], padded to [1, 1, 5, 1])
    //   Bursting a balloon changes its neighbours, so the array is padded with 1s at
    //   both ends and the recursion asks "which balloon in this range bursts LAST?".
    //   Fixing the last one is what makes the subranges independent: once k is last,
    //   everything in [i..k-1] and [k+1..j] has already gone, so k's neighbours at that
    //   moment are exactly pad[i-1] and pad[j+1].
    //   Brute force instead tries every ORDER:
    //    order            | coins
    //    burst 1 then 5   | (1*1*5) + (1*5*1) = 5 + 5 = 10
    //    burst 5 then 1   | (1*5*1) + (1*1*1) = 5 + 1 = 6
    //   -> 10.
    //   With n balloons there are n! orders, so this dies almost immediately — 8
    //   balloons is already 40320 permutations, and each one re-bursts from scratch.
    //   ([3, 1, 5, 8] gives 167.)
    //
    // =================================================================================
    static int brute(int[] nums) {
        java.util.List<Integer> list = new java.util.ArrayList<>();
        for (int x : nums) list.add(x);
        return bruteRec(list);
    }

    private static int bruteRec(java.util.List<Integer> l) {
        if (l.isEmpty()) return 0;
        int best = 0;
        for (int i = 0; i < l.size(); i++) {
            int left = i > 0 ? l.get(i - 1) : 1, right = i < l.size() - 1 ? l.get(i + 1) : 1;
            int val = l.remove(i);
            best = Math.max(best, left * val * right + bruteRec(l));
            l.add(i, val);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — Memoisation on "last balloon burst"
    //
    // * DRY RUN (balloons = [3, 1, 5, 8], padded to [1, 3, 1, 5, 8, 1])
    //   dp[i][j] = the most coins from bursting everything in [i..j], with k the balloon
    //   burst LAST in that range, so it is worth pad[i-1] * pad[k] * pad[j+1].
    //   Ranges fill shortest first:
    //    range  | dp
    //    (1,1)  |   3      1*3*1
    //    (2,2)  |  15      3*1*5
    //    (3,3)  |  40      1*5*8
    //    (4,4)  |  40      5*8*1
    //    (1,2)  |  30
    //    (2,3)  | 135
    //    (3,4)  |  48
    //    (1,3)  | 159
    //    (2,4)  | 159
    //    (1,4)  | 167
    //   -> dp[1][4] = 167, the full range.
    //   Read dp[2][3] = 135: bursting balloons 1 and 5 with 3 on the left and 8 on the
    //   right — burst 1 first (3*1*5 = 15) then 5 last (3*5*8 = 120).
    //   The "last, not first" framing is the entire trick. Choosing the FIRST balloon
    //   to burst leaves two subranges whose boundaries depend on each other, so they
    //   are not independent subproblems and the recurrence does not close.
    //
    // =================================================================================
    static int memo(int[] nums) {
        int n = nums.length;
        int[] a = pad(nums);
        int[][] dp = new int[n + 2][n + 2];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(1, n, a, dp);
    }

    private static int f(int i, int j, int[] a, int[][] dp) {
        if (i > j) return 0;
        if (dp[i][j] != -1) return dp[i][j];
        int best = 0;
        for (int k = i; k <= j; k++)                 // k is burst LAST in [i..j]
            best = Math.max(best, a[i - 1] * a[k] * a[j + 1] + f(i, k - 1, a, dp) + f(k + 1, j, a, dp));
        return dp[i][j] = best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (iterative): tabulation
    // =================================================================================
    // * DRY RUN ([1,5] -> padded [1,1,5,1]): dp[1][1] = 1*1*5 = 5 ; dp[2][2] = 1*5*1 = 5 ;
    //   dp[1][2] = max(k=1: 1*1*1 + 0 + dp[2][2] = 6 ; k=2: 1*5*1 + dp[1][1] = 10) = 10
    // =================================================================================
    static int tabulation(int[] nums) {
        int n = nums.length;
        int[] a = pad(nums);
        int[][] dp = new int[n + 2][n + 2];
        for (int i = n; i >= 1; i--)
            for (int j = i; j <= n; j++)
                for (int k = i; k <= j; k++)
                    dp[i][j] = Math.max(dp[i][j], a[i - 1] * a[k] * a[j + 1] + dp[i][k - 1] + dp[k + 1][j]);
        return dp[1][n];
    }

    private static int[] pad(int[] nums) {
        int[] a = new int[nums.length + 2];
        a[0] = a[nums.length + 1] = 1;
        System.arraycopy(nums, 0, a, 1, nums.length);
        return a;
    }

    public static void main(String[] args) {
        System.out.println(brute(new int[]{1, 5}) + " " + memo(new int[]{1, 5}) + " " + tabulation(new int[]{1, 5}));                     // 10 x3
        System.out.println(brute(new int[]{3, 1, 5, 8}) + " " + memo(new int[]{3, 1, 5, 8}) + " " + tabulation(new int[]{3, 1, 5, 8}));   // 167 x3
    }
}
