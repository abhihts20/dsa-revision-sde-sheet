package a2z.m03_arrays.fundamentals;

import java.util.Arrays;

/**
 * =====================================================================================
 * #92 Largest Element
 * https://takeuforward.org/practice/dsa/largest-element
 * =====================================================================================
 *
 * PROBLEM
 *   Return the largest value in the array.
 *     Input : [12, 45, 3, 45, 8]
 *     Output: 45
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "Can the array be empty?" "Can all values be negative?"
 *    (Yes, which is why max must start at nums[0], not 0.)
 *
 * 2. Progression: "Sorting gives it in O(n log n), but I only need one value, so a
 *    single pass with a running maximum is O(n), which is optimal since every element
 *    must be seen."
 *
 * 3. Approaches at a glance:
 *    | Approach       | Time       | Space |
 *    |----------------|------------|-------|
 *    | Sort, take last| O(n log n) | O(n)* |  (*copy; O(1) if mutation allowed)
 *    | Running max    | O(n)       | O(1)  |
 * =====================================================================================
 */
public class P092_LargestElement {

    // =================================================================================
    // * APPROACH 1 — BRUTE: sort and take the last element
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The simplest idea: sort ascending, and the largest is at the last index. That
    // ?    costs O(n log n) and sorts everything when I only need one value, so it does
    // ?    far more work than necessary."
    //
    // * DRY RUN: sorted [3, 8, 12, 45, 45] -> last = 45
    // * COMPLEXITY: Time O(n log n), Space O(n) for the copy (we don't mutate input).
    // =================================================================================
    static int largestBySort(int[] nums) {
        int[] c = nums.clone();                     // avoid changing caller's array
        Arrays.sort(c);
        return c[c.length - 1];                     // max sits at the end after sorting
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: one pass with a running maximum
    // =================================================================================
    // ? INTUITION
    // ?   Keep the "largest so far". Each new element either beats it (replace) or not.
    // ?   After the last element, "largest so far" is the largest overall.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I'll keep a variable max initialised to the first element. Not zero, because
    // ?    the array might be all negative. Then I walk through the rest, and whenever an
    // ?    element is bigger than max, I update max. One pass: O(n) time, O(1) space, and
    // ?    it's optimal because I must look at every element at least once."
    //
    // * DRY RUN  ([12, 45, 3, 45, 8])
    //   i | nums[i] | max
    //   0 |   12    | 12  (init)
    //   1 |   45    | 45
    //   2 |    3    | 45
    //   3 |   45    | 45  (not strictly bigger)
    //   4 |    8    | 45
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // ! EDGE CASES: single element -> itself; all negative [-5, -2] -> -2.
    // =================================================================================
    static int largest(int[] nums) {
        int max = nums[0];                          // NOT 0: values may all be negative
        for (int i = 1; i < nums.length; i++) {
            if (nums[i] > max) {
                max = nums[i];                      // found a new maximum
            }
        }
        return max;
    }

    public static void main(String[] args) {
        int[] a = {12, 45, 3, 45, 8};
        System.out.println("Sort       : " + largestBySort(a));               // 45
        System.out.println("Running max: " + largest(a));                     // 45
        System.out.println("Negatives  : " + largest(new int[]{-5, -2, -9})); // -2
    }
}
