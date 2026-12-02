package a2z.m03_arrays.fundamentals;

import java.util.Arrays;

/**
 * =====================================================================================
 * #96 Left Rotate Array by K Places
 * https://takeuforward.org/practice/dsa/left-rotate-array
 * =====================================================================================
 *
 * PROBLEM
 *   Rotate the array left by k positions.
 *     Input : nums = [1, 2, 3, 4, 5], k = 3
 *     Output: [4, 5, 1, 2, 3]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Can k be larger than n?" (Yes. Rotating n times returns the original array,
 *      so first do k = k % n.)
 *    - "Left or right?" (Left here. Right-rotate by k = left-rotate by n - k.)
 *    - "In place?"
 *
 * 2. Progression:
 *    "Brute: rotate by one, k times: O(n*k). Better: save the first k elements in a
 *     temp array, shift the rest, copy back: O(n) time, O(k) space. Optimal: the
 *     reversal algorithm, which is three reversals: O(n) time, O(1) space."
 *
 * 3. KEY INSIGHT:
 *    "Left rotation swaps two BLOCKS: [A | B] -> [B | A]. Reversing the whole array
 *     swaps the blocks but also reverses each block internally. Pre-reversing each
 *     block cancels that out: reverse(A), reverse(B), reverse(all)."
 *
 * 4. Approaches at a glance:
 *    | Approach              | Time   | Space |
 *    |-----------------------|--------|-------|
 *    | Rotate by 1, k times  | O(n*k) | O(1)  |
 *    | Temp of first k       | O(n)   | O(k)  |
 *    | Reversal algorithm    | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P096_LeftRotateByK {

    // =================================================================================
    // * APPROACH 1 — BRUTE: rotate by one, k times
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I already know how to rotate left by one in O(n). Doing that k times rotates
    // ?    by k. After reducing k mod n, it's O(n*k), which can be O(n^2)."
    //
    // * DRY RUN ([1,2,3,4,5], k=3): [2,3,4,5,1] -> [3,4,5,1,2] -> [4,5,1,2,3]
    // * COMPLEXITY: Time O(n*k), Space O(1).
    // =================================================================================
    static void rotateBrute(int[] nums, int k) {
        int n = nums.length;
        if (n == 0) return;
        k %= n;                                     // rotating n times is a no-op
        for (int r = 0; r < k; r++) {
            int first = nums[0];
            for (int i = 1; i < n; i++) nums[i - 1] = nums[i];
            nums[n - 1] = first;
        }
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: temp array holding the first k elements
    // =================================================================================
    // ? INTUITION
    // ?   The first k elements are the ones that wrap around. Save them, shift the other
    // ?   n-k elements left by k, then write the saved block into the last k slots.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Instead of moving one step at a time, I move everything by k at once. I copy
    // ?    the first k elements into a temp array, shift elements from index k onwards
    // ?    left by k positions, and then put the temp elements into the last k positions.
    // ?    That's O(n) time but O(k) extra space."
    //
    // * DRY RUN ([1,2,3,4,5], k=3)
    //   temp = [1,2,3]
    //   shift: nums[0]=4, nums[1]=5      -> [4,5,3,4,5]
    //   place: nums[2..4] = 1,2,3        -> [4,5,1,2,3]
    //
    // * COMPLEXITY: Time O(n), Space O(k).
    // =================================================================================
    static void rotateTemp(int[] nums, int k) {
        int n = nums.length;
        if (n == 0) return;
        k %= n;
        int[] temp = Arrays.copyOfRange(nums, 0, k);         // the block that wraps around
        for (int i = k; i < n; i++) nums[i - k] = nums[i];   // shift remaining block left by k
        for (int i = 0; i < k; i++) nums[n - k + i] = temp[i]; // saved block to the end
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: reversal algorithm
    // =================================================================================
    // ? INTUITION
    // ?   Split nums into A = first k elements and B = the rest. Left rotation turns
    // ?   [A | B] into [B | A].
    // ?     reverse(A)   -> [A' | B ]
    // ?     reverse(B)   -> [A' | B']
    // ?     reverse(all) -> [(B')' | (A')'] = [B | A]
    // ?   The final full reversal swaps the blocks, and the earlier per-block reversals
    // ?   undo the internal flip it causes.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To get O(1) space, I use the reversal trick. Left-rotating by k means the first
    // ?    k elements and the remaining n-k elements swap places. If I reverse the first k,
    // ?    reverse the last n-k, and then reverse the whole array, each block ends up in
    // ?    the right place and in the right internal order. Each reversal is a two-pointer
    // ?    swap, so it's O(n) time and O(1) space. For a right rotation I'd reverse the
    // ?    last k and the first n-k instead."
    //
    // * DRY RUN  ([1, 2, 3, 4, 5], k = 3)
    //   reverse(0..2) : [3, 2, 1, 4, 5]
    //   reverse(3..4) : [3, 2, 1, 5, 4]
    //   reverse(0..4) : [4, 5, 1, 2, 3]   ✓
    //
    // * COMPLEXITY
    //   Time : O(n) — each element is swapped about twice in total.
    //   Space: O(1).
    //
    // ! EDGE CASES: k = 0 or k % n == 0 -> unchanged; k > n -> reduced by mod; n = 0.
    // =================================================================================
    static void rotateReversal(int[] nums, int k) {
        int n = nums.length;
        if (n == 0) return;
        k %= n;
        reverse(nums, 0, k - 1);                    // reverse block A
        reverse(nums, k, n - 1);                    // reverse block B
        reverse(nums, 0, n - 1);                    // reverse everything -> [B | A]
    }

    private static void reverse(int[] a, int l, int r) {
        while (l < r) {                             // two-pointer in-place reversal
            int t = a[l];
            a[l++] = a[r];
            a[r--] = t;
        }
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 4, 5}, b = a.clone(), c = a.clone();
        rotateBrute(a, 3);
        rotateTemp(b, 3);
        rotateReversal(c, 8);                       // 8 % 5 = 3
        System.out.println("Brute   : " + Arrays.toString(a)); // [4, 5, 1, 2, 3]
        System.out.println("Temp    : " + Arrays.toString(b)); // [4, 5, 1, 2, 3]
        System.out.println("Reversal: " + Arrays.toString(c)); // [4, 5, 1, 2, 3]
    }
}
