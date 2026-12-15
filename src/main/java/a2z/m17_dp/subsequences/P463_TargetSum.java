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
    //
    // * DRY RUN (a = [1, 1, 1, 1, 1], target = 3)
    //   Each element is given a + or a - sign, so the tree has 2^5 = 32 leaves and each
    //   leaf scores 1 if its running sum equals the target.
    //   With five ones, a leaf's sum depends only on HOW MANY are positive:
    //    positives | negatives | sum        | leaves with this shape | counts ?
    //        5     |     0     | 5          | C(5,5) = 1             | no
    //        4     |     1     | 4 - 1 = 3  | C(5,4) = 5             | YES
    //        3     |     2     | 3 - 2 = 1  | C(5,3) = 10            | no
    //        2     |     3     | 2 - 3 = -1 | C(5,2) = 10            | no
    //        1     |     4     | 1 - 4 = -3 | C(5,1) = 5             | no
    //        0     |     5     | -5         | C(5,0) = 1             | no
    //   -> 5, the five ways to choose which single element gets the minus sign.
    //   All 32 leaves are visited to find them. Because the array holds duplicates,
    //   many different branches arrive at the same (index, running sum) pair — which
    //   is exactly the redundancy the memoised version collapses.
    //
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
    //
    // * DRY RUN (a = [1, 1, 1, 1, 1], target = 3)
    //   The state is (index, running sum). A HashMap is used rather than an array
    //   because the running sum ranges over [-total, total] and would need an offset to
    //   index an array; the map takes the negative keys directly.
    //   States completed, in order (15 in total, against 32 leaves):
    //    order | (i, sum) | value | order | (i, sum) | value
    //      1   | (4,  4)  |   1   |   9   | (2,  0)  |   1
    //      2   | (4,  2)  |   1   |  10   | (1,  1)  |   4
    //      3   | (3,  3)  |   2   |  11   | (4, -4)  |   0
    //      4   | (4,  0)  |   0   |  12   | (3, -3)  |   0
    //      5   | (3,  1)  |   1   |  13   | (2, -2)  |   0
    //      6   | (2,  2)  |   3   |  14   | (1, -1)  |   1
    //      7   | (4, -2)  |   0   |  15   | (0,  0)  |   5
    //      8   | (3, -1)  |   0   |
    //   -> 5, from dp[(0, 0)].
    //   Read (2, 2) = 3: from index 2 with a running sum of 2, three sign choices for
    //   the remaining three ones reach 3. Every later branch that arrives at (2, 2)
    //   gets that 3 straight from the map instead of re-expanding eight leaves.
    //   15 states against 32 leaves is a modest saving at n = 5, but the leaf count
    //   doubles per element while the state count grows only linearly.
    //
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
