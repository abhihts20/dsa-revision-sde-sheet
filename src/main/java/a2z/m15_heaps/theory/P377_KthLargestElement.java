package a2z.m15_heaps.theory;

import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.concurrent.ThreadLocalRandom;

/**
 * =====================================================================================
 * #377 K-th Largest element in an array
 * https://takeuforward.org/practice/dsa/k-th-largest-element-in-an-array
 * =====================================================================================
 *
 * PROBLEM
 *   Return the k-th largest element (by sorted order, not distinct).
 *     nums = [3, 2, 1, 5, 6, 4], k = 2  ->  5
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    - Sort: O(n log n).
 *    - Min-heap of size k: keep the k largest seen; the top is the k-th largest.
 *      O(n log k) time, O(k) space. Great for streams.
 *    - Quickselect: partition like quicksort but recurse into ONE side. O(n) average,
 *      O(n^2) worst (random pivot makes that unlikely), O(1) space.
 * 2. Approaches at a glance:
 *    | Approach               | Time               | Space |
 *    |------------------------|--------------------|-------|
 *    | Sort                   | O(n log n)         | O(1)  |
 *    | Min-heap of size k     | O(n log k)         | O(k)  |
 *    | Quickselect (random)   | O(n) avg, O(n^2) worst | O(1) |
 * =====================================================================================
 */
public class P377_KthLargestElement {

    // =================================================================================
    // * APPROACH 1 — BRUTE: sort
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Sort ascending and return nums[n - k]. O(n log n)."
    //
    // * DRY RUN (nums = [3, 2, 1, 5, 6, 4], k = 2)
    //   The array is cloned, sorted, and indexed from the end:
    //    sorted           | [1, 2, 3, 4, 5, 6]
    //    a[a.length - k]  | a[6 - 2] = a[4] = 5
    //   -> 5, the 2nd largest.
    //   The clone matters: without it the caller's array would come back sorted, which
    //   this problem does not ask for.
    //   Indexing is the usual off-by-one risk — the kth LARGEST sits at index n - k, not
    //   n - k - 1, because the largest is at n - 1.
    //   At O(n log n) this sorts all n elements to answer a question about one. A
    //   min-heap of size k is O(n log k), and quickselect averages O(n) by partitioning
    //   only the side that can contain the answer. On duplicates all three agree, since
    //   "kth largest" counts positions rather than distinct values:
    //   [3,2,3,1,2,4,5,5,6] with k = 4 gives 4.
    //
    // * COMPLEXITY: Time O(n log n), Space O(1) / O(n) for a copy.
    // =================================================================================
    static int kthSort(int[] nums, int k) {
        int[] a = nums.clone();
        Arrays.sort(a);
        return a[a.length - k];
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: min-heap of size k
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a min-heap holding the k largest elements seen so far. For each number I
    // ?    add it, and if the heap grows beyond k, I remove the smallest. At the end, the heap
    // ?    holds the k largest and its top, the smallest of them, is the k-th largest.
    // ?    O(n log k) time, O(k) space."
    //
    // * DRY RUN ([3,2,1,5,6,4], k=2)
    //   3 -> {3} ; 2 -> {2,3} ; 1 -> {1,2,3} pop 1 ; 5 -> pop 2 -> {3,5} ; 6 -> pop 3 -> {5,6} ;
    //   4 -> pop 4 -> {5,6} -> top 5
    //
    // * COMPLEXITY: Time O(n log k), Space O(k).
    // =================================================================================
    static int kthHeap(int[] nums, int k) {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int x : nums) {
            pq.add(x);
            if (pq.size() > k) pq.poll();            // drop the smallest -> keep top k
        }
        return pq.peek();
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (average): Quickselect with a random pivot
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The k-th largest sits at index n - k in sorted order. Quickselect partitions around
    // ?    a random pivot exactly like quicksort, which puts the pivot at its final index p.
    // ?    If p equals the target index, done; otherwise I continue in only the side
    // ?    containing the target. Each step discards a constant fraction on average, so
    // ?    expected O(n) time with O(1) extra space."
    //
    // * DRY RUN ([3,2,1,5,6,4], target index 4): e.g. pivot 4 -> [3,2,1,4,6,5] p=3 < 4 ->
    //   search right part [6,5]: pivot 5 -> [..,5,6] p=4 -> answer 5
    //
    // * COMPLEXITY: Time O(n) average, O(n^2) worst; Space O(1).
    // =================================================================================
    static int kthQuickselect(int[] nums, int k) {
        int[] a = nums.clone();
        int target = a.length - k, lo = 0, hi = a.length - 1;
        while (true) {
            int p = partition(a, lo, hi);
            if (p == target) return a[p];
            if (p < target) lo = p + 1;              // answer is to the right
            else hi = p - 1;                         // answer is to the left
        }
    }

    private static int partition(int[] a, int lo, int hi) {
        int r = ThreadLocalRandom.current().nextInt(lo, hi + 1);
        swap(a, r, hi);
        int pivot = a[hi], store = lo;
        for (int i = lo; i < hi; i++) if (a[i] < pivot) swap(a, i, store++);
        swap(a, store, hi);
        return store;
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    public static void main(String[] args) {
        int[] a = {3, 2, 1, 5, 6, 4};
        System.out.println(kthSort(a, 2) + " " + kthHeap(a, 2) + " " + kthQuickselect(a, 2));   // 5 5 5
        int[] b = {3, 2, 3, 1, 2, 4, 5, 5, 6};
        System.out.println(kthSort(b, 4) + " " + kthHeap(b, 4) + " " + kthQuickselect(b, 4));   // 4 4 4
    }
}
