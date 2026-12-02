package patterns.t13_heaps;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q02 Find K Pairs with Smallest Sums       PATTERN: k-way merge with a min-heap
 * (LeetCode 373)
 * =====================================================================================
 *
 * PROBLEM
 *   Two ascending arrays; return the k pairs (u from A, v from B) with the smallest sums.
 *     A = [1,7,11], B = [2,4,6], k = 3  ->  [[1,2],[1,4],[1,6]]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Picture n sorted LISTS: list i = (A[i]+B[0], A[i]+B[1], ...). That's "merge sorted lists
 * and take the first k": a k-way merge. Seed the heap with the first element of the first
 * min(n, k) lists; after popping (i, j), push (i, j+1).
 *
 * | Approach                                | Time                 | Space   |
 * |-----------------------------------------|----------------------|---------|
 * | Brute: all n*m pairs, sort              | O(nm log(nm))        | O(nm)   |
 * | Better: max-heap of size k over all pairs | O(nm log k)        | O(k)    |
 * | Optimal: k-way merge                    | O(k log min(n, k))   | O(min(n,k)) |
 * =====================================================================================
 */
public class Q02_KPairsSmallestSums {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static List<List<Integer>> brute(int[] A, int[] B, int k) {
        List<int[]> all = new ArrayList<>();
        for (int a : A) for (int b : B) all.add(new int[]{a, b});
        all.sort((x, y) -> Integer.compare(x[0] + x[1], y[0] + y[1]));
        List<List<Integer>> res = new ArrayList<>();
        for (int i = 0; i < Math.min(k, all.size()); i++) res.add(List.of(all.get(i)[0], all.get(i)[1]));
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: bounded max-heap over all pairs (with early break)
    // =================================================================================
    static List<List<Integer>> better(int[] A, int[] B, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> Integer.compare(y[0] + y[1], x[0] + x[1]));
        for (int a : A)
            for (int b : B) {
                if (pq.size() == k && a + b >= pq.peek()[0] + pq.peek()[1]) break;   // B is sorted: the rest is bigger
                pq.add(new int[]{a, b});
                if (pq.size() > k) pq.poll();
            }
        List<int[]> l = new ArrayList<>(pq);
        l.sort((x, y) -> Integer.compare(x[0] + x[1], y[0] + y[1]));
        List<List<Integer>> res = new ArrayList<>();
        for (int[] p : l) res.add(List.of(p[0], p[1]));
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: k-way merge
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each A[i] defines a sorted list over j. I push (i, 0) for i < min(n, k): these are
    // ?    the heads of the lists. Pop the smallest (i, j), output it, and push (i, j+1), its
    // ?    successor in the same list. After k pops I'm done. The heap never exceeds
    // ?    min(n, k): O(k log min(n, k))."
    //
    // * DRY RUN: heap {(1+2), (7+2), (11+2)} -> pop [1,2], push 1+4 -> pop [1,4], push 1+6 ->
    //   pop [1,6] -> done
    // * COMPLEXITY: Time O(k log min(n,k)), Space O(min(n,k)).
    // =================================================================================
    static List<List<Integer>> optimal(int[] A, int[] B, int k) {
        List<List<Integer>> res = new ArrayList<>();
        if (A.length == 0 || B.length == 0) return res;
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> Integer.compare(A[x[0]] + B[x[1]], A[y[0]] + B[y[1]]));
        for (int i = 0; i < Math.min(A.length, k); i++) pq.add(new int[]{i, 0});   // list heads
        while (!pq.isEmpty() && res.size() < k) {
            int[] t = pq.poll();
            res.add(List.of(A[t[0]], B[t[1]]));
            if (t[1] + 1 < B.length) pq.add(new int[]{t[0], t[1] + 1});   // next in the same list
        }
        return res;
    }

    public static void main(String[] args) {
        int[] A = {1, 7, 11}, B = {2, 4, 6};
        System.out.println(brute(A, B, 3) + " " + better(A, B, 3) + " " + optimal(A, B, 3));
        int[] C = {1, 1, 2}, D = {1, 2, 3};
        System.out.println(optimal(C, D, 2));   // [[1, 1], [1, 1]]
    }
}
