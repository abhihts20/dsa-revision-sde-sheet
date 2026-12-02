package patterns.t04_binarysearch;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q01 Find K Closest Elements               PATTERN: binary search on the window START
 * (LeetCode 658)
 * =====================================================================================
 *
 * PROBLEM
 *   Sorted array: return the k closest elements to x (ties -> smaller value), ascending.
 *     [1,2,3,4,5], k = 4, x = 3  ->  [1,2,3,4]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * The answer is a CONTIGUOUS window of length k in a sorted array, so only its start
 * matters, in [0, n-k]. Compare the window [s, s+k) with the one shifted right: if
 * x - a[s] > a[s+k] - x, the left end is worse, so the start must move right. That
 * predicate is monotonic in s, so binary search it.
 *
 * | Approach                                 | Time             | Space |
 * |------------------------------------------|------------------|-------|
 * | Brute: sort by distance                  | O(n log n)       | O(n)  |
 * | Better: max-heap of size k / two pointers shrinking | O(n log k) / O(n) | O(k) |
 * | Optimal: binary search the start         | O(log(n-k) + k)  | O(1)  |
 * =====================================================================================
 */
public class Q01_FindKClosestElements {

    // =================================================================================
    // * APPROACH 1 — BRUTE: sort by (distance, value)
    // =================================================================================
    static List<Integer> brute(int[] a, int k, int x) {
        List<Integer> list = new ArrayList<>();
        for (int v : a) list.add(v);
        list.sort((p, q) -> Math.abs(p - x) != Math.abs(q - x) ? Math.abs(p - x) - Math.abs(q - x) : p - q);
        List<Integer> res = new ArrayList<>(list.subList(0, k));
        res.sort(null);
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: shrink the window from [0, n) by discarding the worse end
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Start with the whole array. While it's longer than k,
    // ?   drop whichever end is farther from x (on a tie, drop the right, keeping the smaller
    // ?   value). O(n - k)."
    // =================================================================================
    static List<Integer> better(int[] a, int k, int x) {
        int l = 0, r = a.length - 1;
        while (r - l + 1 > k) {
            if (x - a[l] > a[r] - x) l++; else r--;
        }
        List<Integer> res = new ArrayList<>();
        for (int i = l; i <= r; i++) res.add(a[i]);
        return res;
    }

    // Heap alternative (also BETTER): max-heap by distance, keep k
    static List<Integer> heap(int[] a, int k, int x) {
        PriorityQueue<Integer> pq = new PriorityQueue<>((p, q) -> Math.abs(q - x) != Math.abs(p - x) ? Math.abs(q - x) - Math.abs(p - x) : q - p);
        for (int v : a) { pq.add(v); if (pq.size() > k) pq.poll(); }
        List<Integer> res = new ArrayList<>(pq);
        res.sort(null);
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: binary search the window start in [0, n-k]
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Candidates for the start are 0..n-k. At mid, compare a[mid] (the leftmost of the
    // ?    window) with a[mid+k] (the element just outside on the right). If x - a[mid] >
    // ?    a[mid+k] - x, then a[mid+k] is strictly closer, so every start <= mid is worse:
    // ?    lo = mid + 1. Otherwise the start is <= mid: hi = mid. Using the signed differences
    // ?    (not abs) handles x lying outside the window correctly. O(log(n-k) + k)."
    //
    // * DRY RUN ([1,2,3,4,5], k=4, x=3): lo 0, hi 1 ; mid 0: x-a0 = 2 > a4-x = 2? no -> hi 0
    //   -> start 0 -> [1,2,3,4]
    // * COMPLEXITY: Time O(log(n-k) + k), Space O(1).
    // =================================================================================
    static List<Integer> optimal(int[] a, int k, int x) {
        int lo = 0, hi = a.length - k;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (x - a[mid] > a[mid + k] - x) lo = mid + 1;   // the window must shift right
            else hi = mid;
        }
        List<Integer> res = new ArrayList<>();
        for (int i = lo; i < lo + k; i++) res.add(a[i]);
        return res;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 4, 5};
        System.out.println(brute(a, 4, 3) + " " + better(a, 4, 3) + " " + heap(a, 4, 3) + " " + optimal(a, 4, 3));   // [1,2,3,4] x4
        int[] b = {1, 1, 2, 3, 4, 5};
        System.out.println(brute(b, 4, -1) + " " + better(b, 4, -1) + " " + heap(b, 4, -1) + " " + optimal(b, 4, -1));   // [1,1,2,3] x4
    }
}
