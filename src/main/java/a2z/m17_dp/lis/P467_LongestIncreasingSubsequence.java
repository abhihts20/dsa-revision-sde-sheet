package a2z.m17_dp.lis;

import java.util.Arrays;

/**
 * =====================================================================================
 * #467 Longest Increasing Subsequence
 * https://takeuforward.org/practice/dsa/longest-increasing-subsequence
 * =====================================================================================
 *
 * PROBLEM
 *   Length of the longest STRICTLY increasing subsequence.
 *     [0, 1, 0, 3, 2, 3]  ->  4   (0, 1, 2, 3)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Recursion f(i, prevIdx): take a[i] if it's > a[prev], or skip it. O(2^n).
 * 2. Memo on (i, prev+1): O(n^2) time, O(n^2) space.
 * 3. Classic 1D DP: dp[i] = LIS ENDING at i = 1 + max dp[j] over j < i with a[j] < a[i].
 *    O(n^2) time, O(n) space. (This form also lets us PRINT the LIS.)
 * 4. OPTIMAL: patience sorting / binary search. tails[k] = smallest possible tail of an
 *    increasing subsequence of length k+1. For each x, replace the first tail >= x (lower
 *    bound) or append. tails' length = LIS. O(n log n).
 * KEY INSIGHT for 4: "Keeping tails as small as possible leaves the most room to extend
 * later. tails is always sorted, so binary search works. Note: tails is NOT the LIS itself."
 * =====================================================================================
 */
public class P467_LongestIncreasingSubsequence {

    // =================================================================================
    // * APPROACH 1 — Memoised recursion f(i, prev)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "At index i with the previously taken index prev (-1 = none): skip -> f(i+1, prev);
    // ?    take if prev == -1 or a[i] > a[prev] -> 1 + f(i+1, i). I shift prev by +1 to index
    // ?    the dp. O(n^2) states x O(1)."
    // =================================================================================
    static int memo(int[] a) {
        int n = a.length;
        int[][] dp = new int[n][n + 1];
        for (int[] r : dp) Arrays.fill(r, -1);
        return f(0, -1, a, dp);
    }

    private static int f(int i, int prev, int[] a, int[][] dp) {
        if (i == a.length) return 0;
        if (dp[i][prev + 1] != -1) return dp[i][prev + 1];
        int len = f(i + 1, prev, a, dp);             // skip
        if (prev == -1 || a[i] > a[prev]) len = Math.max(len, 1 + f(i + 1, i, a, dp));   // take
        return dp[i][prev + 1] = len;
    }

    // =================================================================================
    // * APPROACH 2 — dp[i] = LIS ending at i
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every element alone is length 1. For each i, look at all j < i with a[j] < a[i]
    // ?    and extend: dp[i] = max(dp[i], dp[j] + 1). The answer is max dp. O(n^2), O(n)."
    //
    // * DRY RUN ([0,1,0,3,2,3]): dp = [1, 2, 1, 3, 3, 4] -> 4
    // =================================================================================
    static int quadratic(int[] a) {
        int n = a.length, best = 0;
        int[] dp = new int[n];
        for (int i = 0; i < n; i++) {
            dp[i] = 1;
            for (int j = 0; j < i; j++) if (a[j] < a[i]) dp[i] = Math.max(dp[i], dp[j] + 1);
            best = Math.max(best, dp[i]);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: binary search on tails
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "tails is sorted. For each x, find the first index with tails[idx] >= x. If idx ==
    // ?    size, append (x extends the longest). Else overwrite tails[idx] = x (same length,
    // ?    smaller tail, which is better for the future). Size at the end = LIS length.
    // ?    O(n log n), O(n)."
    //
    // * DRY RUN: 0 -> [0] ; 1 -> [0,1] ; 0 -> [0,1] ; 3 -> [0,1,3] ; 2 -> [0,1,2] ; 3 -> [0,1,2,3] -> 4
    // =================================================================================
    static int optimal(int[] a) {
        int[] tails = new int[a.length];
        int size = 0;
        for (int x : a) {
            int lo = 0, hi = size;
            while (lo < hi) {                        // lower_bound(x)
                int mid = (lo + hi) >>> 1;
                if (tails[mid] < x) lo = mid + 1; else hi = mid;
            }
            tails[lo] = x;
            if (lo == size) size++;
        }
        return size;
    }

    public static void main(String[] args) {
        int[] a = {0, 1, 0, 3, 2, 3};
        int[] b = {10, 9, 2, 5, 3, 7, 101, 18};
        System.out.println(memo(a) + " " + quadratic(a) + " " + optimal(a));   // 4 4 4
        System.out.println(memo(b) + " " + quadratic(b) + " " + optimal(b));   // 4 4 4
    }
}
