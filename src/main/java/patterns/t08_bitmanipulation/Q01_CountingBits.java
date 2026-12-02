package patterns.t08_bitmanipulation;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q01 Counting Bits                         PATTERN: bit DP (x >> 1, x & (x-1))
 * (LeetCode 338)
 * =====================================================================================
 *
 * PROBLEM
 *   ans[i] = number of 1 bits in i, for every i in 0..n.
 *     n = 5  ->  [0,1,1,2,1,2]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Computing popcount for each i separately is O(n log n). Bits of i relate to a SMALLER
 * number whose answer is already known:
 *   ans[i] = ans[i >> 1] + (i & 1)       (drop the lowest bit)
 *   ans[i] = ans[i & (i-1)] + 1          (drop the lowest SET bit)
 * Either gives O(n) DP.
 *
 * | Approach                         | Time       | Space |
 * |----------------------------------|------------|-------|
 * | Brute: popcount each number      | O(n log n) | O(1)  |
 * | Optimal: DP via i >> 1           | O(n)       | O(1) extra |
 * | Optimal: DP via i & (i-1)        | O(n)       | O(1) extra |
 * =====================================================================================
 */
public class Q01_CountingBits {

    // =================================================================================
    // * APPROACH 1 — BRUTE: Kernighan per number
    // =================================================================================
    static int[] brute(int n) {
        int[] ans = new int[n + 1];
        for (int i = 0; i <= n; i++) ans[i] = PatternGuide.popcount(i);
        return ans;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: shift DP
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "i >> 1 is i without its last bit, and it's smaller, so its answer is known. Add
    // ?    back the last bit (i & 1). One addition per number: O(n)."
    // * DRY RUN: 5 = 101 -> ans[2] (10 -> 1) + 1 = 2
    // =================================================================================
    static int[] shiftDp(int n) {
        int[] ans = new int[n + 1];
        for (int i = 1; i <= n; i++) ans[i] = ans[i >> 1] + (i & 1);
        return ans;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: lowest-set-bit DP
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "i & (i-1) removes exactly one set bit, so
    // ?   ans[i] = ans[i & (i-1)] + 1."
    // * DRY RUN: 6 = 110 -> 6 & 5 = 100 = 4 -> ans[4] + 1 = 2
    // * COMPLEXITY: Time O(n), Space O(1) extra.
    // =================================================================================
    static int[] lowbitDp(int n) {
        int[] ans = new int[n + 1];
        for (int i = 1; i <= n; i++) ans[i] = ans[i & (i - 1)] + 1;
        return ans;
    }

    public static void main(String[] args) {
        System.out.println(Arrays.toString(brute(5)) + Arrays.toString(shiftDp(5)) + Arrays.toString(lowbitDp(5)));   // [0,1,1,2,1,2] x3
    }
}
