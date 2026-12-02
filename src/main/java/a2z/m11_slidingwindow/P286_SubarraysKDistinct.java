package a2z.m11_slidingwindow;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * #286 Subarrays with K Different Integers
 * https://takeuforward.org/practice/dsa/subarrays-with-k-different-integers
 * =====================================================================================
 *
 * PROBLEM
 *   Count subarrays containing EXACTLY k distinct integers.
 *     nums = [1, 2, 1, 3, 4], k = 3  ->  3   ([1,2,1,3], [2,1,3], [1,3,4])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: every subarray with a set, O(n^2). Optimal:
 *    atMost(k) - atMost(k - 1) with a frequency-map sliding window, O(n)."
 * 2. Why not a direct 'exactly k' window? "For a fixed right end, the valid starts for
 *    'exactly k' form a range that isn't at one end. 'At most k' always means all starts
 *    from l to r, so it's countable in O(1) per step."
 * 3. Approaches at a glance:
 *    | Approach                     | Time   | Space |
 *    |------------------------------|--------|-------|
 *    | All subarrays + set          | O(n^2) | O(n)  |
 *    | atMost(k) - atMost(k-1)      | O(n)   | O(n)  |
 * =====================================================================================
 */
public class P286_SubarraysKDistinct {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every start, extend with a set
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "From each start, I extend right adding values to a set. Whenever the set size is
    // ?    exactly k, I count the subarray; once it exceeds k, I stop. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static int countBrute(int[] nums, int k) {
        int cnt = 0;
        for (int i = 0; i < nums.length; i++) {
            Set<Integer> seen = new HashSet<>();
            for (int j = i; j < nums.length; j++) {
                seen.add(nums[j]);
                if (seen.size() == k) cnt++;
                else if (seen.size() > k) break;
            }
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: atMost(k) - atMost(k - 1)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "atMost(k) counts subarrays with at most k distinct values: I expand r, adding to a
    // ?    frequency map; while the map has more than k keys I shrink l, removing keys that
    // ?    reach zero; then I add r - l + 1, since all those windows ending at r are valid.
    // ?    The exact count is atMost(k) - atMost(k - 1). Each pass is O(n)."
    //
    // * DRY RUN (nums = [1, 2, 1, 3, 4], k = 3)
    //   atMost(3): r=0 +1, r=1 +2, r=2 +3, r=3 +4,
    //              r=4: 4 distinct -> drop 1 (still one 1 left), drop 2 (gone) -> l=2,
    //                   window [1,3,4] -> +3          total 13
    //   atMost(2): r=0 +1, r=1 +2, r=2 +3, r=3 (3 distinct -> shrink to l=2 {1,3}) +2,
    //              r=4 ({1,3,4} -> shrink to l=3 {3,4}) +2 -> 10
    //   13 - 10 = 3
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int subarraysWithKDistinct(int[] nums, int k) {
        return atMost(nums, k) - atMost(nums, k - 1);
    }

    private static int atMost(int[] nums, int k) {
        if (k < 0) return 0;
        Map<Integer, Integer> freq = new HashMap<>();
        int l = 0, cnt = 0;
        for (int r = 0; r < nums.length; r++) {
            freq.merge(nums[r], 1, Integer::sum);
            while (freq.size() > k) {
                int v = nums[l++];
                if (freq.merge(v, -1, Integer::sum) == 0) freq.remove(v);
            }
            cnt += r - l + 1;
        }
        return cnt;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 1, 3, 4}, b = {1, 2, 1, 2, 3};
        System.out.println(countBrute(a, 3) + " " + subarraysWithKDistinct(a, 3));   // 3 3
        System.out.println(countBrute(b, 2) + " " + subarraysWithKDistinct(b, 2));   // 7 7
    }
}
