package a2z.m17_dp.mcm;

import java.util.Arrays;

/**
 * =====================================================================================
 * #487 Partition Array for Maximum Sum
 * https://takeuforward.org/practice/dsa/partition-array-for-maximum-sum
 * =====================================================================================
 *
 * PROBLEM
 *   Split into contiguous parts of length <= k; each part becomes its max. Maximise the sum.
 *     [1,15,7,9,2,5,10], k = 3  ->  84   ([1,15,7] [9] [2,5,10] -> 45 + 9 + 30)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Front partition DP again: f(i) = best for a[i..]. Try the first part a[i..j] with
 *  j < i + k: value = maxInPart * (j - i + 1) + f(j + 1). Maintain the running max while
 *  extending j. O(n*k) time, O(n) space."
 * =====================================================================================
 */
public class P487_PartitionArrayMaxSum {

    // =================================================================================
    // * APPROACH 1 — Memoisation
    //
    // * DRY RUN (a = [1, 15, 7, 9, 2, 5, 10], k = 3)
    //   f(i) is the best total for the suffix a[i..]. The loop extends the FIRST part
    //   from length 1 up to k, tracking that part's maximum as it grows, and each part
    //   contributes max * length.
    //   Filled from the back:
    //    i | best first part (max x length) + f(rest) | dp[i]
    //    6 | [10] -> 10*1                             | 10
    //    5 | [5,10] -> 10*2 = 20                      | 20
    //    4 | [2,5,10] -> 10*3 = 30                    | 30
    //    3 | [9] -> 9*1 + dp[4] = 39                  | 39
    //    2 | [7,9] -> 9*2 + dp[4] = 48                | 48
    //    1 | [15,7,9] -> 15*3 + dp[4] = 75            | 75
    //    0 | [1] -> 1 + dp[1] = 76                    |
    //      | [1,15] -> 15*2 + dp[2] = 78              |
    //      | [1,15,7] -> 15*3 + dp[3] = 84            | 84
    //   -> 84. Following the dp chain back gives the partition: dp[0] took the part
    //   [1,15,7], dp[3] took [9], and dp[4] took [2,5,10], so
    //     [1,15,7] [9] [2,5,10]  ->  15*3 + 9*1 + 10*3  =  45 + 9 + 30  =  84.
    //   Tracking mx inside the loop rather than recomputing it per candidate is what
    //   keeps each state O(k) instead of O(k^2).
    //
    // =================================================================================
    static int memo(int[] a, int k) {
        int[] dp = new int[a.length];
        Arrays.fill(dp, -1);
        return f(0, a, k, dp);
    }

    private static int f(int i, int[] a, int k, int[] dp) {
        if (i == a.length) return 0;
        if (dp[i] != -1) return dp[i];
        int best = 0, mx = 0;
        for (int j = i; j < Math.min(a.length, i + k); j++) {
            mx = Math.max(mx, a[j]);                 // max of the current part
            best = Math.max(best, mx * (j - i + 1) + f(j + 1, a, k, dp));
        }
        return dp[i] = best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: tabulation from the back
    // =================================================================================
    // * DRY RUN (tail): dp[6]=10 ; dp[5]=max(5+10, 10*2)=20 ; dp[4]=max(2+20, 5*2+10, 10*3)=30
    //   ... dp[0] = 84
    // =================================================================================
    static int tabulation(int[] a, int k) {
        int n = a.length;
        int[] dp = new int[n + 1];
        for (int i = n - 1; i >= 0; i--) {
            int mx = 0;
            for (int j = i; j < Math.min(n, i + k); j++) {
                mx = Math.max(mx, a[j]);
                dp[i] = Math.max(dp[i], mx * (j - i + 1) + dp[j + 1]);
            }
        }
        return dp[0];
    }

    public static void main(String[] args) {
        int[] a = {1, 15, 7, 9, 2, 5, 10};
        System.out.println(memo(a, 3) + " " + tabulation(a, 3));   // 84 84
    }
}
