package a2z.m04_hashing;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #126 Longest subarray with sum K
 * https://takeuforward.org/practice/dsa/longest-subarray-with-sum-k
 * =====================================================================================
 *
 * PROBLEM
 *   Return the length of the longest contiguous subarray whose sum equals k (0 if none).
 *     Input : nums = [1, 2, 3, 1, 1, 1, 1], k = 3
 *     Output: 3   ([1, 1, 1])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. THE crucial clarifying question:
 *    "Can the array contain NEGATIVE numbers (or zeros)?"
 *    - Only positives (or non-negatives): sliding window / two pointers is optimal,
 *      O(n) time and O(1) space.
 *    - Negatives allowed: the window trick breaks; use prefix sums + HashMap,
 *      O(n) time and O(n) space. This is the optimal for the general case.
 *
 * 2. Progression:
 *    "Brute: all subarrays, O(n^3) or O(n^2). Prefix sum + hashing: O(n), works for any
 *     integers. If all numbers are positive: two pointers, O(n) and O(1)."
 *
 * 3. KEY INSIGHT (prefix sums):
 *    "Define prefix[i] = nums[0] + ... + nums[i], the running sum up to index i. For two
 *     indices i < j, the elements strictly after i and up to j sum to
 *         sum(i+1..j) = prefix[j] - prefix[i]
 *     (the total up to j minus the total up to i). So a subarray ending at j has sum k
 *     iff some earlier prefix equals prefix[j] - k. For the LONGEST one, I want the
 *     EARLIEST such i (length is j - i), so I only store the FIRST index of each prefix
 *     sum.
 *     Example: nums = [2, 3, -1, 4], k = 6. prefix = [2, 5, 4, 8]. At j = 3, prefix = 8,
 *     and 8 - 6 = 2 was first seen at i = 0, so nums[1..3] = [3, -1, 4] sums to 6 and has
 *     length 3 - 0 = 3."
 *
 * 4. Pattern recognition: prefix-sum + hashmap solves #127 (sum 0), #128 (count sum k),
 *    #129 (count xor k), Binary Subarrays With Sum, Nice Subarrays, and more.
 *
 * 5. Approaches at a glance:
 *    | Approach                   | Time   | Space | Works with negatives? |
 *    |----------------------------|--------|-------|-----------------------|
 *    | All subarrays (3 loops)    | O(n^3) | O(1)  | yes                   |
 *    | All subarrays (running sum)| O(n^2) | O(1)  | yes                   |
 *    | Prefix sum + HashMap       | O(n)   | O(n)  | yes  (optimal general)|
 *    | Two pointers / window      | O(n)   | O(1)  | NO   (optimal positives) |
 * =====================================================================================
 */
public class P126_LongestSubarraySumK {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every subarray, sum computed from scratch
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I try every start i and end j, sum nums[i..j] with a third loop, and if it equals
    // ?    k I update the maximum length j - i + 1. O(n^3)."
    // * COMPLEXITY: Time O(n^3), Space O(1).
    // =================================================================================
    static int longestBrute(int[] nums, long k) {
        int best = 0;
        for (int i = 0; i < nums.length; i++) {
            for (int j = i; j < nums.length; j++) {
                long sum = 0;
                for (int x = i; x <= j; x++) sum += nums[x];
                if (sum == k) best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: every subarray with a running sum
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For a fixed start i, I extend j and keep a running sum, so each subarray costs
    // ?    O(1). O(n^2) time, O(1) space. To go faster I need to avoid enumerating every
    // ?    start, and prefix sums let me look up the right start directly."
    //
    // * DRY RUN ([1,2,3,1,1,1,1], k=3)
    //   i=0: 1, 3 (len 2) ...
    //   i=2: 3 (len 1) ...
    //   i=3: 1, 2, 3 (len 3) ...
    //   i=4: 1, 2, 3 (len 3)       -> best 3
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int longestBetter(int[] nums, long k) {
        int best = 0;
        for (int i = 0; i < nums.length; i++) {
            long sum = 0;
            for (int j = i; j < nums.length; j++) {
                sum += nums[j];                      // sum of nums[i..j]
                if (sum == k) best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (any integers): prefix sum + HashMap of FIRST occurrence
    // =================================================================================
    // ? INTUITION
    // ?   Let prefix(j) = nums[0] + ... + nums[j]. A subarray (i, j] has sum k iff
    // ?   prefix(i) = prefix(j) - k. While scanning, store each prefix sum with the FIRST
    // ?   index where it appeared. At index j, if (prefix - k) was seen at index i, the
    // ?   subarray i+1..j has sum k and length j - i. The earliest i gives the longest.
    // ?   Two details:
    // ?     - prefix == k itself means the subarray 0..j works (length j + 1). Equivalently,
    // ?       pre-store prefix 0 at index -1.
    // ?     - Do NOT overwrite an existing prefix's index. Later indices give SHORTER
    // ?       subarrays. (This matters when zeros or negatives repeat prefix sums.)
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll use prefix sums. If the sum up to index j is S, a subarray ending at j has
    // ?    sum k exactly when some earlier prefix sum equals S - k. I store each prefix sum
    // ?    in a HashMap with the first index where it occurred. At each j I check whether
    // ?    S - k is in the map; if so, the subarray after that index up to j works, and I
    // ?    update the max length. Then I insert S only if it isn't already there, because
    // ?    keeping the earliest index gives the longest subarray. I also seed the map with
    // ?    sum 0 at index -1 to handle subarrays starting at 0. This works with negatives
    // ?    and zeros: O(n) time, O(n) space."
    //
    // * DRY RUN (nums = [1, 2, 3, 1, 1, 1, 1], k = 3)   map starts {0: -1}
    //   j | x | S  | S-k | found at | len | map insert
    //   0 | 1 | 1  | -2  |   -      |  -  | 1:0
    //   1 | 2 | 3  |  0  |  -1      |  2  | 3:1
    //   2 | 3 | 6  |  3  |   1      |  1  | 6:2
    //   3 | 1 | 7  |  4  |   -      |  -  | 7:3
    //   4 | 1 | 8  |  5  |   -      |  -  | 8:4
    //   5 | 1 | 9  |  6  |   2      |  3  | 9:5
    //   6 | 1 | 10 |  7  |   3      |  3  | 10:6
    //   best = 3
    //
    // * COMPLEXITY: Time O(n) average (O(n log n) with TreeMap), Space O(n).
    // =================================================================================
    static int longestPrefixHash(int[] nums, long k) {
        Map<Long, Integer> firstIdx = new HashMap<>();
        firstIdx.put(0L, -1);                        // empty prefix: lets subarrays start at 0
        long sum = 0;
        int best = 0;
        for (int j = 0; j < nums.length; j++) {
            sum += nums[j];                          // prefix sum up to j
            Integer i = firstIdx.get(sum - k);       // earliest prefix that leaves sum k
            if (i != null) best = Math.max(best, j - i);
            firstIdx.putIfAbsent(sum, j);            // keep FIRST occurrence only
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL (non-negative numbers only): two pointers / sliding window
    // =================================================================================
    // ? INTUITION
    // ?   With non-negative numbers, extending the window can only increase (or keep) the
    // ?   sum, and shrinking it can only decrease it. So:
    // ?     - expand right one step at a time, adding nums[right];
    // ?     - while sum > k, shrink from the left;
    // ?     - if sum == k, record the window length.
    // ?   Each pointer moves at most n times -> O(n), with O(1) space.
    // ?   Breaks with negatives: a negative could later reduce an oversized sum, so
    // ?   shrinking eagerly may skip the answer.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If all numbers are non-negative, I can do better on space with a sliding window.
    // ?    I move right forward and add each element. If the sum exceeds k, I move left
    // ?    forward, subtracting, until it's at most k. Whenever the sum equals k I record the
    // ?    window length. Both pointers only move forward, so it's O(2n) = O(n) time and
    // ?    O(1) space. This doesn't work with negatives, because a sum that's too large could
    // ?    still come back down."
    //
    // * DRY RUN (nums = [1, 2, 3, 1, 1, 1, 1], k = 3)
    //   right | add | sum | shrink?                 | window      | ==k? best
    //   0     | 1   | 1   |                         | [0,0]       |
    //   1     | 2   | 3   |                         | [0,1]       | ✓ 2
    //   2     | 3   | 6   | -1 ->5, -2 ->3 (left=2) | [2,2]       | ✓ 2
    //   3     | 1   | 4   | -3 ->1 (left=3)         | [3,3]       |
    //   4     | 1   | 2   |                         | [3,4]       |
    //   5     | 1   | 3   |                         | [3,5]       | ✓ 3
    //   6     | 1   | 4   | -1 ->3 (left=4)         | [4,6]       | ✓ 3
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int longestTwoPointers(int[] nums, long k) {
        int left = 0, best = 0;
        long sum = 0;
        for (int right = 0; right < nums.length; right++) {
            sum += nums[right];                      // expand the window
            while (left <= right && sum > k) {
                sum -= nums[left++];                 // shrink while too large
            }
            if (sum == k) best = Math.max(best, right - left + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 1, 1, 1, 1};
        System.out.println("Brute       : " + longestBrute(a, 3));        // 3
        System.out.println("Better      : " + longestBetter(a, 3));       // 3
        System.out.println("Prefix+Hash : " + longestPrefixHash(a, 3));   // 3
        System.out.println("Two pointers: " + longestTwoPointers(a, 3));  // 3
        int[] neg = {2, 0, 0, 3, -1, 1};
        System.out.println("With negatives/zeros (k=3): hash=" + longestPrefixHash(neg, 3)
                + " brute=" + longestBetter(neg, 3));                       // 5 5
    }
}
