package patterns.t15_dp;

import java.util.Arrays;
import java.util.TreeMap;

/**
 * =====================================================================================
 * Q02 Delete and Earn                       PATTERN: reduce to a known DP (house robber)
 * (LeetCode 740)
 * =====================================================================================
 *
 * PROBLEM
 *   Pick nums[i] to earn nums[i] points; then every element equal to nums[i]-1 or
 *   nums[i]+1 is deleted. Maximise the points.
 *     [3,4,2] -> 6 (take 4 deletes 3 ; take 2)      [2,2,3,3,3,4] -> 9 (take all three 3s)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * If you take a value v once, you might as well take ALL copies: earn v * count(v).
 * Taking v forbids v-1 and v+1, i.e. "no two ADJACENT values", which is House Robber on
 * the value line: points[v] = v * count(v). This kind of REDUCTION to a known DP is a
 * pattern in itself.
 *
 * | Approach                                           | Time            | Space   |
 * |----------------------------------------------------|-----------------|---------|
 * | Brute: recursion over distinct values (take/skip)  | O(2^d)          | O(d)    |
 * | Better: house robber over the full range 0..max    | O(n + max)      | O(max)  |
 * | Optimal: house robber over SORTED distinct values  | O(n + d log d)  | O(d)    |
 * =====================================================================================
 */
public class Q02_DeleteAndEarn {

    // * APPROACH 1 — brute over distinct values
    static int brute(int[] a) {
        TreeMap<Integer, Integer> sum = new TreeMap<>();
        for (int x : a) sum.merge(x, x, Integer::sum);
        Integer[] vals = sum.keySet().toArray(new Integer[0]);
        return rec(vals, sum, 0, Integer.MIN_VALUE);
    }

    private static int rec(Integer[] vals, TreeMap<Integer, Integer> sum, int i, int lastTaken) {
        if (i == vals.length) return 0;
        int skip = rec(vals, sum, i + 1, lastTaken);
        int take = vals[i] - 1 == lastTaken ? 0 : sum.get(vals[i]) + rec(vals, sum, i + 1, vals[i]);
        return Math.max(skip, take);
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: house robber over 0..max
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "points[v] = v * count(v), then rob houses 0..max with no
    // ?   two adjacent: dp = max(dp[v-1], dp[v-2] + points[v]). O(n + max)."
    // * DRY RUN ([2,2,3,3,3,4]): points [0,0,4,9,4] -> robber: 0,0,4,9,9 -> 9
    // =================================================================================
    static int better(int[] a) {
        int max = Arrays.stream(a).max().getAsInt();
        int[] points = new int[max + 1];
        for (int x : a) points[x] += x;
        int prev2 = 0, prev = 0;
        for (int v = 0; v <= max; v++) {
            int cur = Math.max(prev, prev2 + points[v]);
            prev2 = prev;
            prev = cur;
        }
        return prev;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL for sparse large values: robber over sorted distinct values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "When the values are huge but few, walk the sorted distinct values. If v is
    // ?    adjacent to the previous distinct value (prev + 1), it's a real robber choice;
    // ?    otherwise there's no conflict, so just add. O(n + d log d)."
    // * COMPLEXITY: Time O(n + d log d), Space O(d).
    // =================================================================================
    static int optimal(int[] a) {
        TreeMap<Integer, Integer> sum = new TreeMap<>();
        for (int x : a) sum.merge(x, x, Integer::sum);
        int take = 0, skip = 0;                       // best ending with the previous value taken / skipped
        Integer prevVal = null;
        for (var e : sum.entrySet()) {
            int v = e.getKey(), pts = e.getValue();
            int best = Math.max(take, skip);
            if (prevVal != null && v == prevVal + 1) {
                take = skip + pts;                    // can't combine with taking prevVal
            } else {
                take = best + pts;                    // no conflict
            }
            skip = best;
            prevVal = v;
        }
        return Math.max(take, skip);
    }

    public static void main(String[] args) {
        int[][] tests = {{3, 4, 2}, {2, 2, 3, 3, 3, 4}, {1, 1, 1, 2, 4, 5, 5, 5, 6}};
        for (int[] t : tests) System.out.print(brute(t) + "/" + better(t) + "/" + optimal(t) + " ");   // 6 9 18
        System.out.println();
    }
}
