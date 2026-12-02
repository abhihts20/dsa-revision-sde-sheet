package a2z.m15_heaps.theory;

import java.util.Arrays;

/**
 * =====================================================================================
 * #372 Implement Min Heap
 * https://takeuforward.org/practice/dsa/implement-min-heap
 * =====================================================================================
 *
 * PROBLEM
 *   Min-heap with initializeHeap, insert(x), getMin, extractMin, heapSize, isEmpty,
 *   changeKey(ind, val).
 *     insert 5, 2, 8 ; getMin -> 2 ; extractMin ; getMin -> 5 ; heapSize -> 2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * Operations and costs (say them):
 *   insert     : append at the end, sift up                      O(log n)
 *   getMin     : a[0]                                            O(1)
 *   extractMin : move the last element to index 0, shrink, sift down  O(log n)
 *   changeKey  : set, then sift up or down (#370)                O(log n)
 * A naive "unsorted list" alternative makes getMin O(n); a sorted list makes insert O(n).
 * The heap balances both at O(log n).
 * =====================================================================================
 */
public class P372_MinHeap {

    // =================================================================================
    // * APPROACH 1 — Naive: unsorted dynamic array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Without a heap, I could keep an unsorted list: insert is O(1) but getMin and
    // ?    extractMin scan everything, O(n). The heap gets all of these to O(log n) or better."
    // =================================================================================
    static class NaiveMinPQ {
        private final java.util.List<Integer> list = new java.util.ArrayList<>();
        void insert(int x) { list.add(x); }
        int getMin() { return java.util.Collections.min(list); }
        void extractMin() { list.remove(Integer.valueOf(getMin())); }
        int heapSize() { return list.size(); }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: array-based binary min-heap
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I store the heap in an array with a size counter. insert puts the element at the
    // ?    end, the next free leaf, and sifts it up while it's smaller than its parent. getMin
    // ?    returns index 0. extractMin replaces the root with the last element, shrinks the
    // ?    size, and sifts the new root down, swapping with the smaller child. changeKey sets
    // ?    the value and sifts in the right direction. Every structural operation walks one
    // ?    root-leaf path: O(log n)."
    //
    // * DRY RUN
    //   insert 5 -> [5] ; insert 2 -> [5,2] -> sift up -> [2,5] ; insert 8 -> [2,5,8]
    //   getMin -> 2 ; extractMin: move 8 to root -> [8,5] -> sift down -> [5,8]
    //   getMin -> 5 ; heapSize -> 2
    // =================================================================================
    static class MinHeap {
        private int[] a = new int[4];
        private int size = 0;

        void initializeHeap() { size = 0; }

        void insert(int x) {
            if (size == a.length) a = Arrays.copyOf(a, size * 2);   // grow
            a[size] = x;
            P370_HeapifyAlgorithm.siftUp(a, size);   // restore order upward
            size++;
        }

        int getMin() { return a[0]; }

        void extractMin() {
            a[0] = a[--size];                        // last element to the root
            P370_HeapifyAlgorithm.siftDown(a, 0, size);
        }

        int heapSize() { return size; }

        boolean isEmpty() { return size == 0; }

        void changeKey(int ind, int val) {
            int old = a[ind];
            a[ind] = val;
            if (val < old) P370_HeapifyAlgorithm.siftUp(a, ind);
            else P370_HeapifyAlgorithm.siftDown(a, ind, size);
        }
    }

    public static void main(String[] args) {
        NaiveMinPQ n = new NaiveMinPQ();
        n.insert(5); n.insert(2); n.insert(8);
        System.out.print(n.getMin() + " ");
        n.extractMin();
        System.out.println(n.getMin() + " " + n.heapSize());   // 2 5 2

        MinHeap h = new MinHeap();
        h.initializeHeap();
        h.insert(5); h.insert(2); h.insert(8);
        System.out.print(h.getMin() + " ");
        h.extractMin();
        System.out.println(h.getMin() + " " + h.heapSize());   // 2 5 2
        h.changeKey(1, 1);
        System.out.println("after changeKey -> min " + h.getMin());   // 1
    }
}
