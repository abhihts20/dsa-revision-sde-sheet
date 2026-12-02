package patterns.t06_recursion_backtracking;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q02 Combinations (n choose k)             PATTERN: start-index backtracking + pruning
 * (LeetCode 77)
 * =====================================================================================
 *
 * PROBLEM
 *   All combinations of k numbers chosen from 1..n.
 *     n = 4, k = 2  ->  [[1,2],[1,3],[1,4],[2,3],[2,4],[3,4]]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Order doesn't matter ([1,2] == [2,1]), so use a START index: each next element is larger
 * than the previous one, which generates each set once. PRUNING: if fewer numbers remain
 * than slots to fill, stop. The loop bound becomes i <= n - (k - path.size()) + 1.
 *
 * | Approach                                     | Time           | Space |
 * |----------------------------------------------|----------------|-------|
 * | Brute: subsets of 1..n, keep size k          | O(2^n * n)     | O(n)  |
 * | Better: start index, no pruning              | O(C(n,k) * k) + dead branches | O(k) |
 * | Optimal: start index + remaining-count prune | O(C(n,k) * k)  | O(k)  |
 * =====================================================================================
 */
public class Q02_Combinations {

    // =================================================================================
    // * APPROACH 1 — BRUTE: bitmask subsets filtered by size
    // =================================================================================
    static List<List<Integer>> brute(int n, int k) {
        List<List<Integer>> out = new ArrayList<>();
        for (int mask = 0; mask < (1 << n); mask++) {
            if (Integer.bitCount(mask) != k) continue;
            List<Integer> c = new ArrayList<>();
            for (int i = 0; i < n; i++) if ((mask >> i & 1) == 1) c.add(i + 1);
            out.add(c);
        }
        out.sort((a, b) -> { for (int i = 0; i < k; i++) if (!a.get(i).equals(b.get(i))) return a.get(i) - b.get(i); return 0; });
        return out;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: start index without pruning
    // =================================================================================
    static List<List<Integer>> better(int n, int k) {
        List<List<Integer>> out = new ArrayList<>();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = i + 1;
        PatternGuide.combos(a, 0, k, new ArrayList<>(), out);
        return out;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: prune branches that can't reach size k
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "bt(start, path): if path has k numbers, record a copy. Otherwise try i from start,
    // ?    but only up to n - need + 1, where need = k - path.size(). Choosing anything larger
    // ?    leaves too few numbers. That removes every dead branch, so the work is
    // ?    proportional to the output: O(C(n,k) * k)."
    //
    // * DRY RUN (n=4, k=2): start 1: i in 1..3 (need 2) -> [1,2],[1,3],[1,4] ; i=2 -> [2,3],[2,4] ;
    //   i=3 -> [3,4] ; i=4 is never tried (pruned)
    // * COMPLEXITY: Time O(k * C(n,k)), Space O(k) recursion.
    // =================================================================================
    static List<List<Integer>> optimal(int n, int k) {
        List<List<Integer>> out = new ArrayList<>();
        bt(1, n, k, new ArrayList<>(), out);
        return out;
    }

    private static void bt(int start, int n, int k, List<Integer> path, List<List<Integer>> out) {
        if (path.size() == k) { out.add(new ArrayList<>(path)); return; }
        int need = k - path.size();
        for (int i = start; i <= n - need + 1; i++) { // prune: enough numbers must remain
            path.add(i);
            bt(i + 1, n, k, path, out);
            path.remove(path.size() - 1);
        }
    }

    public static void main(String[] args) {
        System.out.println(brute(4, 2) + "\n" + better(4, 2) + "\n" + optimal(4, 2));
        System.out.println(optimal(5, 3).size());   // 10
    }
}
