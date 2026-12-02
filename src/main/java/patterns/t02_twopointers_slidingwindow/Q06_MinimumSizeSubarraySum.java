package patterns.t02_twopointers_slidingwindow;

/**
 * =====================================================================================
 * Q06 Minimum Size Subarray Sum            PATTERN: variable window (shortest valid)
 * (LeetCode 209)
 * =====================================================================================
 *
 * PROBLEM
 *   POSITIVE integers. Length of the shortest subarray with sum >= target (0 if none).
 *     target 7, [2,3,1,2,4,3]  ->  2   ([4,3])
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Shortest subarray such that <condition>" + all positive means MONOTONIC: extending a
 * window only increases its sum. So: expand right until valid, then shrink left while it
 * stays valid, recording the length. (With negatives, use prefix sums + a monotonic
 * deque: LeetCode 862, see t10.)
 *
 * | Approach                              | Time       | Space |
 * |---------------------------------------|------------|-------|
 * | Brute: all subarrays                  | O(n^2)     | O(1)  |
 * | Better: prefix sums + binary search   | O(n log n) | O(n)  |
 * | Optimal: sliding window               | O(n)       | O(1)  |
 * =====================================================================================
 */
public class Q06_MinimumSizeSubarraySum {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int target, int[] a) {
        int best = Integer.MAX_VALUE;
        for (int i = 0; i < a.length; i++) {
            int sum = 0;
            for (int j = i; j < a.length; j++) {
                sum += a[j];
                if (sum >= target) { best = Math.min(best, j - i + 1); break; }   // longer can't be shorter
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: prefix sums are increasing, so binary search the end
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "pre[] is strictly increasing (positive values). For each
    // ?   start i, find the smallest j with pre[j] >= pre[i] + target by binary search.
    // ?   O(n log n)."
    // =================================================================================
    static int better(int target, int[] a) {
        int n = a.length, best = Integer.MAX_VALUE;
        long[] pre = new long[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + a[i];
        for (int i = 0; i < n; i++) {
            long want = pre[i] + target;
            int lo = i + 1, hi = n + 1;
            while (lo < hi) { int mid = (lo + hi) >>> 1; if (pre[mid] >= want) hi = mid; else lo = mid + 1; }
            if (lo <= n) best = Math.min(best, lo - i);
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: shrink while valid
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Expand r and add a[r] to the sum. While the sum >= target, the window [l..r] is
    // ?    valid: record its length and try to shrink it by removing a[l++]. Each element is
    // ?    added once and removed once: O(n), O(1)."
    //
    // * DRY RUN (target 7, [2,3,1,2,4,3])
    //   r=3 sum 8 -> len 4, remove 2 -> 6
    //   r=4 sum 10 -> len 4, remove 3 -> 7 -> len 3, remove 1 -> 6
    //   r=5 sum 9 -> len 3, remove 2 -> 7 -> len 2, remove 4 -> 3   => 2
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(int target, int[] a) {
        int l = 0, sum = 0, best = Integer.MAX_VALUE;
        for (int r = 0; r < a.length; r++) {
            sum += a[r];
            while (sum >= target) {
                best = Math.min(best, r - l + 1);    // valid: record, then try smaller
                sum -= a[l++];
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    public static void main(String[] args) {
        int[] a = {2, 3, 1, 2, 4, 3};
        System.out.println(brute(7, a) + " " + better(7, a) + " " + optimal(7, a));   // 2 2 2
        int[] b = {1, 1, 1};
        System.out.println(brute(11, b) + " " + better(11, b) + " " + optimal(11, b));   // 0 0 0
    }
}
