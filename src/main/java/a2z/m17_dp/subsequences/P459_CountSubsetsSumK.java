package a2z.m17_dp.subsequences;

import java.util.Arrays;

/**
 * =====================================================================================
 * #459 Count subsets with sum K
 * https://takeuforward.org/practice/dsa/count-subsets-with-sum-k
 * =====================================================================================
 *
 * PROBLEM
 *   Number of subsets with sum K, mod 1e9+7.
 *     [1, 2, 3, 3], K = 6  ->  3   ({1,2,3a}, {1,2,3b}, {3a,3b})
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Subset Sum, but COUNT instead of OR:
 *    f(i, t) = f(i-1, t) + (a[i] <= t ? f(i-1, t-a[i]) : 0)
 *  CAREFUL WITH ZEROS: if elements can be 0, the 't == 0 -> return 1' shortcut is wrong
 *  (a 0 can be taken or not, doubling the count). The safe base case is at i == 0:
 *    t == 0 && a[0] == 0 -> 2 ; t == 0 or t == a[0] -> 1 ; else 0."
 * memo O(n*K) -> tabulation -> 1D O(K).
 * =====================================================================================
 */
public class P459_CountSubsetsSumK {

    static final int MOD = 1_000_000_007;

    // =================================================================================
    // * APPROACH 1 — Memoisation
    //
    // * DRY RUN (a = [1, 2, 3, 3], k = 6)
    //   This COUNTS subsets rather than detecting one, so the two branches are added
    //   instead of OR-ed: f(i, t) = notTake + take.
    //   States completed:
    //    order | (i, t) | notTake | take | dp
    //      1   | (1, 6) |    0    |  0   |  0    (neither 1 nor 1+2 reaches 6)
    //      2   | (1, 3) |    0    |  1   |  1    (take 2 -> (0,1), and a[0] == 1)
    //      3   | (2, 6) |    0    |  1   |  1    (take 3 -> (1,3) = 1)
    //      4   | (1, 0) |    1    |  0   |  1    (t == 0 at the base: one way)
    //      5   | (2, 3) |    1    |  1   |  2    ({3} itself, and {1,2})
    //      6   | (3, 6) |    1    |  2   |  3
    //   -> 3: the subsets {1,2,3} using the first 3, {1,2,3} using the second, and
    //   {3,3}.
    //   The i == 0 base case carries a subtlety worth stating: if a[0] == 0 and t == 0
    //   it returns 2, not 1, because the zero can be either taken or skipped and both
    //   count as distinct subsets. That is why ([0, 1, 1], k = 1) gives 4 rather than 2.
    //
    // =================================================================================
    static int memo(int[] a, int k) {
        int[][] dp = new int[a.length][k + 1];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(a.length - 1, k, a, dp);
    }

    private static int f(int i, int t, int[] a, int[][] dp) {
        if (i == 0) {
            if (t == 0 && a[0] == 0) return 2;       // take or skip the zero
            if (t == 0 || t == a[0]) return 1;
            return 0;
        }
        if (dp[i][t] != -1) return dp[i][t];
        int notTake = f(i - 1, t, a, dp);
        int take = a[i] <= t ? f(i - 1, t - a[i], a, dp) : 0;
        return dp[i][t] = (notTake + take) % MOD;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: 1D counting DP
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[0] = 1 (the empty subset). For each x, for t from K down to x: dp[t] += dp[t-x].
    // ?    Iterating downward means each x is used at most once. Zeros are handled naturally
    // ?    (t from K down to 0: dp[t] += dp[t] doubles). O(n*K) time, O(K) space."
    //
    // * DRY RUN (K = 6): start dp[0]=1 ; +1: dp[1]=1 ; +2: dp[3]=1, dp[2]=1 ;
    //   +3: dp[6]+=dp[3]=1, dp[5]+=1, dp[4]+=1, dp[3]+=dp[0] -> 2 ; +3: dp[6] += dp[3]=2 -> 3
    // =================================================================================
    static int optimal(int[] a, int k) {
        int[] dp = new int[k + 1];
        dp[0] = 1;
        for (int x : a)
            for (int t = k; t >= x; t--) dp[t] = (dp[t] + dp[t - x]) % MOD;
        return dp[k];
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 3};
        System.out.println(memo(a, 6) + " " + optimal(a, 6));   // 3 3
        int[] z = {0, 1, 1};
        System.out.println(memo(z, 1) + " " + optimal(z, 1));   // 4 4
    }
}
