package a2z.m15_heaps.theory;

import java.util.Arrays;

/**
 * =====================================================================================
 * #375 Convert Min Heap to Max Heap
 * https://takeuforward.org/practice/dsa/convert-min-heap-to-max-heap
 * =====================================================================================
 *
 * PROBLEM
 *   Convert an array that is a min-heap into a valid max-heap (any valid one).
 *     [1, 3, 2, 7]  ->  [7, 3, 2, 1]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "The fact that it's a min-heap doesn't help much. Just build a max-heap
 * bottom-up from the array as if it were arbitrary: O(n)."
 * Brute alternative: sort descending (a sorted-descending array is always a valid max-heap):
 * O(n log n).
 * =====================================================================================
 */
public class P375_MinToMaxHeap {

    // =================================================================================
    // * APPROACH 1 — BRUTE: sort descending
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A descending array satisfies 'parent >= children' because parents come earlier, so
    // ?    sorting descending is a valid answer in O(n log n)."
    //
    // * DRY RUN (a = [1, 3, 2, 7], a valid min-heap)
    //   Sort ascending, then reverse:
    //    sorted    | [1, 2, 3, 7]
    //    reversed  | [7, 3, 2, 1]
    //   -> [7, 3, 2, 1], which is a valid max-heap.
    //   It works, and a descending array is always a valid max-heap — every parent
    //   precedes its children in index order, so it is at least as large as both.
    //   But it costs O(n log n) and produces a far stronger property than asked for:
    //   total order, where the heap only needs each parent to dominate its own children.
    //   The real conversion just runs siftDown for a max-heap from the last internal
    //   node backwards, O(n), and leaves the array in some arbitrary valid max-heap
    //   rather than a sorted one. Worth saying that a min-heap carries no useful head
    //   start here — the structure has to be rebuilt either way.
    //
    // * COMPLEXITY: Time O(n log n), Space O(1) (in place sort + reverse).
    // =================================================================================
    static void convertBySort(int[] a) {
        Arrays.sort(a);
        for (int l = 0, r = a.length - 1; l < r; l++, r--) { int t = a[l]; a[l] = a[r]; a[r] = t; }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: bottom-up max-heapify
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I ignore the min-heap order and run Floyd's build-heap with max comparisons: for
    // ?    each internal node from n/2 - 1 down to 0, sift it down toward the larger child.
    // ?    O(n) time, O(1) space."
    //
    // * DRY RUN ([1, 3, 2, 7])
    //   i=1 (3): child 7 larger -> swap -> [1, 7, 2, 3]
    //   i=0 (1): children 7, 2 -> swap with 7 -> [7, 1, 2, 3] ; index 1: child 3 > 1 -> [7, 3, 2, 1]
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static void convert(int[] a) {
        int n = a.length;
        for (int i = n / 2 - 1; i >= 0; i--) {
            int cur = i;
            while (true) {
                int largest = cur, l = 2 * cur + 1, r = 2 * cur + 2;
                if (l < n && a[l] > a[largest]) largest = l;
                if (r < n && a[r] > a[largest]) largest = r;
                if (largest == cur) break;
                int t = a[cur]; a[cur] = a[largest]; a[largest] = t;
                cur = largest;
            }
        }
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 2, 7}, b = {1, 3, 2, 7};
        convertBySort(a);
        convert(b);
        System.out.println(Arrays.toString(a) + " " + Arrays.toString(b));   // [7,3,2,1] [7,3,2,1]
    }
}
