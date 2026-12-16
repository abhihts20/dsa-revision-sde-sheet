package a2z.m15_heaps.faqs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * =====================================================================================
 * #386 Maximum Sum Combination
 * https://takeuforward.org/practice/dsa/maximum-sum-combination
 * =====================================================================================
 *
 * PROBLEM
 *   Using one element from nums1 and one from nums2 per sum, return the k largest sums in
 *   non-increasing order.
 *     nums1 = [4, 2], nums2 = [3, 5], k = 3  ->  [9, 7, 7]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: all n^2 sums, sort descending, take k: O(n^2 log n).
 * 2. Optimal: sort both arrays DESCENDING. The largest sum is (0, 0). If (i, j) is taken,
 *    the next candidates are (i+1, j) and (i, j+1). Use a max-heap of index pairs plus a
 *    visited set to avoid duplicates: O(n log n + k log k).
 * =====================================================================================
 */
public class P386_MaxSumCombination {

    // =================================================================================
    // * APPROACH 1 — BRUTE: all pair sums
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Compute all n*m sums, sort descending, return the first k. O(nm log(nm))."
    //
    // * DRY RUN (a = [4, 2], b = [3, 5], k = 3)
    //   Every pair sum is materialised, sorted descending, and the top k taken.
    //    pairs      | sums
    //    4+3, 4+5   | 7, 9
    //    2+3, 2+5   | 5, 7
    //    sorted desc| [9, 7, 7, 5]
    //   -> [9, 7, 7], the first three.
    //   Note the repeated 7: the answer counts SUMS, not distinct pairs, so 4+3 and 2+5
    //   both contribute. Deduplicating here would be wrong.
    //   The cost is building all n*m sums when only k are wanted — fine at this size,
    //   hopeless when both arrays are large. The heap version sorts both arrays, seeds a
    //   max-heap with the single largest pair, and expands only its neighbours, visiting
    //   O(k log k) candidates instead of n*m.
    //
    // * COMPLEXITY: Time O(n^2 log n), Space O(n^2).
    // =================================================================================
    static List<Integer> maxSumBrute(int[] a, int[] b, int k) {
        List<Integer> sums = new ArrayList<>();
        for (int x : a) for (int y : b) sums.add(x + y);
        sums.sort(Collections.reverseOrder());
        return sums.subList(0, k);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sorted arrays + max-heap of index pairs
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "After sorting both arrays in descending order, the best sum is a[0] + b[0]. If I've
    // ?    used pair (i, j), the next best candidates involving it are (i+1, j) and (i, j+1),
    // ?    because every other pair is dominated by one of those. So I run a max-heap over
    // ?    pairs, starting with (0, 0); each time I pop the largest sum, record it, and push
    // ?    its two neighbours if I haven't seen them, tracked with a visited set. After k pops
    // ?    I have the answer. O(n log n) to sort plus O(k log k) for the heap."
    //
    // * DRY RUN (a = [4, 2], b = [5, 3] sorted desc, k = 3)
    //   heap {(0,0)=9}        -> pop 9  ; push (1,0)=7, (0,1)=7
    //   heap {7, 7}           -> pop 7  ; push (1,1)=5
    //   heap {7, 5}           -> pop 7
    //   -> [9, 7, 7]
    //
    // * COMPLEXITY: Time O(n log n + k log k), Space O(k).
    // =================================================================================
    static List<Integer> maxSum(int[] a, int[] b, int k) {
        Integer[] x = Arrays.stream(a).boxed().toArray(Integer[]::new);
        Integer[] y = Arrays.stream(b).boxed().toArray(Integer[]::new);
        Arrays.sort(x, Collections.reverseOrder());
        Arrays.sort(y, Collections.reverseOrder());
        PriorityQueue<int[]> pq = new PriorityQueue<>((p, q) -> q[0] - p[0]);   // {sum, i, j}
        Set<Long> seen = new HashSet<>();
        pq.add(new int[]{x[0] + y[0], 0, 0});
        seen.add(0L);
        List<Integer> res = new ArrayList<>();
        while (res.size() < k && !pq.isEmpty()) {
            int[] top = pq.poll();
            res.add(top[0]);
            int i = top[1], j = top[2];
            if (i + 1 < x.length && seen.add((long) (i + 1) * y.length + j)) {
                pq.add(new int[]{x[i + 1] + y[j], i + 1, j});
            }
            if (j + 1 < y.length && seen.add((long) i * y.length + j + 1)) {
                pq.add(new int[]{x[i] + y[j + 1], i, j + 1});
            }
        }
        return res;
    }

    public static void main(String[] args) {
        int[] a = {4, 2}, b = {3, 5};
        System.out.println(maxSumBrute(a, b, 3) + " " + maxSum(a, b, 3));   // [9, 7, 7] x2
        int[] c = {1, 4, 2, 3}, d = {2, 5, 1, 6};
        System.out.println(maxSumBrute(c, d, 4) + " " + maxSum(c, d, 4));   // [10, 9, 9, 8] x2
    }
}
