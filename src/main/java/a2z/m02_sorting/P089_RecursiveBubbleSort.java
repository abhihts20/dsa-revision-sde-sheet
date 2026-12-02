package a2z.m02_sorting;

import java.util.Arrays;

/**
 * =====================================================================================
 * #89 Recursive Bubble Sort
 * https://takeuforward.org/practice/dsa/recursive-bubble-sort
 * =====================================================================================
 *
 * PROBLEM
 *   Implement bubble sort using recursion.
 *     Input : [4, 3, 9, 0]
 *     Output: [0, 3, 4, 9]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. The recursive idea:
 *    "One bubbling pass places the largest element at the end. What remains, the first
 *     n-1 elements, is the SAME problem on a smaller size, so recurse on n-1."
 *
 * 2. Recursion structure:
 *    - Base case: n <= 1 -> already sorted.
 *    - Work: one pass over [0..n-1].
 *    - Recursive call: bubbleSort(n-1).
 *
 * 3. Complexity is the same as iterative bubble sort, but uses O(n) stack.
 *
 * 4. Approaches at a glance:
 *    | Approach                           | Time   | Stack |
 *    |------------------------------------|--------|-------|
 *    | Recursion replaces the outer loop  | O(n^2) | O(n)  |
 *    | Both loops as recursion            | O(n^2) | O(n)  |
 * =====================================================================================
 */
public class P089_RecursiveBubbleSort {

    // =================================================================================
    // * APPROACH 1 — Recursion replaces the OUTER loop (with early exit)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "My function sorts the first n elements. If n is 1 or less, it's sorted, so I
    // ?    return. Otherwise I do one bubbling pass over indices 0..n-2, swapping out-of-
    // ?    order neighbours, which moves the largest of those n elements to index n-1.
    // ?    If that pass made no swaps, the prefix is already sorted and I can stop early.
    // ?    Otherwise I call the function on n-1. Time is O(n^2) worst, O(n) best, and the
    // ?    recursion uses O(n) stack."
    //
    // * DRY RUN  ([4, 3, 9, 0])
    //   n=4: pass -> [3,4,9,0] -> [3,4,9,0] -> [3,4,0,9]   (9 fixed)
    //   n=3: pass -> [3,4,0,9] -> [3,0,4,9]                (4 fixed)
    //   n=2: pass -> [0,3,4,9]                             (3 fixed)
    //   n=1: base case
    //
    // * COMPLEXITY: Time O(n^2) worst / O(n) best, Space O(n) stack.
    // =================================================================================
    static void bubbleSort(int[] nums, int n) {
        if (n <= 1) return;                         // base case: nothing to sort
        boolean swapped = false;
        for (int j = 0; j < n - 1; j++) {           // one pass bubbles max to index n-1
            if (nums[j] > nums[j + 1]) {
                int t = nums[j];
                nums[j] = nums[j + 1];
                nums[j + 1] = t;
                swapped = true;
            }
        }
        if (!swapped) return;                       // prefix already sorted
        bubbleSort(nums, n - 1);                    // largest is fixed -> solve smaller problem
    }

    // =================================================================================
    // * APPROACH 2 — Fully recursive (inner loop is ALSO recursion)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If loops aren't allowed at all, the pass itself can be recursive: bubblePass(j)
    // ?    compares j and j+1, swaps if needed, and calls bubblePass(j+1) until j reaches
    // ?    n-1. The outer recursion then calls itself with n-1. Same O(n^2) time."
    //
    // * COMPLEXITY: Time O(n^2), Space O(n) stack.
    // =================================================================================
    static void bubbleSortPure(int[] nums, int n) {
        if (n <= 1) return;
        bubblePass(nums, 0, n);                     // recursive "inner loop"
        bubbleSortPure(nums, n - 1);                // recursive "outer loop"
    }

    private static void bubblePass(int[] nums, int j, int n) {
        if (j >= n - 1) return;                     // pass finished
        if (nums[j] > nums[j + 1]) {
            int t = nums[j];
            nums[j] = nums[j + 1];
            nums[j + 1] = t;
        }
        bubblePass(nums, j + 1, n);
    }

    public static void main(String[] args) {
        int[] a = {4, 3, 9, 0}, b = {4, 3, 9, 0};
        bubbleSort(a, a.length);
        bubbleSortPure(b, b.length);
        System.out.println("Outer recursion: " + Arrays.toString(a)); // [0, 3, 4, 9]
        System.out.println("Pure recursion : " + Arrays.toString(b)); // [0, 3, 4, 9]
    }
}
