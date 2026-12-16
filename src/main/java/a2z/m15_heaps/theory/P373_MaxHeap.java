package a2z.m15_heaps.theory;

import java.util.Arrays;

/**
 * =====================================================================================
 * #373 Implement Max Heap
 * https://takeuforward.org/practice/dsa/implement-max-heap
 * =====================================================================================
 *
 * PROBLEM
 *   Max-heap with initializeHeap, insert, getMax, extractMax, heapSize, isEmpty, changeKey.
 *     insert 5, 2, 8 ; getMax -> 8 ; extractMax ; getMax -> 5
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Identical to the min-heap with every comparison flipped: parents are >= children, sift up
 *  while the child is BIGGER than the parent, sift down toward the LARGER child."
 * Alternative trick: store negated values in a min-heap.
 * Costs: insert/extract/changeKey O(log n), getMax O(1).
 * =====================================================================================
 */
public class P373_MaxHeap {

    // =================================================================================
    // * APPROACH 1 — Min-heap of negated values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A quick trick is to reuse a min-heap and insert -x. The smallest negated value is
    // ?    the largest original value. Works, but it's a hack (and -Integer.MIN_VALUE
    // ?    overflows), so a proper max-heap is cleaner."
    //
    // * DRY RUN (insert 5, insert 2, insert 8, then getMax, extractMax, getMax)
    //   Every value is negated on the way in and negated back on the way out, so the
    //   min-heap's smallest stored value is the largest original one.
    //    operation     | stored in the min-heap | min | reported
    //    insert(5)     | {-5}                   | -5  |
    //    insert(2)     | {-5, -2}               | -5  |
    //    insert(8)     | {-8, -5, -2}           | -8  |
    //    getMax()      |                        | -8  | -(-8) = 8
    //    extractMax()  | {-5, -2}               | -5  |
    //    getMax()      |                        | -5  | 5
    //   -> 8, then 5.
    //   A legitimate trick, and the standard way to get a max-heap out of a fixed
    //   min-heap API. Two caveats worth naming: it breaks on Integer.MIN_VALUE, which has
    //   no positive counterpart, and it only works for types with a meaningful negation —
    //   a comparator-reversed heap is the general answer.
    //
    // =================================================================================
    static class NegatedMaxHeap {
        private final P372_MinHeap.MinHeap h = new P372_MinHeap.MinHeap();
        void insert(int x) { h.insert(-x); }
        int getMax() { return -h.getMin(); }
        void extractMax() { h.extractMin(); }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: array-based binary max-heap
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Same structure as the min-heap: insert at the end and sift up while bigger than the
    // ?    parent; extractMax moves the last element to the root and sifts down toward the
    // ?    larger child; changeKey sifts up if the value increased, down if it decreased.
    // ?    O(log n) per update, O(1) getMax."
    //
    // * DRY RUN: insert 5 -> [5] ; 2 -> [5,2] ; 8 -> [5,2,8] -> sift up -> [8,2,5]
    //          getMax 8 ; extractMax: 5 to root -> [5,2] ; getMax 5
    // =================================================================================
    static class MaxHeap {
        private int[] a = new int[4];
        private int size = 0;

        void initializeHeap() { size = 0; }

        void insert(int x) {
            if (size == a.length) a = Arrays.copyOf(a, size * 2);
            a[size] = x;
            up(size++);
        }

        int getMax() { return a[0]; }

        void extractMax() {
            a[0] = a[--size];
            down(0);
        }

        int heapSize() { return size; }

        boolean isEmpty() { return size == 0; }

        void changeKey(int ind, int val) {
            int old = a[ind];
            a[ind] = val;
            if (val > old) up(ind); else down(ind);  // bigger -> may rise ; smaller -> may sink
        }

        private void up(int i) {
            while (i > 0 && a[(i - 1) / 2] < a[i]) { // parent smaller -> swap
                int p = (i - 1) / 2;
                int t = a[p]; a[p] = a[i]; a[i] = t;
                i = p;
            }
        }

        private void down(int i) {
            while (true) {
                int largest = i, l = 2 * i + 1, r = 2 * i + 2;
                if (l < size && a[l] > a[largest]) largest = l;
                if (r < size && a[r] > a[largest]) largest = r;
                if (largest == i) return;
                int t = a[i]; a[i] = a[largest]; a[largest] = t;
                i = largest;
            }
        }
    }

    public static void main(String[] args) {
        NegatedMaxHeap n = new NegatedMaxHeap();
        n.insert(5); n.insert(2); n.insert(8);
        System.out.print(n.getMax() + " ");
        n.extractMax();
        System.out.println(n.getMax());                // 8 5
        MaxHeap h = new MaxHeap();
        h.initializeHeap();
        h.insert(5); h.insert(2); h.insert(8);
        System.out.print(h.getMax() + " ");
        h.extractMax();
        System.out.println(h.getMax() + " " + h.heapSize());   // 8 5 2
    }
}
