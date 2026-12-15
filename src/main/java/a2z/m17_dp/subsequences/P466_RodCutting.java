package a2z.m17_dp.subsequences;

import java.util.Arrays;

/**
 * =====================================================================================
 * #466 Rod cutting problem
 * https://takeuforward.org/practice/dsa/rod-cutting-problem
 * =====================================================================================
 *
 * PROBLEM
 *   price[i] = price of a piece of length i+1. Max revenue from a rod of length N.
 *     price = [2,5,7,8], N = 4  ->  10   (2 + 2 -> 5 + 5)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Rephrase: pick piece lengths (reusable) whose total is N, maximising price. That's
 *  unbounded knapsack with weight = i+1, value = price[i], capacity = N (and the total
 *  must be exactly N, which happens automatically since length-1 pieces fill any gap).
 *  memo O(N^2) -> 1D O(N)."
 * =====================================================================================
 */
public class P466_RodCutting {

    // =================================================================================
    // * APPROACH 1 — Memoisation f(i, len)
    //
    // * DRY RUN (price = [2, 5, 7, 8], rod length 4; price[i] is for a piece of
    //            length i+1, so prices are 1->2, 2->5, 3->7, 4->8)
    //   Index i means "pieces of length i+1 are available", and the take branch stays
    //   at i because a length may be cut repeatedly.
    //   States completed:
    //    (i, len) | notTake      | take = price[i] + f(i, len - (i+1)) | dp
    //    (1, 0)   | 0            | 2 > 0 -> NEG                       |  0
    //    (1, 2)   | f(0,2) = 4   | 5 + dp(1,0) = 5                    |  5
    //    (1, 4)   | f(0,4) = 8   | 5 + dp(1,2) = 10                   | 10
    //    (1, 1)   | f(0,1) = 2   | 2 > 1 -> NEG                       |  2
    //    (2, 1)   | dp(1,1) = 2  | 3 > 1 -> NEG                       |  2
    //    (2, 4)   | dp(1,4) = 10 | 7 + dp(2,1) = 9                    | 10
    //    (2, 0)   | 0            | NEG                                |  0
    //    (3, 0)   | 0            | NEG                                |  0
    //    (3, 4)   | dp(2,4) = 10 | 8 + dp(3,0) = 8                    | 10
    //   -> 10, from two pieces of length 2 (5 + 5), which beats one piece of length 4
    //   (8), length 3 plus length 1 (7 + 2 = 9), and four of length 1 (4 x 2 = 8).
    //   The i == 0 base is len * price[0]: the whole remaining rod cut into 1-length
    //   pieces. MIN_VALUE guards the take branch so an oversized piece can never be
    //   chosen by Math.max.
    //
    // =================================================================================
    static int memo(int[] price, int N) {
        int[][] dp = new int[price.length][N + 1];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(price.length - 1, N, price, dp);
    }

    private static int f(int i, int len, int[] price, int[][] dp) {
        if (i == 0) return len * price[0];           // all pieces of length 1
        if (dp[i][len] != -1) return dp[i][len];
        int notTake = f(i - 1, len, price, dp);
        int pieceLen = i + 1;
        int take = pieceLen <= len ? price[i] + f(i, len - pieceLen, price, dp) : Integer.MIN_VALUE;
        return dp[i][len] = Math.max(notTake, take);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: 1D by length (classic "first cut" form)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "best[L] = max over first piece p in 1..L of price[p-1] +
    // ?   best[L-p]. O(N^2) time, O(N) space."
    // * DRY RUN: best1=2, best2=max(2+2, 5)=5, best3=max(2+5, 5+2, 7)=7, best4=max(2+7,5+5,7+2,8)=10
    // =================================================================================
    static int optimal(int[] price, int N) {
        int[] best = new int[N + 1];
        for (int L = 1; L <= N; L++)
            for (int p = 1; p <= Math.min(L, price.length); p++) best[L] = Math.max(best[L], price[p - 1] + best[L - p]);
        return best[N];
    }

    public static void main(String[] args) {
        int[] price = {2, 5, 7, 8};
        System.out.println(memo(price, 4) + " " + optimal(price, 4));   // 10 10
    }
}
