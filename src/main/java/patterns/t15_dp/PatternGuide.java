package patterns.t15_dp;

import java.util.Arrays;

/**
 * =====================================================================================
 * PATTERN GUIDE — DYNAMIC PROGRAMMING
 * =====================================================================================
 *
 * DP = recursion + memory. Use it when a problem has OPTIMAL SUBSTRUCTURE (the answer is
 * built from answers to subproblems) and OVERLAPPING SUBPROBLEMS (the same subproblem
 * recurs). Signals: "count the ways", "min/max cost", "is it possible", over
 * sequences/grids/strings, especially when greedy has a counter-example.
 *
 * THE 5-STEP RECIPE (say it out loud):
 *   1. STATE: what does f(...) mean? (Most of the difficulty is here.)
 *   2. TRANSITION: try every choice at that state ; combine with +, min, max or OR.
 *   3. BASE CASES.
 *   4. ORDER: memoise top-down, or tabulate bottom-up in dependency order.
 *   5. SPACE: if f(i) depends only on the last row/few states, roll the array.
 *
 * | #  | Family                        | State                    | Example transition                         |
 * |----|-------------------------------|--------------------------|--------------------------------------------|
 * | 1  | Linear (1D)                   | f(i) = answer for prefix | f(i) = f(i-1) + f(i-2) ; max(take, skip)   |
 * | 2  | Grid                          | f(i, j)                  | f(i-1, j) + f(i, j-1)                      |
 * | 3  | 0/1 knapsack / subset sum     | f(i, capacity)           | skip or take once (iterate cap DOWN in 1D) |
 * | 4  | Unbounded knapsack / coins    | f(i, capacity)           | take and STAY at i (iterate cap UP in 1D)  |
 * | 5  | Two sequences (LCS family)    | f(i, j) on prefixes      | match -> f(i-1, j-1) ; else combine        |
 * | 6  | Interval / partition (MCM)    | f(i, j) on a range       | min over split k of f(i,k) + f(k,j) + cost |
 * | 7  | LIS family                    | f(i) = best ENDING at i  | max over j < i with compatible a[j]        |
 * | 8  | State machine                 | f(i, state)              | stock buy/sell, holding/cooldown           |
 * | 9  | Bitmask DP                    | f(mask, last)            | TSP, assignment, small n (<= 20)           |
 * | 10 | Tree DP                       | f(node, flag)            | see t11 Q05/Q06                            |
 *
 * WHERE THESE APPEAR IN THE SHEET: #438-#489 cover families 1-8.
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Decode Ways                         -> linear, counting
 *   Q02 Delete and Earn                     -> linear after a reduction (house robber)
 *   Q03 Perfect Squares                     -> unbounded knapsack / BFS
 *   Q04 Interleaving String                 -> two sequences
 *   Q05 Minimum Score Triangulation         -> interval DP
 *   Q06 Russian Doll Envelopes              -> LIS in 2D (sort trick + binary search)
 *   Q07 Travelling Salesman (bitmask)       -> bitmask DP
 * =====================================================================================
 */
public class PatternGuide {

    // FAMILY 3 — 0/1 knapsack in 1D: capacity DESCENDING so each item is used once
    static int knapsack01(int[] wt, int[] val, int W) {
        int[] dp = new int[W + 1];
        for (int i = 0; i < wt.length; i++)
            for (int w = W; w >= wt[i]; w--) dp[w] = Math.max(dp[w], dp[w - wt[i]] + val[i]);
        return dp[W];
    }

    // FAMILY 4 — unbounded: capacity ASCENDING so dp[w - wt] may already include item i
    static int knapsackUnbounded(int[] wt, int[] val, int W) {
        int[] dp = new int[W + 1];
        for (int i = 0; i < wt.length; i++)
            for (int w = wt[i]; w <= W; w++) dp[w] = Math.max(dp[w], dp[w - wt[i]] + val[i]);
        return dp[W];
    }

    // FAMILY 5 — LCS with two rolling rows
    static int lcs(String a, String b) {
        int[] prev = new int[b.length() + 1];
        for (int i = 1; i <= a.length(); i++) {
            int[] cur = new int[b.length() + 1];
            for (int j = 1; j <= b.length(); j++)
                cur[j] = a.charAt(i - 1) == b.charAt(j - 1) ? prev[j - 1] + 1 : Math.max(prev[j], cur[j - 1]);
            prev = cur;
        }
        return prev[b.length()];
    }

    // FAMILY 6 — interval DP skeleton: fill by increasing LENGTH
    static int mcm(int[] dims) {                     // matrix chain: matrix i is dims[i-1] x dims[i]
        int n = dims.length - 1;
        int[][] dp = new int[n + 1][n + 1];
        for (int len = 2; len <= n; len++)
            for (int i = 1; i + len - 1 <= n; i++) {
                int j = i + len - 1;
                dp[i][j] = Integer.MAX_VALUE;
                for (int k = i; k < j; k++) dp[i][j] = Math.min(dp[i][j], dp[i][k] + dp[k + 1][j] + dims[i - 1] * dims[k] * dims[j]);
            }
        return dp[1][n];
    }

    // FAMILY 7 — LIS in O(n log n) with tails[]
    static int lis(int[] a) {
        int[] tails = new int[a.length];
        int size = 0;
        for (int x : a) {
            int i = Arrays.binarySearch(tails, 0, size, x);
            if (i < 0) i = -(i + 1);                  // the insertion point = lower bound
            tails[i] = x;
            if (i == size) size++;
        }
        return size;
    }

    public static void main(String[] args) {
        System.out.println(knapsack01(new int[]{1, 3, 4}, new int[]{15, 20, 30}, 4));        // 35
        System.out.println(knapsackUnbounded(new int[]{1, 3, 4}, new int[]{15, 20, 30}, 4)); // 60
        System.out.println(lcs("abcde", "ace"));                                            // 3
        System.out.println(mcm(new int[]{10, 20, 30, 40}));                                 // 18000
        System.out.println(lis(new int[]{10, 9, 2, 5, 3, 7, 101, 18}));                     // 4
    }
}
