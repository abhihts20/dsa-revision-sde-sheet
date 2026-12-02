package a2z.m01_beginner.basicarrays;

import java.util.Arrays;

/**
 * =====================================================================================
 * #60 Reverse an array
 * https://takeuforward.org/practice/dsa/reverse-an-array
 * =====================================================================================
 *
 * PROBLEM
 *   Reverse the array in place.
 *     Input : [9, 4, 6, 1]  ->  Output: [1, 6, 4, 9]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Copy into a temp array backwards: O(n) space. Two pointers swapping
 *    from both ends: O(1) space."
 * 2. KEY INSIGHT: "Element i and element n-1-i swap places. Swap pairs from the outside
 *    in, stopping at the middle."
 * 3. Pattern recognition: the two-pointer reverse is a building block for Rotate Array
 *    (#96), Next Permutation (#116), Reverse Words (#498), palindrome checks.
 * 4. Approaches at a glance:
 *    | Approach      | Time | Space |
 *    |---------------|------|-------|
 *    | Temp array    | O(n) | O(n)  |
 *    | Two pointers  | O(n) | O(1)  |
 * =====================================================================================
 */
public class P060_ReverseArray {

    // =================================================================================
    // * APPROACH 1 — BRUTE: temp array filled backwards
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I create a temp array where temp[i] = arr[n-1-i], then copy it back. O(n) time
    // ?    and O(n) extra space."
    // * DRY RUN: temp = [1, 6, 4, 9] -> copy back
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static void reverseWithTemp(int[] arr) {
        int n = arr.length;
        int[] temp = new int[n];
        for (int i = 0; i < n; i++) {
            temp[i] = arr[n - 1 - i];               // mirrored index
        }
        System.arraycopy(temp, 0, arr, 0, n);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: two pointers swapping inward
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I put one pointer at the start and one at the end, swap their values, and move
    // ?    both inward until they meet. Each swap fixes two positions, so n/2 swaps: O(n)
    // ?    time, O(1) space."
    //
    // * DRY RUN ([9, 4, 6, 1])
    //   l=0, r=3: swap 9,1 -> [1, 4, 6, 9]
    //   l=1, r=2: swap 4,6 -> [1, 6, 4, 9]
    //   l=2, r=1: stop
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static void reverseTwoPointers(int[] arr) {
        int l = 0, r = arr.length - 1;
        while (l < r) {
            int t = arr[l];                         // swap via temp variable
            arr[l] = arr[r];
            arr[r] = t;
            l++;                                    // move both pointers inward
            r--;
        }
    }

    public static void main(String[] args) {
        int[] a = {9, 4, 6, 1}, b = {9, 4, 6, 1};
        reverseWithTemp(a);
        reverseTwoPointers(b);
        System.out.println("Temp        : " + Arrays.toString(a)); // [1, 6, 4, 9]
        System.out.println("Two pointers: " + Arrays.toString(b)); // [1, 6, 4, 9]
    }
}
