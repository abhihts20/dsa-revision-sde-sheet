package a2z.m15_heaps.theory;

import java.util.Arrays;

/**
 * =====================================================================================
 * #376 Heap Sort
 * https://takeuforward.org/practice/dsa/heap-sort
 * =====================================================================================
 *
 * PROBLEM
 *   Sort in place in non-decreasing order using heap sort.
 *     [12, 3, 9, 1, 5]  ->  [1, 3, 5, 9, 12]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Two phases (say them):
 *    (a) Build a MAX-heap in place, O(n).
 *    (b) Repeat: swap the root (current max) with the last element of the heap region,
 *        shrink the heap by one, and sift the new root down. The sorted part grows from the
 *        back. O(n log n).
 * 2. Properties: O(n log n) in ALL cases, O(1) extra space, NOT stable.
 * 3. Contrast: a min-heap + extracting into a new array is easier but uses O(n) space.
 * =====================================================================================
 */
public class P376_HeapSort {

    // =================================================================================
    // * APPROACH 1 — PriorityQueue (min-heap) extraction, O(n) extra space
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Put everything in a min-heap and repeatedly extract the minimum into the array.
    // ?    O(n log n), but it needs O(n) extra space."
    //
    // * DRY RUN (a = [12, 3, 9, 1, 5])
    //   Everything is pushed into a java.util.PriorityQueue, then polled back out in
    //   order.
    //    phase | detail
    //    push  | 12, 3, 9, 1, 5 added one at a time, O(log n) each
    //    poll  | 1, then 3, 5, 9, 12 — each poll is the current minimum
    //    write | a becomes [1, 3, 5, 9, 12]
    //   -> [1, 3, 5, 9, 12].
    //   This is O(n log n) time like real heap sort, but it allocates an entire second
    //   structure — O(n) extra space, plus boxing every int into an Integer.
    //   Genuine heap sort does the same work IN PLACE: build a max-heap over the array,
    //   then repeatedly swap the root to the end and shrink the heap by one, so the
    //   sorted tail grows from the right with no extra allocation. That O(1) space is
    //   the entire reason heap sort exists as an algorithm rather than a library call.
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static void heapSortPQ(int[] a) {
        java.util.PriorityQueue<Integer> pq = new java.util.PriorityQueue<>();
        for (int x : a) pq.add(x);
        for (int i = 0; i < a.length; i++) a[i] = pq.poll();
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: in-place heap sort with a max-heap
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First I turn the array into a max-heap bottom-up in O(n). Now the largest element is
    // ?    at index 0. I swap it with the last element, which is its final sorted position,
    // ?    and consider the heap one element shorter. The new root may violate the heap, so I
    // ?    sift it down within the shorter heap. Repeating n-1 times sorts the array. Each
    // ?    sift is O(log n), so O(n log n) total, and it's in place."
    //
    // * DRY RUN ([12, 3, 9, 1, 5])
    //   build max-heap -> [12, 5, 9, 1, 3]
    //   swap 12 <-> 3 -> [3,5,9,1 | 12] -> sift -> [9,5,3,1 | 12]
    //   swap 9 <-> 1  -> [1,5,3 | 9,12] -> sift -> [5,1,3 | 9,12]
    //   swap 5 <-> 3  -> [3,1 | 5,9,12] -> sift -> [3,1 | ...]
    //   swap 3 <-> 1  -> [1 | 3,5,9,12]           -> [1, 3, 5, 9, 12]
    //
    // * COMPLEXITY: Time O(n log n), Space O(1).
    // =================================================================================
    static void heapSort(int[] a) {
        int n = a.length;
        for (int i = n / 2 - 1; i >= 0; i--) siftDownMax(a, i, n);   // phase 1: max-heap
        for (int end = n - 1; end > 0; end--) {
            int t = a[0]; a[0] = a[end]; a[end] = t;   // max goes to its final place
            siftDownMax(a, 0, end);                    // restore heap on [0, end)
        }
    }

    private static void siftDownMax(int[] a, int i, int n) {
        while (true) {
            int largest = i, l = 2 * i + 1, r = 2 * i + 2;
            if (l < n && a[l] > a[largest]) largest = l;
            if (r < n && a[r] > a[largest]) largest = r;
            if (largest == i) return;
            int t = a[i]; a[i] = a[largest]; a[largest] = t;
            i = largest;
        }
    }

    public static void main(String[] args) {
        int[] a = {12, 3, 9, 1, 5}, b = {12, 3, 9, 1, 5};
        heapSortPQ(a);
        heapSort(b);
        System.out.println(Arrays.toString(a) + " " + Arrays.toString(b));
    }
}
