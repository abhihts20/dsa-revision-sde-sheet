package a2z.m04_hashing;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #127 Largest Subarray with Sum 0
 * https://takeuforward.org/practice/dsa/largest-subarray-with-sum-0
 * =====================================================================================
 *
 * PROBLEM
 *   Return the length of the longest contiguous subarray whose sum is 0 (0 if none).
 *     Input : [1, -1, 3, 2, -2, -3, 3]
 *     Output: 6   ([1, -1, 3, 2, -2, -3])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Relation to #126: "This is 'longest subarray with sum k' with k = 0. Because the
 *    array has negatives, the sliding window doesn't apply, so prefix sums + hashing is
 *    the optimal approach."
 *
 * 2. KEY INSIGHT:
 *    "If the same prefix sum appears at indices i and j (i < j), the elements in between,
 *     i+1..j, add up to 0. To maximise length, remember the FIRST index of each prefix
 *     sum."
 *
 * 3. Approaches at a glance:
 *    | Approach                  | Time   | Space |
 *    |---------------------------|--------|-------|
 *    | All subarrays, running sum| O(n^2) | O(1)  |
 *    | Prefix sum + first index  | O(n)   | O(n)  |
 * =====================================================================================
 */
public class P127_LargestSubarraySum0 {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every start, extend with a running sum
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start i, I extend j and keep a running sum; whenever it's zero I update
    // ?    the best length j - i + 1. O(n^2) time, O(1) space."
    //
    // * DRY RUN ([1,-1,3,2,-2,-3,3])
    //   i=0: sums 1, 0 (len 2), 3, 5, 3, 0 (len 6), 3  -> best 6
    //   later starts can't beat 6 (remaining lengths <= 6)
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int largestBrute(int[] arr) {
        int best = 0;
        for (int i = 0; i < arr.length; i++) {
            long sum = 0;
            for (int j = i; j < arr.length; j++) {
                sum += arr[j];
                if (sum == 0) best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: prefix sum + HashMap (first occurrence)
    // =================================================================================
    // ? INTUITION
    // ?   Let prefix(x) = nums[0] + ... + nums[x]. For i < j, the subarray strictly after i
    // ?   and up to j sums to prefix(j) - prefix(i). Now suppose I'm at index j with running
    // ?   prefix sum S, and the SAME value S was already seen earlier at index i. Then
    // ?       sum(i+1..j) = prefix(j) - prefix(i) = S - S = 0,
    // ?   so nums[i+1..j] is a zero-sum subarray of length j - i.
    // ?   Example: nums = [1, -1, 3, 2, -5]. Prefix sums: 1, 0, 3, 5, 0. The value 0 appears
    // ?   at i = 1 and again at j = 4, so nums[2..4] = [3, 2, -5] sums to 0, length 4 - 1 = 3.
    // ?   Seed the map with {0: -1} so a prefix that is itself 0 (subarray from index 0)
    // ?   is handled. Never overwrite an existing entry; the earliest index gives the
    // ?   longest length.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a running prefix sum and a HashMap from each prefix sum to the first index
    // ?    where it occurred, with 0 mapped to -1 at the start. At each index, if the
    // ?    current prefix sum was seen before, the elements after that earlier index up to
    // ?    here sum to zero, so I update the best length with j minus that index.
    // ?    Otherwise I record this index as the first occurrence. One pass: O(n) time,
    // ?    O(n) space."
    //
    // * DRY RUN (arr = [1, -1, 3, 2, -2, -3, 3])   map = {0: -1}
    //   j | x  | S | seen before? | len      | map
    //   0 | 1  | 1 | no           |          | 1:0
    //   1 | -1 | 0 | yes at -1    | 1-(-1)=2 |
    //   2 | 3  | 3 | no           |          | 3:2
    //   3 | 2  | 5 | no           |          | 5:3
    //   4 | -2 | 3 | yes at 2     | 2        |
    //   5 | -3 | 0 | yes at -1    | 6        |
    //   6 | 3  | 3 | yes at 2     | 4        |
    //   best = 6
    //
    // * COMPLEXITY: Time O(n) average, Space O(n).
    // =================================================================================
    static int largestZeroSum(int[] arr) {
        Map<Long, Integer> firstIdx = new HashMap<>();
        firstIdx.put(0L, -1);                        // empty prefix
        long sum = 0;
        int best = 0;
        for (int j = 0; j < arr.length; j++) {
            sum += arr[j];
            Integer i = firstIdx.get(sum);
            if (i != null) {
                best = Math.max(best, j - i);        // arr[i+1..j] sums to 0
            } else {
                firstIdx.put(sum, j);                // first time we see this prefix sum
            }
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {1, -1, 3, 2, -2, -3, 3};
        System.out.println("Brute : " + largestBrute(a));    // 6
        System.out.println("Prefix: " + largestZeroSum(a));  // 6
    }
}
