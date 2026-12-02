package a2z.m11_slidingwindow;

/**
 * =====================================================================================
 * #285 Count number of Nice subarrays
 * https://takeuforward.org/practice/dsa/count-number-of-nice-subarrays
 * =====================================================================================
 *
 * PROBLEM
 *   A subarray is NICE if it contains exactly k odd numbers. Count nice subarrays.
 *     nums = [2, 2, 2, 1, 2, 2, 1, 2, 2, 2], k = 2  ->  16
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Replace every number by (num % 2). Then 'exactly k odd numbers' becomes
 * 'binary subarray with sum exactly k', which is precisely #284. Use
 * atMost(k) - atMost(k - 1)."
 * Approaches: brute O(n^2); prefix-count map O(n)/O(n); atMost trick O(n)/O(1).
 * =====================================================================================
 */
public class P285_CountNiceSubarrays {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every subarray counting odds
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start, extend right counting odd numbers; count the subarray whenever the
    // ?    odd count equals k and stop once it exceeds k. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int countBrute(int[] nums, int k) {
        int cnt = 0;
        for (int i = 0; i < nums.length; i++) {
            int odd = 0;
            for (int j = i; j < nums.length; j++) {
                odd += nums[j] & 1;
                if (odd == k) cnt++;
                else if (odd > k) break;
            }
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: prefix count of odds + count array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Let prefix = number of odds so far. A subarray ending here has exactly k odds when
    // ?    an earlier prefix equals prefix - k. Prefix values range over 0..n, so a plain
    // ?    array works as the map. O(n) time, O(n) space."
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int countPrefix(int[] nums, int k) {
        int[] freq = new int[nums.length + 1];
        freq[0] = 1;
        int odd = 0, cnt = 0;
        for (int x : nums) {
            odd += x & 1;
            if (odd >= k) cnt += freq[odd - k];
            freq[odd]++;
        }
        return cnt;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: atMost(k) - atMost(k - 1) on parity
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Treating odd numbers as 1 and even as 0, this is 'binary subarrays with sum k'.
    // ?    Subarrays with at most k odds can be counted with a sliding window, adding
    // ?    r - l + 1 for each right end. Exactly k = atMost(k) - atMost(k - 1). O(n) time,
    // ?    O(1) space."
    //
    // * DRY RUN (example, k = 2): the two odds are at indices 3 and 6.
    //   Choices for start: indices 0..3 (4 ways). Choices for end: indices 6..9 (4 ways).
    //   4 * 4 = 16 nice subarrays — the atMost difference computes exactly this.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int numberOfSubarrays(int[] nums, int k) {
        return atMost(nums, k) - atMost(nums, k - 1);
    }

    private static int atMost(int[] nums, int k) {
        if (k < 0) return 0;
        int l = 0, odd = 0, cnt = 0;
        for (int r = 0; r < nums.length; r++) {
            odd += nums[r] & 1;
            while (odd > k) odd -= nums[l++] & 1;
            cnt += r - l + 1;
        }
        return cnt;
    }

    public static void main(String[] args) {
        int[] a = {2, 2, 2, 1, 2, 2, 1, 2, 2, 2}, b = {1, 1, 2, 1, 1};
        System.out.println(countBrute(a, 2) + " " + countPrefix(a, 2) + " " + numberOfSubarrays(a, 2));   // 16 16 16
        System.out.println(countBrute(b, 3) + " " + countPrefix(b, 3) + " " + numberOfSubarrays(b, 3));   // 2 2 2
    }
}
