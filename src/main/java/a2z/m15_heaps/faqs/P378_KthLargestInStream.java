package a2z.m15_heaps.faqs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #378 Kth largest element in a stream of running integers
 * https://takeuforward.org/practice/dsa/kth-largest-element-in-a-stream-of-running-integers
 * =====================================================================================
 *
 * PROBLEM
 *   Design KthLargest(k, nums) with add(val) that returns the current k-th largest.
 *     KthLargest(2, [4, 8]); add(3) -> 4, add(10) -> 8, add(9) -> 9
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: keep a sorted list; insertion O(n) per add (binary search for position, then
 *    shifting).
 * 2. Optimal: a MIN-heap of size k containing the k largest values so far. Its top is the
 *    k-th largest. add: push, and if size > k pop the smallest. O(log k) per add.
 * Approaches: sorted list O(n)/add; size-k min-heap O(log k)/add, O(k) space.
 * =====================================================================================
 */
public class P378_KthLargestInStream {

    // =================================================================================
    // * APPROACH 1 — Sorted list
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep all values in a sorted list. For each add I binary-search the insertion
    // ?    point and insert, which shifts elements in O(n), then return the element at
    // ?    size - k. Memory grows with the whole stream."
    // =================================================================================
    static class SortedListKth {
        private final int k;
        private final List<Integer> list = new ArrayList<>();

        SortedListKth(int k, int[] nums) {
            this.k = k;
            for (int x : nums) insert(x);
        }

        private void insert(int x) {
            int pos = Collections.binarySearch(list, x);
            if (pos < 0) pos = -pos - 1;
            list.add(pos, x);
        }

        int add(int val) {
            insert(val);
            return list.get(list.size() - k);
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: min-heap holding the k largest
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I maintain a min-heap with at most k elements, the k largest seen so far. Its root
    // ?    is the smallest of those, which is exactly the k-th largest overall. In add, I push
    // ?    the value; if the heap has more than k elements, I pop the root, since it can no
    // ?    longer be among the top k. Then I return the root. O(log k) per add, O(k) memory."
    //
    // * DRY RUN (k = 2, initial [4, 8])
    //   heap {4, 8}
    //   add 3  -> {3,4,8} pop 3 -> {4,8} -> 4
    //   add 10 -> {4,8,10} pop 4 -> {8,10} -> 8
    //   add 9  -> {8,9,10} pop 8 -> {9,10} -> 9
    // =================================================================================
    static class KthLargest {
        private final int k;
        private final PriorityQueue<Integer> pq = new PriorityQueue<>();

        KthLargest(int k, int[] nums) {
            this.k = k;
            for (int x : nums) add(x);
        }

        int add(int val) {
            pq.add(val);
            if (pq.size() > k) pq.poll();            // keep only the k largest
            return pq.peek();
        }
    }

    public static void main(String[] args) {
        SortedListKth a = new SortedListKth(2, new int[]{4, 8});
        System.out.println(a.add(3) + " " + a.add(10) + " " + a.add(9));   // 4 8 9
        KthLargest b = new KthLargest(2, new int[]{4, 8});
        System.out.println(b.add(3) + " " + b.add(10) + " " + b.add(9));   // 4 8 9
    }
}
