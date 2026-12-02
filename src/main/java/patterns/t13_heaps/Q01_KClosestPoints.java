package patterns.t13_heaps;

import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * =====================================================================================
 * Q01 K Closest Points to Origin            PATTERN: top-K with a bounded heap / quickselect
 * (LeetCode 973)
 * =====================================================================================
 *
 * PROBLEM
 *     points [[1,3],[-2,2]], k = 1 -> [[-2,2]]
 *     points [[3,3],[5,-1],[-2,4]], k = 2 -> [[3,3],[-2,4]] (any order)
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "K closest/smallest" means top-K. To keep the k SMALLEST distances, use a MAX-heap of
 * size k (evict the farthest). Compare SQUARED distances (no sqrt, no floating error).
 * Quickselect gives average O(n).
 *
 * | Approach                            | Time                 | Space |
 * |-------------------------------------|----------------------|-------|
 * | Brute: sort all by distance         | O(n log n)           | O(n)  |
 * | Better: max-heap of size k          | O(n log k)           | O(k)  |
 * | Optimal (avg): quickselect          | O(n) avg, O(n^2) worst | O(1) |
 * =====================================================================================
 */
public class Q01_KClosestPoints {

    static int d(int[] p) { return p[0] * p[0] + p[1] * p[1]; }

    // =================================================================================
    // * APPROACH 1 — BRUTE: sort
    // =================================================================================
    static int[][] brute(int[][] pts, int k) {
        int[][] p = pts.clone();
        Arrays.sort(p, (a, b) -> Integer.compare(d(a), d(b)));
        return Arrays.copyOf(p, k);
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: max-heap bounded at k
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep the k closest seen so far in a MAX-heap by distance; its top is the worst of
    // ?    them. Each new point is pushed, and if the size exceeds k I pop the farthest.
    // ?    O(n log k), good for streams."
    // =================================================================================
    static int[][] heap(int[][] pts, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(d(b), d(a)));
        for (int[] p : pts) {
            pq.add(p);
            if (pq.size() > k) pq.poll();             // drop the farthest
        }
        return sortByDist(pq.toArray(new int[0][]));
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (average): quickselect on distance
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Partition around a random pivot distance (Lomuto). If the pivot lands at index
    // ?    k-1, the first k are the answer (unordered); else recurse into the side containing
    // ?    k-1. Expected O(n), since each step discards a constant fraction on average."
    // * DRY RUN: distances [18, 26, 20], k=2 -> after partitioning the first two are 18, 20
    // * COMPLEXITY: Time O(n) average, O(n^2) worst ; Space O(1).
    // =================================================================================
    static int[][] quickselect(int[][] pts, int k) {
        int[][] p = pts.clone();
        Random rnd = new Random(7);
        int lo = 0, hi = p.length - 1;
        while (lo < hi) {
            int pivotIdx = lo + rnd.nextInt(hi - lo + 1);
            swap(p, pivotIdx, hi);
            int store = lo;
            for (int i = lo; i < hi; i++) if (d(p[i]) < d(p[hi])) swap(p, i, store++);
            swap(p, store, hi);                       // the pivot is in its final position
            if (store == k - 1) break;
            if (store < k - 1) lo = store + 1; else hi = store - 1;
        }
        return sortByDist(Arrays.copyOf(p, k));
    }

    private static void swap(int[][] a, int i, int j) { int[] t = a[i]; a[i] = a[j]; a[j] = t; }

    private static int[][] sortByDist(int[][] a) {   // only for a deterministic printout
        Arrays.sort(a, (x, y) -> Integer.compare(d(x), d(y)));
        return a;
    }

    public static void main(String[] args) {
        int[][] p = {{3, 3}, {5, -1}, {-2, 4}};
        System.out.println(Arrays.deepToString(brute(p, 2)) + Arrays.deepToString(heap(p, 2)) + Arrays.deepToString(quickselect(p, 2)));   // [[3,3],[-2,4]] x3
    }
}
