package a2z.m17_dp.subsequences;

import java.util.Arrays;

/**
 * =====================================================================================
 * #464 Coin change II (number of combinations)
 * https://takeuforward.org/practice/dsa/coin-change-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Unlimited coins; count the COMBINATIONS (order doesn't matter) making the amount.
 *     [1, 2, 5], amount 5  ->  4   (5 | 2+2+1 | 2+1+1+1 | 1x5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Unbounded + counting: f(i, t) = f(i-1, t) + f(i, t - coins[i]).
 *  LOOP ORDER MATTERS in the 1D version: coins in the OUTER loop counts combinations
 *  (each multiset once). Amounts in the outer loop would count permutations (1+2 and
 *  2+1 separately)."
 * memo O(n*T) -> 1D O(T).
 * =====================================================================================
 */
public class P464_CoinChangeII {

    static final int MOD = 1_000_000_007;

    // =================================================================================
    // * APPROACH 1 — Memoisation
    //
    // * DRY RUN (coins = [1, 2, 5], amount = 5)
    //   Counting COMBINATIONS, not permutations, so the take branch stays at index i
    //   (a coin may repeat) while notTake moves to i-1 (and never comes back). That
    //   one-way movement is what stops 1+2 and 2+1 being counted as two answers.
    //   States completed:
    //    (i, t)  | notTake | take            | dp
    //    (1, 1)  |    1    | 2 > 1 -> 0      |  1   ({1})
    //    (1, 3)  |    1    | dp(1,1) = 1     |  2   ({1,1,1}, {2,1})
    //    (1, 5)  |    1    | dp(1,3) = 2     |  3   ({1x5}, {2,1,1,1}, {2,2,1})
    //    (1, 0)  |    1    | 0               |  1   (the empty selection)
    //    (2, 0)  |    1    | 0               |  1
    //    (2, 5)  |    3    | dp(2,0) = 1     |  4   (adds {5})
    //   -> 4: {1,1,1,1,1}, {1,1,1,2}, {1,2,2}, {5}.
    //   The i == 0 base returns 1 when c[0] divides t exactly — one way to pay the
    //   remainder in 1-coins — and 0 otherwise. Note it returns a COUNT of 1, not a
    //   boolean; getting this base wrong is the usual source of off-by-one answers.
    //
    // =================================================================================
    static int memo(int[] coins, int amount) {
        int[][] dp = new int[coins.length][amount + 1];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(coins.length - 1, amount, coins, dp);
    }

    private static int f(int i, int t, int[] c, int[][] dp) {
        if (i == 0) return t % c[0] == 0 ? 1 : 0;
        if (dp[i][t] != -1) return dp[i][t];
        int notTake = f(i - 1, t, c, dp);
        int take = c[i] <= t ? f(i, t - c[i], c, dp) : 0;
        return dp[i][t] = (notTake + take) % MOD;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: 1D, coins outer / amounts ascending inner
    // =================================================================================
    // * DRY RUN (amount 5): coin1: dp = [1,1,1,1,1,1] ; coin2: dp = [1,1,2,2,3,3] ;
    //   coin5: dp[5] += dp[0] -> 4
    // * COMPLEXITY: Time O(n*amount), Space O(amount).
    // =================================================================================
    static int optimal(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        dp[0] = 1;
        for (int c : coins)
            for (int t = c; t <= amount; t++) dp[t] = (dp[t] + dp[t - c]) % MOD;
        return dp[amount];
    }

    public static void main(String[] args) {
        System.out.println(memo(new int[]{1, 2, 5}, 5) + " " + optimal(new int[]{1, 2, 5}, 5));   // 4 4
    }
}
