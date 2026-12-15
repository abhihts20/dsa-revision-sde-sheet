package a2z.m17_dp.subsequences;

import java.util.Arrays;

/**
 * =====================================================================================
 * #462 Minimum coins (Coin Change)
 * https://takeuforward.org/practice/dsa/minimum-coins
 * =====================================================================================
 *
 * PROBLEM
 *   Unlimited coins of each denomination; fewest coins to make 'amount', or -1.
 *     coins = [2, 5], amount = 3  ->  -1     ;   [1, 2, 5], 11 -> 3 (5+5+1)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * WHY NOT GREEDY? "[1, 3, 4], amount 6: greedy 4+1+1 = 3 coins, optimal 3+3 = 2."
 *
 * UNBOUNDED pattern: after TAKING coin i, I stay at index i (I can take it again).
 *   f(i, t) = min( f(i-1, t) , 1 + f(i, t - coins[i]) )
 *   base i == 0: t % coins[0] == 0 ? t / coins[0] : INF
 * memo O(n*T) -> tabulation -> 1D with t ASCENDING (ascending = reuse allowed). O(T) space.
 * =====================================================================================
 */
public class P462_MinimumCoins {

    static final int INF = (int) 1e9;

    // =================================================================================
    // * APPROACH 1 — Memoisation
    //
    // * DRY RUN (coins = [1, 2, 5], amount = 11)
    //   The take branch recurses on the SAME index i, not i-1, because each coin may be
    //   used any number of times — that single difference is what makes this unbounded
    //   rather than 0/1 knapsack.
    //   States completed (13 of them), a representative slice:
    //    (i, t)   | notTake | take = 1 + f(i, t - c[i]) | dp
    //    (1, 1)   |    1    | 2 > 1, so INF             |  1   (one 1-coin)
    //    (1, 2)   |    2    | 1 + dp(1, 0) = 1          |  1   (one 2-coin)
    //    (1, 3)   |    3    | 1 + dp(1, 1) = 2          |  2   (2 + 1)
    //    (1, 5)   |    5    | 1 + dp(1, 3) = 3          |  3   (2 + 2 + 1)
    //    (1, 11)  |   11    | 1 + dp(1, 9) = 6          |  6   (five 2s and a 1)
    //    (2, 11)  |    6    | 1 + dp(2, 6) = 3          |  3   (5 + 5 + 1)
    //   -> 3.
    //   The i == 0 base case answers with t / c[0] when c[0] divides t exactly, and INF
    //   otherwise. INF is a large sentinel rather than -1 so that Math.min propagates
    //   impossibility upward without a special case; the caller converts any result
    //   still >= INF back to -1.
    //   ([2, 5] with amount 3: no combination works, so f returns INF and the wrapper
    //   reports -1 — exactly the case the sentinel exists for.)
    //
    // =================================================================================
    static int memo(int[] coins, int amount) {
        int[][] dp = new int[coins.length][amount + 1];
        for (int[] r : dp) Arrays.fill(r, -1);
        int r = f(coins.length - 1, amount, coins, dp);
        return r >= INF ? -1 : r;
    }

    private static int f(int i, int t, int[] c, int[][] dp) {
        if (i == 0) return t % c[0] == 0 ? t / c[0] : INF;
        if (dp[i][t] != -1) return dp[i][t];
        int notTake = f(i - 1, t, c, dp);
        int take = c[i] <= t ? 1 + f(i, t - c[i], c, dp) : INF;   // stay at i: unlimited supply
        return dp[i][t] = Math.min(notTake, take);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: 1D DP over amounts
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[t] = fewest coins for amount t; dp[0] = 0, others INF. For each coin, sweep t
    // ?    UPWARD from coin to amount: dp[t] = min(dp[t], dp[t - coin] + 1). Upward means
    // ?    dp[t - coin] may already include this coin, which is exactly unlimited use.
    // ?    O(n*amount), O(amount)."
    //
    // * DRY RUN ([1,2,5], 11): after coin 1: dp[t] = t ; coin 2: dp[t] = ceil(t/2) ;
    //   coin 5: dp[5]=1, dp[10]=2, dp[11]=dp[6]+1 = 2+1 = 3 -> 3
    // =================================================================================
    static int optimal(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, INF);
        dp[0] = 0;
        for (int c : coins)
            for (int t = c; t <= amount; t++) dp[t] = Math.min(dp[t], dp[t - c] + 1);
        return dp[amount] >= INF ? -1 : dp[amount];
    }

    public static void main(String[] args) {
        System.out.println(memo(new int[]{2, 5}, 3) + " " + optimal(new int[]{2, 5}, 3));            // -1 -1
        System.out.println(memo(new int[]{1, 2, 5}, 11) + " " + optimal(new int[]{1, 2, 5}, 11));    // 3 3
    }
}
