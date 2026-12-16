package a2z.m15_heaps.theory;

import java.util.Arrays;

/**
 * =====================================================================================
 * #370 Heapify Algorithm
 * https://takeuforward.org/practice/dsa/heapify-algorithm
 * =====================================================================================
 *
 * PROBLEM
 *   nums is a min-heap. Set nums[ind] = val and restore the heap property in place.
 *     nums = [2, 5, 8, 9, 10], ind = 0, val = 11  ->  [5, 9, 8, 11, 10]
 *
 * -------------------------------------------------------------------------------------
 * HEAP BASICS TO SAY IN AN INTERVIEW (applies to #370-#377)
 * -------------------------------------------------------------------------------------
 *   - A binary heap is a COMPLETE binary tree stored in an array:
 *       parent(i) = (i-1)/2, left(i) = 2i+1, right(i) = 2i+2.
 *   - Min-heap property: every node <= its children, so the minimum is at index 0.
 *   - Height is log n, so operations that walk one path are O(log n).
 *   - Two primitives:
 *       siftUp  : the value got SMALLER -> swap with the parent while smaller than it.
 *       siftDown: the value got BIGGER  -> swap with the SMALLER child while bigger.
 *
 * KEY INSIGHT: "Changing one key can only break the property in ONE direction. If the new
 * value is smaller than the old one, it may violate the parent relation, so sift up;
 * if larger, it may violate the children relation, so sift down."
 * Complexity: O(log n) time, O(1) space (iterative).
 * =====================================================================================
 */
public class P370_HeapifyAlgorithm {

    // =================================================================================
    // * APPROACH 1 — BRUTE: change the value, then rebuild the whole heap
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The simplest correct fix is to rebuild the heap from scratch with bottom-up
    // ?    heapify, which is O(n). It works, but only one position changed, so a single
    // ?    O(log n) sift is enough."
    //
    // * DRY RUN (nums = [2, 5, 8, 9, 10], setting index 0 to 11)
    //   The value is written, then the WHOLE array is re-heapified from the last
    //   internal node upward.
    //    after the write | [11, 5, 8, 9, 10]
    //    siftDown(1)     | 5 vs children 9 and 10 -> already fine, no change
    //    siftDown(0)     | 11 vs children 5 and 8 -> 5 is smallest, swap;
    //                    |   11 now at index 1 vs child 9 -> swap
    //                    |   -> [5, 9, 8, 11, 10]
    //   -> [5, 9, 8, 11, 10], a valid min-heap.
    //   Correct, but it rebuilds everything when only ONE value changed. A single value
    //   change can only violate the heap in one direction: if it grew, sift it down; if
    //   it shrank, sift it up. That is O(log n) against this O(n), and it is the whole
    //   content of the "heapify at an index" operation.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static void heapifyRebuild(int[] nums, int ind, int val) {
        nums[ind] = val;
        for (int i = nums.length / 2 - 1; i >= 0; i--) siftDown(nums, i, nums.length);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sift up or down from the changed index only
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I store the new value. If it's smaller than before, only the path to the root can
    // ?    be broken, so I sift up: swap with the parent while the parent is larger. If it's
    // ?    larger, only the subtree below can be broken, so I sift down: swap with the smaller
    // ?    child while that child is smaller. Either way it's one path: O(log n)."
    //
    // * DRY RUN ([2, 5, 8, 9, 10], ind 0, val 11 -> bigger than 2 -> sift down)
    //   [11, 5, 8, 9, 10] : children 5, 8 -> smaller 5 < 11 -> swap -> [5, 11, 8, 9, 10]
    //   index 1: children 9, 10 -> 9 < 11 -> swap -> [5, 9, 8, 11, 10]
    //   index 3: no children -> stop
    //
    // * COMPLEXITY: Time O(log n), Space O(1).
    // =================================================================================
    static void heapify(int[] nums, int ind, int val) {
        int old = nums[ind];
        nums[ind] = val;
        if (val < old) siftUp(nums, ind);
        else siftDown(nums, ind, nums.length);
    }

    static void siftUp(int[] a, int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (a[p] <= a[i]) break;                 // heap order restored
            swap(a, p, i);
            i = p;
        }
    }

    static void siftDown(int[] a, int i, int n) {
        while (true) {
            int smallest = i, l = 2 * i + 1, r = 2 * i + 2;
            if (l < n && a[l] < a[smallest]) smallest = l;
            if (r < n && a[r] < a[smallest]) smallest = r;
            if (smallest == i) break;                // both children are >= a[i]
            swap(a, i, smallest);
            i = smallest;
        }
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    public static void main(String[] args) {
        int[] a = {2, 5, 8, 9, 10}, b = {2, 5, 8, 9, 10}, c = {2, 5, 8, 9, 10};
        heapifyRebuild(a, 0, 11);
        heapify(b, 0, 11);
        heapify(c, 4, 1);                            // decrease -> sift up
        System.out.println(Arrays.toString(a) + " " + Arrays.toString(b) + " " + Arrays.toString(c));
    }
}
