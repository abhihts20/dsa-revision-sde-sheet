package a2z.m12_stackqueue.monotonic;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #306 Sum of Subarray Ranges
 * https://takeuforward.org/practice/dsa/sum-of-subarray-ranges
 * =====================================================================================
 *
 * PROBLEM
 *   Return the sum of (max - min) over all contiguous subarrays.
 *     [1, 3, 3]  ->  4
 *       [1,3]=2, [1,3,3]=2, others 0 -> 4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: every subarray tracking a running max and min, O(n^2).
 *    Optimal: sum(max - min) = sum(max) - sum(min). Each sum uses the CONTRIBUTION
 *    technique from #305 with monotonic stacks: O(n)."
 * 2. For maxima, flip the comparisons: arr[i] is the max of (i - PGE) * (NGE_or_equal - i)
 *    subarrays.
 * 3. Approaches at a glance:
 *    | Approach                           | Time   | Space |
 *    |------------------------------------|--------|-------|
 *    | All subarrays, running max/min     | O(n^2) | O(1)  |
 *    | sum(maxes) - sum(mins), contrib.   | O(n)   | O(n)  |
 * =====================================================================================
 */
public class P306_SumOfSubarrayRanges {

    // =================================================================================
    // * APPROACH 1 — BRUTE: running max and min per start
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start, I extend right tracking the running max and min and add max - min
    // ?    for each subarray. O(n^2), which is fine for n <= 1000 and is the expected
    // ?    baseline."
    //
    // * DRY RUN (nums = [1, 3, 3])
    //   Both extremes are carried as j grows; the range of a single element is 0.
    //    i | j | subarray  | mx | mn | mx - mn | running total
    //    0 | 0 | [1]       | 1  | 1  |    0    |  0
    //    0 | 1 | [1, 3]    | 3  | 1  |    2    |  2
    //    0 | 2 | [1, 3, 3] | 3  | 1  |    2    |  4
    //    1 | 1 | [3]       | 3  | 3  |    0    |  4
    //    1 | 2 | [3, 3]    | 3  | 3  |    0    |  4
    //    2 | 2 | [3]       | 3  | 3  |    0    |  4
    //   -> 4.
    //   This is Sum of Subarray Minimums twice over: the answer equals (sum of all
    //   subarray maxima) - (sum of all subarray minima), so the optimal version runs
    //   the same monotonic-stack count twice with the comparison flipped.
    //   No modulo here, unlike P305 — the ranges are summed in a long as they are.
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static long rangesBrute(int[] nums) {
        long total = 0;
        for (int i = 0; i < nums.length; i++) {
            int mx = nums[i], mn = nums[i];
            for (int j = i; j < nums.length; j++) {
                mx = Math.max(mx, nums[j]);
                mn = Math.min(mn, nums[j]);
                total += mx - mn;
            }
        }
        return total;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: contribution technique for maxima and minima
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The sum of ranges equals the sum of all subarray maxima minus the sum of all
    // ?    subarray minima. For the minima, each element contributes value times the number
    // ?    of subarrays where it's the minimum, from the previous-smaller and
    // ?    next-smaller-or-equal boundaries. For the maxima, the same with
    // ?    previous-greater and next-greater-or-equal. Four monotonic-stack passes, each
    // ?    O(n)."
    //
    // * DRY RUN ([1, 3, 3])
    //   subarrays: [1] [3] [3] [1,3] [3,3] [1,3,3]
    //   maxima   :  1   3   3   3     3     3     -> sum 16
    //   minima   :  1   3   3   1     3     1     -> sum 12
    //   16 - 12 = 4
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static long subArrayRanges(int[] nums) {
        return sumOf(nums, true) - sumOf(nums, false);
    }

    // isMax = true -> sum of subarray maxima ; false -> sum of subarray minima
    private static long sumOf(int[] a, boolean isMax) {
        int n = a.length;
        int[] left = new int[n], right = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {                // previous strictly "better" element
            while (!st.isEmpty() && (isMax ? a[st.peek()] <= a[i] : a[st.peek()] >= a[i])) st.pop();
            left[i] = st.isEmpty() ? -1 : st.peek();
            st.push(i);
        }
        st.clear();
        for (int i = n - 1; i >= 0; i--) {           // next "better or equal" element
            while (!st.isEmpty() && (isMax ? a[st.peek()] < a[i] : a[st.peek()] > a[i])) st.pop();
            right[i] = st.isEmpty() ? n : st.peek();
            st.push(i);
        }
        long total = 0;
        for (int i = 0; i < n; i++) total += (long) a[i] * (i - left[i]) * (right[i] - i);
        return total;
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 3}, b = {4, -2, -3, 4, 1};
        System.out.println(rangesBrute(a) + " " + subArrayRanges(a));   // 4 4
        System.out.println(rangesBrute(b) + " " + subArrayRanges(b));   // 59 59
    }
}
