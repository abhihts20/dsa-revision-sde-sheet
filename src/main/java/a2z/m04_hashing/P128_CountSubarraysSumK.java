package a2z.m04_hashing;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #128 Count subarrays with given sum
 * https://takeuforward.org/practice/dsa/count-subarrays-with-given-sum
 * =====================================================================================
 *
 * PROBLEM
 *   Return how many contiguous subarrays have sum exactly k.
 *     Input : nums = [1, 2, 3], k = 3
 *     Output: 2   ([1, 2] and [3])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Negatives allowed?" (Yes, so no sliding window.) "Count can be large?"
 *
 * 2. Difference from #126 (longest): "For COUNTING, I store HOW MANY times each prefix
 *    sum occurred (not its first index), because every earlier occurrence of S - k
 *    starts a distinct valid subarray ending here."
 *
 * 3. KEY INSIGHT:
 *    "#subarrays ending at j with sum k  =  #earlier prefixes equal to (prefix_j - k)."
 *
 * 4. Approaches at a glance:
 *    | Approach                 | Time   | Space |
 *    |--------------------------|--------|-------|
 *    | All subarrays (3 loops)  | O(n^3) | O(1)  |
 *    | Running sum (2 loops)    | O(n^2) | O(1)  |
 *    | Prefix sum + count map   | O(n)   | O(n)  |
 * =====================================================================================
 */
public class P128_CountSubarraysSumK {

    // =================================================================================
    // * APPROACH 1 — BRUTE: all subarrays, sum from scratch
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Enumerate every subarray i..j, sum it with a third loop, and count when it
    // ?    equals k. O(n^3)."
    // * COMPLEXITY: Time O(n^3), Space O(1).
    // =================================================================================
    static int countBrute(int[] nums, int k) {
        int cnt = 0;
        for (int i = 0; i < nums.length; i++) {
            for (int j = i; j < nums.length; j++) {
                long sum = 0;
                for (int x = i; x <= j; x++) sum += nums[x];
                if (sum == k) cnt++;
            }
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: running sum per start
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Fix the start i, extend j, and maintain the running sum. Each subarray is O(1),
    // ?    so O(n^2) total."
    //
    // * DRY RUN ([1,2,3], k=3): i=0: 1, 3✓, 6 ; i=1: 2, 5 ; i=2: 3✓ -> 2
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int countBetter(int[] nums, int k) {
        int cnt = 0;
        for (int i = 0; i < nums.length; i++) {
            long sum = 0;
            for (int j = i; j < nums.length; j++) {
                sum += nums[j];
                if (sum == k) cnt++;
            }
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: prefix sum + HashMap of prefix-sum COUNTS
    // =================================================================================
    // ? INTUITION
    // ?   Let prefix(x) = nums[0] + ... + nums[x]; for i < j, sum(i+1..j) = prefix(j) - prefix(i).
    // ?   At index j with prefix sum S, every earlier position i whose prefix sum is S - k
    // ?   gives a subarray (i+1..j) with sum S - (S - k) = k. So add count[S - k] (how many
    // ?   such i exist) to the answer, then record S (count[S]++). Seed count[0] = 1: the
    // ?   "empty prefix" before index 0, so subarrays starting at index 0 are counted too.
    // ?   Example: nums = [1, 2, 1, 2, 1], k = 3. Prefix sums: 1, 3, 4, 6, 7.
    // ?     j=1: S=3, look for 0 -> seeded once      -> +1  ([1,2])
    // ?     j=2: S=4, look for 1 -> seen once (i=0)  -> +1  ([2,1])
    // ?     j=3: S=6, look for 3 -> seen once (i=1)  -> +1  ([1,2])
    // ?     j=4: S=7, look for 4 -> seen once (i=2)  -> +1  ([2,1])      total 4
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a running prefix sum and a HashMap from prefix-sum value to how many
    // ?    times it has occurred, seeded with {0: 1}. At each element I compute the new
    // ?    prefix sum S. Every earlier prefix equal to S - k marks the start of a subarray
    // ?    ending here with sum k, so I add map[S - k] to my answer. Then I increment
    // ?    map[S]. It's important to look up before inserting, so a subarray can't be empty
    // ?    when k is 0. One pass: O(n) time, O(n) space, and it handles negatives."
    //
    // * DRY RUN (nums = [1, 2, 3], k = 3)    map = {0:1}
    //   j | x | S | S-k | map[S-k] | ans | map after
    //   0 | 1 | 1 | -2  |    0     |  0  | {0:1, 1:1}
    //   1 | 2 | 3 |  0  |    1     |  1  | {0:1, 1:1, 3:1}
    //   2 | 3 | 6 |  3  |    1     |  2  | {.., 6:1}
    //   answer 2
    //
    // * DRY RUN with negatives (nums = [3, -3, 3], k = 3): S: 3, 0, 3
    //   j=0: S-k=0 -> 1 (subarray [3])            ans 1, map {0:1,3:1}
    //   j=1: S-k=-3 -> 0                          ans 1, map {0:2,3:1}
    //   j=2: S-k=0 -> 2 ([3,-3,3] and [3] at end)  ans 3
    //
    // * COMPLEXITY: Time O(n) average, Space O(n).
    // =================================================================================
    static int countPrefix(int[] nums, int k) {
        Map<Long, Integer> count = new HashMap<>();
        count.put(0L, 1);                            // empty prefix seen once
        long sum = 0;
        int ans = 0;
        for (int x : nums) {
            sum += x;                                // prefix sum up to here
            ans += count.getOrDefault(sum - k, 0);   // all valid starts for this end
            count.merge(sum, 1, Integer::sum);       // record this prefix AFTER the lookup
        }
        return ans;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3};
        System.out.println("Brute : " + countBrute(a, 3));                    // 2
        System.out.println("Better: " + countBetter(a, 3));                   // 2
        System.out.println("Prefix: " + countPrefix(a, 3));                   // 2
        System.out.println("Neg   : " + countPrefix(new int[]{3, -3, 3}, 3)); // 3
    }
}
