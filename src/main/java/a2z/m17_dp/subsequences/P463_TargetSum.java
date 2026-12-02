package a2z.m17_dp.subsequences;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #463 Target sum
 * https://takeuforward.org/practice/dsa/target-sum
 * =====================================================================================
 *
 * PROBLEM
 *   Put '+' or '-' before each number; count assignments equal to target (mod 1e9+7).
 *     [1,1,1,1,1], target = 3  ->  5
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "The '+' numbers form S1 and the '-' numbers form S2, with S1 - S2 = target.
 * That's exactly Count Partitions with Given Difference (diff = target), so count
 * subsets with sum (total - target) / 2."
 * Brute: 2^n sign choices. Memo on (i, runningSum) with a HashMap also works.
 * =====================================================================================
 */
public class P463_TargetSum {

    static final int MOD = 1_000_000_007;

    // =================================================================================
    // * APPROACH 1 — Recursion over signs
    // =================================================================================
    static int brute(int[] a, int target) {
        return rec(0, 0, a, target);
    }

    private static int rec(int i, int sum, int[] a, int target) {
        if (i == a.length) return sum == target ? 1 : 0;
        return rec(i + 1, sum + a[i], a, target) + rec(i + 1, sum - a[i], a, target);
    }

    // =================================================================================
    // * APPROACH 2 — Memo on (index, running sum)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Running sums lie in [-total, total], so states are
    // ?   n * (2*total+1). O(n * total)."
    // =================================================================================
    static int memo(int[] a, int target) {
        return memo(0, 0, a, target, new HashMap<>());
    }

    private static int memo(int i, int sum, int[] a, int target, Map<Long, Integer> dp) {
        if (i == a.length) return sum == target ? 1 : 0;
        long key = ((long) i << 32) | (sum & 0xffffffffL);
        Integer c = dp.get(key);
        if (c != null) return c;
        int res = (memo(i + 1, sum + a[i], a, target, dp) + memo(i + 1, sum - a[i], a, target, dp)) % MOD;
        dp.put(key, res);
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: reduce to count subsets with sum (total - target) / 2
    // =================================================================================
    // * DRY RUN: total 5, target 3 -> S2 = 1 -> subsets of five 1s summing to 1 = 5
    // * COMPLEXITY: Time O(n * S2), Space O(S2).
    // =================================================================================
    static int optimal(int[] a, int target) {
        int total = Arrays.stream(a).sum();
        if (total - target < 0 || (total - target) % 2 != 0) return 0;
        int s2 = (total - target) / 2;
        int[] dp = new int[s2 + 1];
        dp[0] = 1;
        for (int x : a)
            for (int t = s2; t >= x; t--) dp[t] = (dp[t] + dp[t - x]) % MOD;
        return dp[s2];
    }

    public static void main(String[] args) {
        int[] a = {1, 1, 1, 1, 1};
        System.out.println(brute(a, 3) + " " + memo(a, 3) + " " + optimal(a, 3));   // 5 5 5
    }
}
