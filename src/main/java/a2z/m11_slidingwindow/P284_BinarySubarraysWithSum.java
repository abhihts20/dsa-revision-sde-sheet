package a2z.m11_slidingwindow;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #284 Binary Subarrays With Sum
 * https://takeuforward.org/practice/dsa/binary-subarrays-with-sum
 * =====================================================================================
 *
 * PROBLEM
 *   Count non-empty subarrays of a BINARY array whose sum equals goal.
 *     nums = [1, 0, 1, 0, 1], goal = 2  ->  4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: all subarrays, O(n^2). Prefix sum + HashMap (as in #128):
 *    O(n) time, O(n) space. Optimal for non-negative arrays: atMost(goal) -
 *    atMost(goal - 1) with a sliding window, O(n) time and O(1) space."
 * 2. KEY INSIGHT (the "exactly = atMost(k) - atMost(k-1)" trick):
 *    "Counting windows with sum EXACTLY k is awkward because zeros make the window
 *     non-unique. Counting windows with sum AT MOST k is easy: for each right end r, after
 *     shrinking, all (r - l + 1) windows ending at r are valid. Subtracting atMost(k-1)
 *     leaves exactly k."
 * 3. Approaches at a glance:
 *    | Approach                   | Time   | Space |
 *    |----------------------------|--------|-------|
 *    | All subarrays              | O(n^2) | O(1)  |
 *    | Prefix sum + HashMap       | O(n)   | O(n)  |
 *    | atMost(k) - atMost(k-1)    | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P284_BinarySubarraysWithSum {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every subarray with a running sum
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start, I extend the end with a running sum and count when it equals the
    // ?    goal; since values are non-negative, I can stop once the sum exceeds goal. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int countBrute(int[] nums, int goal) {
        int cnt = 0;
        for (int i = 0; i < nums.length; i++) {
            int sum = 0;
            for (int j = i; j < nums.length; j++) {
                sum += nums[j];
                if (sum == goal) cnt++;
                else if (sum > goal) break;          // can only grow further
            }
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: prefix sum + HashMap of counts
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Exactly the 'count subarrays with sum k' technique: at each index add the number
    // ?    of earlier prefix sums equal to prefix - goal, then record the current prefix.
    // ?    O(n) time, O(n) space."
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int countPrefix(int[] nums, int goal) {
        Map<Integer, Integer> freq = new HashMap<>();
        freq.put(0, 1);
        int sum = 0, cnt = 0;
        for (int x : nums) {
            sum += x;
            cnt += freq.getOrDefault(sum - goal, 0);
            freq.merge(sum, 1, Integer::sum);
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: atMost(goal) - atMost(goal - 1)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I write a helper atMost(k) that counts subarrays with sum at most k: expand r, and
    // ?    while the sum exceeds k, shrink l. Then every subarray ending at r and starting
    // ?    between l and r is valid, which is r - l + 1 of them. The number with sum exactly
    // ?    goal is atMost(goal) - atMost(goal - 1). If goal - 1 is negative, atMost returns 0.
    // ?    Two linear passes, O(1) extra space."
    //
    // * DRY RUN (nums = [1, 0, 1, 0, 1], goal = 2)
    //   atMost(2): r=0 +1, r=1 +2, r=2 +3, r=3 +4, r=4 (sum 3 -> shrink to l=1) +4 -> 14
    //   atMost(1): r=0 +1, r=1 +2, r=2 (sum 2 -> l=1) +2, r=3 +3, r=4 (sum 2 -> l=3) +2 -> 10
    //   answer = 14 - 10 = 4
    //
    // * COMPLEXITY: Time O(2 * 2n), Space O(1).
    // =================================================================================
    static int numSubarraysWithSum(int[] nums, int goal) {
        return atMost(nums, goal) - atMost(nums, goal - 1);
    }

    private static int atMost(int[] nums, int k) {
        if (k < 0) return 0;
        int l = 0, sum = 0, cnt = 0;
        for (int r = 0; r < nums.length; r++) {
            sum += nums[r];
            while (sum > k) sum -= nums[l++];        // shrink until sum <= k
            cnt += r - l + 1;                        // all windows ending at r with start in [l, r]
        }
        return cnt;
    }

    public static void main(String[] args) {
        int[] a = {1, 0, 1, 0, 1}, b = {0, 0, 0, 0, 0};
        System.out.println(countBrute(a, 2) + " " + countPrefix(a, 2) + " " + numSubarraysWithSum(a, 2));   // 4 4 4
        System.out.println(countBrute(b, 0) + " " + countPrefix(b, 0) + " " + numSubarraysWithSum(b, 0));   // 15 15 15
    }
}
