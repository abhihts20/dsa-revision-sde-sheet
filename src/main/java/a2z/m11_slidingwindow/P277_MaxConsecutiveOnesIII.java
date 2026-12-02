package a2z.m11_slidingwindow;

/**
 * =====================================================================================
 * #277 Max Consecutive Ones III
 * https://takeuforward.org/practice/dsa/max-consecutive-ones-iii
 * =====================================================================================
 *
 * PROBLEM
 *   Binary array; flip at most k zeros. Return the longest run of 1s achievable.
 *     nums = [0, 0, 1, 1, 0, 1, 1, 0, 1], k = 1  ->  5   ([1,1,0->1,1,1])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Reframe: "Longest subarray containing AT MOST k zeros."
 * 2. Progression: "Brute: every start, extend while zeros <= k, O(n^2). Sliding window:
 *    expand r, shrink l while zeros > k, O(2n). Optimised: shrink by at most ONE step
 *    (window never shrinks below the best length), O(n)."
 * 3. Approaches at a glance:
 *    | Approach                       | Time   | Space |
 *    |--------------------------------|--------|-------|
 *    | All starts                     | O(n^2) | O(1)  |
 *    | Window with while-shrink       | O(2n)  | O(1)  |
 *    | Window with if-shrink          | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P277_MaxConsecutiveOnesIII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every start, extend while zeros <= k
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each start i, I extend j, counting zeros, and stop once zeros exceed k. The
    // ?    window i..j-1 is valid. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int longestOnesBrute(int[] nums, int k) {
        int best = 0;
        for (int i = 0; i < nums.length; i++) {
            int zeros = 0;
            for (int j = i; j < nums.length; j++) {
                if (nums[j] == 0) zeros++;
                if (zeros > k) break;
                best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: sliding window with a while-loop shrink
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I expand r and count zeros in the window. While the zero count exceeds k, I move l
    // ?    forward, decrementing the count when a zero leaves. The window is then valid and I
    // ?    record its length. Each pointer moves at most n times: O(2n)."
    //
    // * DRY RUN ([0, 0, 1, 1, 0, 1, 1, 0, 1], k = 1)
    //   r | nums[r] | zeros | shrink                 | window  | len | best
    //   0 |    0    |   1   |                        | [0..0]  |  1  |  1
    //   1 |    0    |   2   | l: 0 -> 1 (zeros 1)    | [1..1]  |  1  |  1
    //   2 |    1    |   1   |                        | [1..2]  |  2  |  2
    //   3 |    1    |   1   |                        | [1..3]  |  3  |  3
    //   4 |    0    |   2   | l: 1 -> 2 (zeros 1)    | [2..4]  |  3  |  3
    //   5 |    1    |   1   |                        | [2..5]  |  4  |  4
    //   6 |    1    |   1   |                        | [2..6]  |  5  |  5
    //   7 |    0    |   2   | l: 2,3,4 -> 5 (zeros 1)| [5..7]  |  3  |  5
    //   8 |    1    |   1   |                        | [5..8]  |  4  |  5
    //
    // * COMPLEXITY: Time O(2n), Space O(1).
    // =================================================================================
    static int longestOnesWindow(int[] nums, int k) {
        int l = 0, zeros = 0, best = 0;
        for (int r = 0; r < nums.length; r++) {
            if (nums[r] == 0) zeros++;
            while (zeros > k) {                      // too many zeros -> shrink
                if (nums[l] == 0) zeros--;
                l++;
            }
            best = Math.max(best, r - l + 1);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: shrink by at most one step (window never decreases)
    // =================================================================================
    // ? INTUITION
    // ?   We only care about the MAX length. Once a window of length L is found, a shorter
    // ?   window can't improve the answer. So when invalid, slide the whole window right by
    // ?   one (move l once) instead of shrinking fully. The window size never decreases, and
    // ?   whenever it's valid it may grow.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A neat optimisation: when the window becomes invalid, I move l forward just once,
    // ?    so the window shifts right while keeping its size. A smaller window could never
    // ?    beat the best answer anyway. I only update the answer when the window is valid.
    // ?    Strictly O(n)."
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int longestOnes(int[] nums, int k) {
        int l = 0, zeros = 0, best = 0;
        for (int r = 0; r < nums.length; r++) {
            if (nums[r] == 0) zeros++;
            if (zeros > k) {                         // invalid: slide instead of shrink
                if (nums[l] == 0) zeros--;
                l++;
            }
            if (zeros <= k) best = Math.max(best, r - l + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {0, 0, 1, 1, 0, 1, 1, 0, 1};
        int[] b = {1, 1, 1, 0, 0, 0, 1, 1, 1, 1, 0};
        System.out.println(longestOnesBrute(a, 1) + " " + longestOnesWindow(a, 1) + " " + longestOnes(a, 1));   // 5 5 5
        System.out.println(longestOnesBrute(b, 2) + " " + longestOnesWindow(b, 2) + " " + longestOnes(b, 2));   // 6 6 6
    }
}
