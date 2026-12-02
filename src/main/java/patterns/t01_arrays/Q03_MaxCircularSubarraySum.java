package patterns.t01_arrays;

/**
 * =====================================================================================
 * Q03 Maximum Sum Circular Subarray        PATTERN: Kadane variant
 * (LeetCode 918)
 * =====================================================================================
 *
 * PROBLEM
 *   The array is circular; the subarray may wrap around (each element used at most once).
 *     [5, -3, 5]  ->  10   (5 + 5 wrapping)
 *     [-3, -2, -3] -> -2
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Maximum sum contiguous subarray" means Kadane. The twist is wrapping. KEY INSIGHT: a
 * wrapping subarray is the WHOLE array minus a contiguous middle part. To maximise it,
 * remove the MINIMUM subarray (Kadane for min). So the answer is
 *   max( normalKadaneMax , total - kadaneMin ).
 * Edge case: if all are negative, total - min = 0 (the empty subarray), which isn't
 * allowed, so return normalMax.
 *
 * | Approach                                | Time   | Space |
 * |-----------------------------------------|--------|-------|
 * | Brute: every start, every length (<= n) | O(n^2) | O(1)  |
 * | Better: prefix max of suffix sums       | O(n)   | O(n)  |
 * | Optimal: max Kadane & min Kadane        | O(n)   | O(1)  |
 * =====================================================================================
 */
public class Q03_MaxCircularSubarraySum {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each start, extend up to n elements with index
    // ?   (start + len) % n, tracking the best sum. O(n^2)."
    // =================================================================================
    static int brute(int[] a) {
        int n = a.length, best = Integer.MIN_VALUE;
        for (int s = 0; s < n; s++) {
            int sum = 0;
            for (int len = 0; len < n; len++) {
                sum += a[(s + len) % n];
                best = Math.max(best, sum);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: normal Kadane + (prefix sum + best suffix sum) for the wrap case
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A wrapping subarray = some prefix a[0..i] + some suffix a[j..n-1] with j > i.
    // ?    Precompute rightMax[j] = the best suffix sum starting at >= j. Then for each i,
    // ?    prefixSum(0..i) + rightMax[i+1] is a candidate. O(n) time, O(n) space."
    // =================================================================================
    static int better(int[] a) {
        int n = a.length;
        int[] rightMax = new int[n + 1];
        rightMax[n] = Integer.MIN_VALUE;
        int suf = 0;
        for (int j = n - 1; j >= 0; j--) {
            suf += a[j];
            rightMax[j] = Math.max(rightMax[j + 1], suf);
        }
        int best = PatternGuide.kadane(a), pre = 0;
        for (int i = 0; i < n - 1; i++) {
            pre += a[i];
            best = Math.max(best, pre + rightMax[i + 1]);   // prefix + best non-overlapping suffix
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: one pass computing max-Kadane, min-Kadane and the total
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Either the best subarray doesn't wrap, which is plain Kadane, or it wraps, and
    // ?    then it's total minus the minimum subarray that I 'cut out' of the middle. I run
    // ?    both Kadanes in the same loop. The answer is max(maxSub, total - minSub), except
    // ?    when maxSub < 0 (all negative): then total - minSub would be the empty array, so
    // ?    I return maxSub. O(n), O(1)."
    //
    // * DRY RUN [5, -3, 5]: maxSub = 7 ; minSub = -3 ; total = 7 -> max(7, 7 - (-3) = 10) = 10
    // * DRY RUN [-3,-2,-3]: maxSub = -2 < 0 -> -2
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(int[] a) {
        int curMax = 0, maxSub = Integer.MIN_VALUE, curMin = 0, minSub = Integer.MAX_VALUE, total = 0;
        for (int x : a) {
            curMax = Math.max(x, curMax + x);
            maxSub = Math.max(maxSub, curMax);
            curMin = Math.min(x, curMin + x);
            minSub = Math.min(minSub, curMin);
            total += x;
        }
        return maxSub < 0 ? maxSub : Math.max(maxSub, total - minSub);
    }

    public static void main(String[] args) {
        int[][] tests = {{5, -3, 5}, {-3, -2, -3}, {1, -2, 3, -2}, {3, -1, 2, -1}};
        for (int[] t : tests) System.out.print(brute(t) + "/" + better(t) + "/" + optimal(t) + "  ");   // 10 -2 3 4
        System.out.println();
    }
}
