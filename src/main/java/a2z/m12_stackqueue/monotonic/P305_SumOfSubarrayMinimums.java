package a2z.m12_stackqueue.monotonic;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #305 Sum of Subarray Minimums
 * https://takeuforward.org/practice/dsa/sum-of-subarray-minimums
 * =====================================================================================
 *
 * PROBLEM
 *   Sum of min(subarray) over all contiguous subarrays, modulo 1e9+7.
 *     [3, 1, 2, 4]  ->  17
 *       mins: [3]=3 [1]=1 [2]=2 [4]=4 [3,1]=1 [1,2]=1 [2,4]=2 [3,1,2]=1 [1,2,4]=1 [3,1,2,4]=1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: every subarray with a running min, O(n^2). Optimal: CONTRIBUTION
 *    technique. Count, for each arr[i], how many subarrays have it as their minimum, then
 *    sum arr[i] * count. O(n) with monotonic stacks."
 * 2. KEY INSIGHT (contribution):
 *      left[i]  = distance to the previous element STRICTLY smaller (PSE)
 *      right[i] = distance to the next element SMALLER OR EQUAL     (NSE)
 *      arr[i] is the minimum of exactly left[i] * right[i] subarrays.
 *    The asymmetric (< vs <=) tie-break ensures each subarray with duplicate minima is
 *    counted exactly once.
 * 3. Approaches at a glance:
 *    | Approach                    | Time   | Space |
 *    |-----------------------------|--------|-------|
 *    | All subarrays, running min  | O(n^2) | O(1)  |
 *    | Contribution + mono stacks  | O(n)   | O(n)  |
 * =====================================================================================
 */
public class P305_SumOfSubarrayMinimums {

    static final long MOD = 1_000_000_007L;

    // =================================================================================
    // * APPROACH 1 — BRUTE: every subarray with a running minimum
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start i, I extend the end j, update the running minimum, and add it to
    // ?    the total. O(n^2), too slow for n = 3 * 10^4."
    //
    // * DRY RUN (arr = [3, 1, 2, 4])
    //   mn is carried along as j grows, so each subarray's minimum costs O(1), not a
    //   fresh scan — but every one of the n*(n+1)/2 = 10 subarrays is still visited.
    //    i | j | subarray     | mn | running total
    //    0 | 0 | [3]          | 3  |  3
    //    0 | 1 | [3, 1]       | 1  |  4
    //    0 | 2 | [3, 1, 2]    | 1  |  5
    //    0 | 3 | [3, 1, 2, 4] | 1  |  6
    //    1 | 1 | [1]          | 1  |  7
    //    1 | 2 | [1, 2]       | 1  |  8
    //    1 | 3 | [1, 2, 4]    | 1  |  9
    //    2 | 2 | [2]          | 2  | 11
    //    2 | 3 | [2, 4]       | 2  | 13
    //    3 | 3 | [4]          | 4  | 17
    //   -> 17. Notice 1 is the minimum of six different subarrays: the monotonic-stack
    //   solution counts that span once (how far 1 reaches left and right) instead of
    //   rediscovering it six times.
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static long sumBrute(int[] arr) {
        long total = 0;
        for (int i = 0; i < arr.length; i++) {
            int mn = Integer.MAX_VALUE;
            for (int j = i; j < arr.length; j++) {
                mn = Math.min(mn, arr[j]);
                total = (total + mn) % MOD;
            }
        }
        return total;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: contribution of each element via monotonic stacks
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Instead of enumerating subarrays, I ask: in how many subarrays is arr[i] the
    // ?    minimum? It's the minimum of any subarray that starts after the previous smaller
    // ?    element and ends before the next smaller element. If the previous smaller is at p
    // ?    and the next smaller-or-equal is at q, there are (i - p) choices of start and
    // ?    (q - i) choices of end. Using < on one side and <= on the other avoids
    // ?    double-counting equal values. I find p and q for all i with monotonic stacks in
    // ?    O(n), then sum arr[i] * (i - p) * (q - i) modulo 1e9+7."
    //
    // * DRY RUN ([3, 1, 2, 4])
    //   i | val | prev smaller p | next smaller-or-equal q | count (i-p)*(q-i) | contribution
    //   0 |  3  |      -1        |          1              |   1 * 1 = 1       |   3
    //   1 |  1  |      -1        |          4 (none)       |   2 * 3 = 6       |   6
    //   2 |  2  |       1        |          4              |   1 * 2 = 2       |   4
    //   3 |  4  |       2        |          4              |   1 * 1 = 1       |   4
    //   total = 3 + 6 + 4 + 4 = 17
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static long sumSubarrayMins(int[] arr) {
        int n = arr.length;
        int[] pse = new int[n], nse = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {                // previous STRICTLY smaller
            while (!st.isEmpty() && arr[st.peek()] >= arr[i]) st.pop();
            pse[i] = st.isEmpty() ? -1 : st.peek();
            st.push(i);
        }
        st.clear();
        for (int i = n - 1; i >= 0; i--) {           // next smaller OR EQUAL
            while (!st.isEmpty() && arr[st.peek()] > arr[i]) st.pop();
            nse[i] = st.isEmpty() ? n : st.peek();
            st.push(i);
        }
        long total = 0;
        for (int i = 0; i < n; i++) {
            long count = (long) (i - pse[i]) * (nse[i] - i);   // subarrays where arr[i] is the min
            total = (total + count % MOD * arr[i]) % MOD;
        }
        return total;
    }

    public static void main(String[] args) {
        int[] a = {3, 1, 2, 4}, b = {11, 81, 94, 43, 3}, c = {2, 2, 2};
        System.out.println(sumBrute(a) + " " + sumSubarrayMins(a));   // 17 17
        System.out.println(sumBrute(b) + " " + sumSubarrayMins(b));   // 444 444
        System.out.println(sumBrute(c) + " " + sumSubarrayMins(c));   // 12 12 (duplicates counted once)
    }
}
