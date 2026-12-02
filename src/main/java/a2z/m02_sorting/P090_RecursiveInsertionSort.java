package a2z.m02_sorting;

import java.util.Arrays;

/**
 * =====================================================================================
 * #90 Recursive Insertion Sort
 * https://takeuforward.org/practice/dsa/recursive-insertion-sort
 * =====================================================================================
 *
 * PROBLEM
 *   Implement insertion sort using recursion only (no loops).
 *     Input : [10, -1, 5]
 *     Output: [-1, 5, 10]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. The recursive idea:
 *    "To sort the first n elements: trust recursion to sort the first n-1, then insert
 *     the n-th element into that sorted prefix. Insertion itself is a recursive
 *     'swap left while the left neighbour is bigger'."
 *
 * 2. Approaches at a glance:
 *    | Approach                                | Time   | Stack |
 *    |-----------------------------------------|--------|-------|
 *    | Forward recursion over i + recursive insert | O(n^2) | O(n) |
 *    | Sort first n-1, then insert last         | O(n^2) | O(n)  |
 * =====================================================================================
 */
public class P090_RecursiveInsertionSort {

    // =================================================================================
    // * APPROACH 1 — Forward recursion over i, recursive insert
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "insertionSort(i) assumes nums[0..i-1] is sorted. It inserts nums[i] into place
    // ?    and then calls insertionSort(i+1). The base case is i == n. The insert helper
    // ?    is also recursive: insert(j) swaps nums[j] with nums[j-1] if the left one is
    // ?    bigger, then calls insert(j-1). It stops at index 0 or when the left neighbour
    // ?    is not bigger. Same O(n^2) worst and O(n) best as iterative insertion sort, but
    // ?    O(n) recursion depth."
    //
    // * DRY RUN  ([10, -1, 5])
    //   i=1: insert(1): 10 > -1 swap -> [-1,10,5]; insert(0) stops
    //   i=2: insert(2): 10 > 5 swap -> [-1,5,10]; insert(1): -1 <= 5 stop
    //   i=3: base case
    //
    // * COMPLEXITY: Time O(n^2) worst / O(n) best, Space O(n) stack.
    // =================================================================================
    static void insertionSort(int[] nums, int i) {
        if (i >= nums.length) return;               // every element inserted
        insert(nums, i);                            // place nums[i] into sorted prefix
        insertionSort(nums, i + 1);                 // continue with the next element
    }

    private static void insert(int[] nums, int j) {
        if (j == 0 || nums[j - 1] <= nums[j]) return;           // correct position reached
        int t = nums[j - 1];                                    // move one step left
        nums[j - 1] = nums[j];
        nums[j] = t;
        insert(nums, j - 1);
    }

    // =================================================================================
    // * APPROACH 2 — "Sort the first n-1, then insert the last" (classic formulation)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Alternatively, sort(n) first calls sort(n-1), trusting it to sort the first n-1
    // ?    elements, and then inserts element n-1 into that sorted prefix. This is the
    // ?    textbook recursive formulation and mirrors the induction proof of correctness."
    //
    // * DRY RUN: sort(3) -> sort(2) -> sort(1) base; insert(1): [-1,10,5]; insert(2): [-1,5,10]
    // * COMPLEXITY: Time O(n^2), Space O(n) stack.
    // =================================================================================
    static void insertionSortPrefix(int[] nums, int n) {
        if (n <= 1) return;
        insertionSortPrefix(nums, n - 1);           // first n-1 elements now sorted
        insert(nums, n - 1);                        // insert the n-th element
    }

    public static void main(String[] args) {
        int[] a = {10, -1, 5}, b = {10, -1, 5, 3};
        insertionSort(a, 1);
        insertionSortPrefix(b, b.length);
        System.out.println("Forward: " + Arrays.toString(a)); // [-1, 5, 10]
        System.out.println("Prefix : " + Arrays.toString(b)); // [-1, 3, 5, 10]
    }
}
