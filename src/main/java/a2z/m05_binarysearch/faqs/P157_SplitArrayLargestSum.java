package a2z.m05_binarysearch.faqs;

/**
 * =====================================================================================
 * #157 Split array - largest sum
 * https://takeuforward.org/practice/dsa/split-array---largest-sum
 * =====================================================================================
 *
 * PROBLEM
 *   Split the array into k non-empty CONTIGUOUS parts so that the largest part-sum is
 *   minimised. Return that sum.
 *     Input : a = [7, 2, 5, 10, 8], k = 2  ->  Output: 18   ([7,2,5] and [10,8])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Say it: "This is the SAME problem as Book Allocation (#152) and Painter's Partition
 *    (#150): minimise the maximum sum of contiguous groups. Binary search the answer in
 *    [max, sum] with a greedy count of parts."
 * 2. Approaches at a glance:
 *    | Approach                    | Time                  | Space |
 *    |-----------------------------|-----------------------|-------|
 *    | Try every limit max..sum    | O((sum - max) * n)    | O(1)  |
 *    | Binary search on limit      | O(n * log(sum - max)) | O(1)  |
 *    (A DP solution, O(k * n^2), also exists; mention it but binary search is optimal.)
 * =====================================================================================
 */
public class P157_SplitArrayLargestSum {

    // =================================================================================
    // * APPROACH 1 — BRUTE: try every limit from max to sum
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every candidate answer is between the largest element and the total sum. I try
    // ?    them in increasing order and greedily count how many parts are needed so no part
    // ?    exceeds the limit. The first limit needing at most k parts is the answer."
    //
    // * DRY RUN (a = [7, 2, 5, 10, 8], k = 2)
    //   The scan runs from max = 10 to sum = 32.
    //    lim | greedy split          | parts needed | <= 2 ?
    //     10 | [7 2][5][10][8]       |      4       | no
    //     14 | [7 2 5][10][8]        |      3       | no
    //     17 | [7 2 5][10][8]        |      3       | no
    //     18 | [7 2 5][10 8]         |      2       | YES -> return 18
    //   This is Book Allocation with the words changed: same greedy count, same
    //   monotonic column, so the same binary search over the limit applies.
    //
    // * COMPLEXITY: Time O((sum - max) * n), Space O(1).
    // =================================================================================
    static int splitLinear(int[] a, int k) {
        int max = 0, sum = 0;
        for (int x : a) { max = Math.max(max, x); sum += x; }
        for (int lim = max; lim <= sum; lim++) {
            if (partsNeeded(a, lim) <= k) return lim;
        }
        return sum;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: binary search on the largest part sum
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Feasibility is monotonic: if I can split with largest sum <= L, I can also do it
    // ?    for any bigger L. I binary search L in [max, sum]. For mid, I greedily extend the
    // ?    current part while its sum stays within mid, starting a new part otherwise. If
    // ?    the number of parts is at most k, mid works and I go left. With fewer parts I can
    // ?    always split further to get exactly k, as long as k <= n. O(n log(sum))."
    //
    // * DRY RUN (a = [7, 2, 5, 10, 8], k = 2)    range [10, 32]
    //   low high mid | greedy parts                | parts | <=2? | action
    //   10   32  21  | [7,2,5] [10,8]              |   2   | yes  | ans=21, high=20
    //   10   20  15  | [7,2,5] [10] [8]            |   3   | no   | low=16
    //   16   20  18  | [7,2,5] [10,8]              |   2   | yes  | ans=18, high=17
    //   16   17  16  | [7,2,5] [10] [8]            |   3   | no   | low=17
    //   17   17  17  | [7,2,5] [10] [8]            |   3   | no   | low=18
    //   return 18
    //
    // * COMPLEXITY: Time O(n log(sum - max)), Space O(1).
    // =================================================================================
    static int split(int[] a, int k) {
        int low = 0, high = 0;
        for (int x : a) { low = Math.max(low, x); high += x; }
        int ans = high;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (partsNeeded(a, mid) <= k) {
                ans = mid;                           // feasible; try a smaller maximum
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }
        return ans;
    }

    // Greedy: number of contiguous parts needed so that no part sum exceeds 'limit'.
    private static int partsNeeded(int[] a, int limit) {
        int parts = 1;
        long cur = 0;
        for (int x : a) {
            if (cur + x > limit) {                   // start a new part
                parts++;
                cur = x;
            } else {
                cur += x;
            }
        }
        return parts;
    }

    public static void main(String[] args) {
        int[] a = {7, 2, 5, 10, 8};
        System.out.println("Linear: " + splitLinear(a, 2));                                  // 18
        System.out.println("Binary: " + split(a, 2) + " " + split(new int[]{1, 2, 3, 4, 5}, 2)); // 18 9
    }
}
