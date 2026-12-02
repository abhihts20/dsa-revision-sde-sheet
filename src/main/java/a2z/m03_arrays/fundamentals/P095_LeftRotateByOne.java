package a2z.m03_arrays.fundamentals;

import java.util.Arrays;

/**
 * =====================================================================================
 * #95 Left Rotate Array by One
 * https://takeuforward.org/practice/dsa/left-rotate-array-by-one
 * =====================================================================================
 *
 * PROBLEM
 *   Rotate the array left by one position in place: the first element moves to the end.
 *     Input : [4, 8, 15, 16]
 *     Output: [8, 15, 16, 4]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "In place?" "Empty array?"
 * 2. Progression: "Copy into a shifted temp array: O(n) space. Optimal: save just the
 *    first element, shift everything left by one, put it at the end: O(1) space."
 * 3. KEY INSIGHT: "Only ONE element gets overwritten before it's moved (nums[0]), so
 *    only one element needs saving."
 * 4. Approaches at a glance:
 *    | Approach         | Time | Space |
 *    |------------------|------|-------|
 *    | Temp array       | O(n) | O(n)  |
 *    | Save first, shift| O(n) | O(1)  |
 * =====================================================================================
 */
public class P095_LeftRotateByOne {

    // =================================================================================
    // * APPROACH 1 — BRUTE: build the rotated array in a temp copy
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I can create a temp array where temp[i-1] = nums[i] for i >= 1 and the last
    // ?    slot gets nums[0], then copy it back. Simple, but O(n) extra space."
    //
    // * DRY RUN: temp = [8, 15, 16, _] then temp[3] = 4 -> [8, 15, 16, 4]
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static void rotateTemp(int[] nums) {
        int n = nums.length;
        if (n == 0) return;
        int[] temp = new int[n];
        for (int i = 1; i < n; i++) temp[i - 1] = nums[i];   // shift everyone left
        temp[n - 1] = nums[0];                               // first goes to the end
        System.arraycopy(temp, 0, nums, 0, n);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: save the first element, shift, place it at the end
    // =================================================================================
    // ? INTUITION
    // ?   Shifting left overwrites nums[0] first. Every other value is copied before it
    // ?   is overwritten. So only nums[0] needs saving.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I store nums[0] in a variable, then for i from 1 to n-1 copy nums[i] into
    // ?    nums[i-1]. That shifts everything left by one. Finally I put the saved value
    // ?    in the last position. O(n) time, O(1) extra space."
    //
    // * DRY RUN  ([4, 8, 15, 16])
    //   first = 4
    //   i=1: [8, 8, 15, 16]
    //   i=2: [8, 15, 15, 16]
    //   i=3: [8, 15, 16, 16]
    //   end: [8, 15, 16, 4]
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // ! EDGE CASES: n = 0 or 1 -> unchanged.
    // =================================================================================
    static void rotate(int[] nums) {
        int n = nums.length;
        if (n == 0) return;
        int first = nums[0];                        // the only value that would be lost
        for (int i = 1; i < n; i++) {
            nums[i - 1] = nums[i];                  // shift left by one
        }
        nums[n - 1] = first;                        // wrap the first element to the end
    }

    public static void main(String[] args) {
        int[] a = {4, 8, 15, 16}, b = {4, 8, 15, 16};
        rotateTemp(a);
        rotate(b);
        System.out.println("Temp   : " + Arrays.toString(a)); // [8, 15, 16, 4]
        System.out.println("Optimal: " + Arrays.toString(b)); // [8, 15, 16, 4]
    }
}
