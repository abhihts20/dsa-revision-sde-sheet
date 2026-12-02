package patterns.t02_twopointers_slidingwindow;

/**
 * =====================================================================================
 * Q07 Subarray Product Less Than K          PATTERN: variable window + counting (r - l + 1)
 * (LeetCode 713)
 * =====================================================================================
 *
 * PROBLEM
 *   Positive integers. Count contiguous subarrays with product strictly less than k.
 *     [10, 5, 2, 6], k = 100  ->  8
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "COUNT subarrays satisfying a monotonic condition" (the product only grows when
 * extending, for positive numbers). For each right end r, find the smallest l with a valid
 * window; then ALL r - l + 1 subarrays ending at r are valid. Summing gives the count in
 * O(n).
 *
 * | Approach                                 | Time       | Space |
 * |------------------------------------------|------------|-------|
 * | Brute: all subarrays (break when >= k)   | O(n^2)     | O(1)  |
 * | Better: log-prefix sums + binary search  | O(n log n) | O(n)  |
 * | Optimal: sliding window                  | O(n)       | O(1)  |
 * =====================================================================================
 */
public class Q07_SubarrayProductLessThanK {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int[] a, int k) {
        int count = 0;
        for (int i = 0; i < a.length; i++) {
            long p = 1;
            for (int j = i; j < a.length; j++) {
                p *= a[j];
                if (p >= k) break;                   // can only grow
                count++;
            }
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: logs turn products into sums
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "log(product) = sum of logs, and prefix log-sums are
    // ?   non-decreasing. For each i, binary search the farthest j with pre[j] - pre[i] <
    // ?   log k (with a small epsilon for floating error). O(n log n)."
    // =================================================================================
    static int better(int[] a, int k) {
        if (k <= 1) return 0;
        int n = a.length, count = 0;
        double[] pre = new double[n + 1];
        for (int i = 0; i < n; i++) pre[i + 1] = pre[i] + Math.log(a[i]);
        double lk = Math.log(k) - 1e-9;
        for (int i = 0; i < n; i++) {
            int lo = i, hi = n;                       // largest j with pre[j] - pre[i] < lk
            while (lo < hi) { int mid = (lo + hi + 1) >>> 1; if (pre[mid] - pre[i] < lk) lo = mid; else hi = mid - 1; }
            count += lo - i;
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: sliding window, count r - l + 1 per right end
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Multiply a[r] into the product; while the product >= k, divide out a[l++]. Now
    // ?    every subarray [l'..r] with l <= l' <= r has a product < k, which is r - l + 1 new
    // ?    subarrays ending at r. Edge case: k <= 1 means no product of positive ints is
    // ?    < k, so 0. O(n)."
    //
    // * DRY RUN ([10,5,2,6], k=100)
    //   r0: p=10        -> +1 (1)
    //   r1: p=50        -> +2 (3)
    //   r2: p=100 -> /10 -> p=10, l=1 -> +2 (5)
    //   r3: p=60        -> +3 (8)
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(int[] a, int k) {
        if (k <= 1) return 0;
        long p = 1;
        int l = 0, count = 0;
        for (int r = 0; r < a.length; r++) {
            p *= a[r];
            while (p >= k) p /= a[l++];              // shrink until valid
            count += r - l + 1;                       // all subarrays ending at r
        }
        return count;
    }

    public static void main(String[] args) {
        int[] a = {10, 5, 2, 6};
        System.out.println(brute(a, 100) + " " + better(a, 100) + " " + optimal(a, 100));   // 8 8 8
        System.out.println(brute(a, 0) + " " + better(a, 0) + " " + optimal(a, 0));         // 0 0 0
    }
}
