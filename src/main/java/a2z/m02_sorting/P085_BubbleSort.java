package a2z.m02_sorting;

import java.util.Arrays;

/**
 * =====================================================================================
 * #85 Bubble Sort
 * https://takeuforward.org/practice/dsa/bubble-sort
 * =====================================================================================
 *
 * PROBLEM
 *   Sort nums with bubble sort (repeatedly swap adjacent out-of-order pairs).
 *     Input : [5, 1, 4, 2]
 *     Output: [1, 2, 4, 5]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. One-line definition:
 *    "Walk through the array swapping adjacent pairs that are out of order. Each pass
 *     'bubbles' the largest remaining element to the end."
 *
 * 2. Properties:
 *    - Time: O(n^2) worst/average; O(n) best WITH the early-exit optimisation.
 *    - Space: O(1). Stable: YES (only adjacent, strictly-greater pairs are swapped).
 *    - Adaptive (with the flag): sorted input finishes after one pass.
 *
 * 3. Invariant: "After pass k, the last k positions hold the k largest elements,
 *    in final order."
 *
 * 4. Approaches at a glance:
 *    | Approach                | Best   | Worst  | Space |
 *    |-------------------------|--------|--------|-------|
 *    | Plain bubble sort       | O(n^2) | O(n^2) | O(1)  |
 *    | With "swapped" flag     | O(n)   | O(n^2) | O(1)  |
 * =====================================================================================
 */
public class P085_BubbleSort {

    // =================================================================================
    // * APPROACH 1 — Plain bubble sort
    // =================================================================================
    // ? INTUITION
    // ?   Comparing neighbours left to right carries the largest element along with it
    // ?   until it reaches the end, like a bubble rising. After that pass, the last slot
    // ?   is final, so the next pass can stop one index earlier.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Bubble sort makes passes over the array. In each pass I compare every pair of
    // ?    neighbours and swap them if the left one is bigger. By the end of the first
    // ?    pass the maximum has bubbled to the last index. The next pass handles one fewer
    // ?    element, and so on. That's (n-1) + (n-2) + ... comparisons, so O(n^2), O(1)
    // ?    space, and it's stable because I only swap when the left is strictly greater."
    //
    // * DRY RUN  ([5, 1, 4, 2])
    //   Pass i=3 (compare up to j=2):
    //     j=0: 5>1 swap -> [1,5,4,2]
    //     j=1: 5>4 swap -> [1,4,5,2]
    //     j=2: 5>2 swap -> [1,4,2,5]     5 is final
    //   Pass i=2:
    //     j=0: 1<4 ok ; j=1: 4>2 swap -> [1,2,4,5]   4 is final
    //   Pass i=1:
    //     j=0: 1<2 ok                    -> [1,2,4,5]
    //
    // * COMPLEXITY: Time O(n^2) always, Space O(1).
    // =================================================================================
    static void bubbleSort(int[] nums) {
        int n = nums.length;
        for (int i = n - 1; i >= 1; i--) {          // nums[i+1..n-1] already final
            for (int j = 0; j < i; j++) {           // compare neighbours within unsorted part
                if (nums[j] > nums[j + 1]) {        // strictly greater -> keeps stability
                    int t = nums[j];
                    nums[j] = nums[j + 1];
                    nums[j + 1] = t;
                }
            }
        }
    }

    // =================================================================================
    // * APPROACH 2 — Optimised: stop when a pass makes no swaps
    // =================================================================================
    // ? INTUITION
    // ?   If an entire pass performs zero swaps, every adjacent pair is in order, and
    // ?   that means the whole array is sorted. Stop immediately.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I add a flag that records whether any swap happened during a pass. If a pass
    // ?    completes without swapping, every adjacent pair is in order, so the array is
    // ?    sorted and I can break. Worst case is still O(n^2), but on already-sorted input
    // ?    it's one pass, O(n). That's the version to quote for 'best case O(n)'."
    //
    // * DRY RUN  ([1, 2, 3, 4])
    //   Pass 1: no swaps -> break. Total n-1 comparisons -> O(n).
    //
    // * COMPLEXITY: Best O(n), Average/Worst O(n^2), Space O(1).
    // =================================================================================
    static void bubbleSortOptimised(int[] nums) {
        int n = nums.length;
        for (int i = n - 1; i >= 1; i--) {
            boolean swapped = false;                // did this pass change anything?
            for (int j = 0; j < i; j++) {
                if (nums[j] > nums[j + 1]) {
                    int t = nums[j];
                    nums[j] = nums[j + 1];
                    nums[j + 1] = t;
                    swapped = true;
                }
            }
            if (!swapped) break;                    // no swaps -> already sorted
        }
    }

    public static void main(String[] args) {
        int[] a = {5, 1, 4, 2}, b = {5, 1, 4, 2}, c = {1, 2, 3, 4};
        bubbleSort(a);
        bubbleSortOptimised(b);
        bubbleSortOptimised(c);
        System.out.println("Plain    : " + Arrays.toString(a)); // [1, 2, 4, 5]
        System.out.println("Optimised: " + Arrays.toString(b)); // [1, 2, 4, 5]
        System.out.println("Sorted in: " + Arrays.toString(c)); // [1, 2, 3, 4] (1 pass)
    }
}
