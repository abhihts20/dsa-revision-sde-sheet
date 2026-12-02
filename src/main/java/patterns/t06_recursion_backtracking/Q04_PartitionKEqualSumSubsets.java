package patterns.t06_recursion_backtracking;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q04 Partition to K Equal Sum Subsets      PATTERN: bucket-filling backtracking + pruning
 * (LeetCode 698)
 * =====================================================================================
 *
 * PROBLEM
 *   Can nums be split into k non-empty subsets with equal sums?
 *     [4,3,2,3,5,2,1], k = 4  ->  true   ((5),(1,4),(2,3),(2,3))
 *     [1,2,3,4], k = 3        ->  false
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Assign each element to one of k buckets: k^n raw choices, but small n (<= 16) means
 * backtracking with STRONG PRUNING, or bitmask DP.
 * Prunes that matter:
 *   1. total % k != 0 or max > target -> false immediately.
 *   2. Sort DESCENDING: big items fail fast.
 *   3. Symmetry: if putting an item into an EMPTY bucket failed, other empty buckets
 *      will fail too, so stop trying them.
 *   4. Skip buckets with the same current sum as a bucket already tried.
 *
 * | Approach                                | Time            | Space   |
 * |-----------------------------------------|-----------------|---------|
 * | Brute: assign to buckets, no pruning    | O(k^n)          | O(n)    |
 * | Better: backtracking with pruning       | far below k^n   | O(n + k)|
 * | Optimal: bitmask DP over subsets        | O(n * 2^n)      | O(2^n)  |
 * =====================================================================================
 */
public class Q04_PartitionKEqualSumSubsets {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every bucket for every item
    // =================================================================================
    static boolean brute(int[] a, int k) {
        int total = Arrays.stream(a).sum();
        if (total % k != 0) return false;
        return assign(a, 0, new int[k], total / k, false);
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: same search with the pruning rules
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Target = total / k. Sort descending. Place item i into each bucket that has room,
    // ?    recurse, undo. If a bucket is empty after undoing, break: any other empty bucket
    // ?    is symmetric. Also skip a bucket whose sum equals the previous bucket's. With
    // ?    these prunes, n = 16 runs instantly."
    // =================================================================================
    static boolean better(int[] input, int k) {
        int total = Arrays.stream(input).sum();
        if (total % k != 0) return false;
        int[] a = input.clone();
        Arrays.sort(a);
        for (int i = 0, j = a.length - 1; i < j; i++, j--) { int t = a[i]; a[i] = a[j]; a[j] = t; }   // descending
        if (a[0] > total / k) return false;
        return assign(a, 0, new int[k], total / k, true);
    }

    private static boolean assign(int[] a, int i, int[] bucket, int target, boolean prune) {
        if (i == a.length) {
            for (int b : bucket) if (b != target) return false;
            return true;
        }
        for (int b = 0; b < bucket.length; b++) {
            if (bucket[b] + a[i] > target) continue;
            if (prune && b > 0 && bucket[b] == bucket[b - 1]) continue;   // equivalent bucket
            bucket[b] += a[i];
            if (assign(a, i + 1, bucket, target, prune)) return true;
            bucket[b] -= a[i];
            if (prune && bucket[b] == 0) break;       // empty-bucket symmetry
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (guaranteed bound): bitmask DP
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "dp[mask] = the fill level of the current bucket (sum of the chosen items mod
    // ?    target), or -1 if mask is unreachable. From a reachable mask, add any unused item
    // ?    that fits in the current bucket (dp + a[i] <= target); the new level is
    // ?    (dp + a[i]) % target. The answer is dp[full] == 0. O(n * 2^n)."
    //
    // * DRY RUN ([1,2,3,4], k=3): total 10 % 3 != 0 -> false immediately
    // * COMPLEXITY: Time O(n * 2^n), Space O(2^n).
    // =================================================================================
    static boolean optimal(int[] a, int k) {
        int total = Arrays.stream(a).sum(), n = a.length;
        if (total % k != 0) return false;
        int target = total / k;
        int[] dp = new int[1 << n];
        Arrays.fill(dp, -1);
        dp[0] = 0;
        for (int mask = 0; mask < (1 << n); mask++) {
            if (dp[mask] == -1) continue;
            for (int i = 0; i < n; i++) {
                if ((mask >> i & 1) == 1 || dp[mask] + a[i] > target) continue;
                int next = mask | (1 << i);
                if (dp[next] == -1) dp[next] = (dp[mask] + a[i]) % target;   // close a bucket on reaching target
            }
        }
        return dp[(1 << n) - 1] == 0;
    }

    public static void main(String[] args) {
        int[] a = {4, 3, 2, 3, 5, 2, 1}, b = {1, 2, 3, 4};
        System.out.println(brute(a, 4) + " " + better(a, 4) + " " + optimal(a, 4));   // true x3
        System.out.println(brute(b, 3) + " " + better(b, 3) + " " + optimal(b, 3));   // false x3
        int[] c = {2, 2, 2, 2, 3, 4, 5};
        System.out.println(brute(c, 4) + " " + better(c, 4) + " " + optimal(c, 4));   // false x3
    }
}
