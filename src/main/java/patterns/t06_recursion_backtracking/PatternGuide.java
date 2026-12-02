package patterns.t06_recursion_backtracking;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * PATTERN GUIDE — RECURSION & BACKTRACKING
 * =====================================================================================
 *
 * Backtracking = DFS over a DECISION TREE. Every problem is defined by three things:
 *   1. STATE   : what has been chosen so far (path), and where we are (index / start).
 *   2. CHOICES : what can be chosen next.
 *   3. GOAL / PRUNE : when to record an answer, and when to stop early.
 * Template:
 *     void bt(state) {
 *         if (goal) { record(copy of path); return; }
 *         for (choice : choices(state)) {
 *             if (!valid(choice)) continue;     // prune
 *             make(choice);  bt(next state);  undo(choice);   // <- the "backtrack"
 *         }
 *     }
 *
 * | # | Pattern                        | Decision tree                                | Count of leaves |
 * |---|--------------------------------|----------------------------------------------|-----------------|
 * | 1 | Subsets (include / exclude)    | each element: take or skip                   | 2^n             |
 * | 2 | Combinations (start index)     | choose next from i..n-1, so no reordering    | C(n, k)         |
 * | 3 | Permutations (used[] / swap)   | any unused element at each position          | n!              |
 * | 4 | Partitioning / segmentation    | choose where the next piece ENDS             | 2^(n-1)         |
 * | 5 | Constraint search on a board   | place/fill one cell at a time, check rules   | pruned          |
 *
 * DUPLICATES: sort first, then at the same tree level skip a choice equal to the
 * previous one: `if (i > start && a[i] == a[i-1]) continue;` (for permutations:
 * `if (i > 0 && a[i] == a[i-1] && !used[i-1]) continue;`).
 *
 * COMPLEXITY = (number of nodes in the tree) x (work per node, often O(n) to copy a path).
 *
 * WHERE THESE APPEAR IN THE SHEET: #172-#192 (subsets, combination sums, N-Queens,
 *   Sudoku, word search, palindrome partitioning, M-colouring).
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Permutations II (with duplicates)    -> permutations + dedupe
 *   Q02 Combinations (n choose k)            -> start index + pruning
 *   Q03 Restore IP Addresses                 -> segmentation
 *   Q04 Partition to K Equal Sum Subsets     -> bucket filling with heavy pruning
 * =====================================================================================
 */
public class PatternGuide {

    // * PATTERN 1 — subsets via include/exclude (2^n leaves)
    static void subsets(int[] a, int i, List<Integer> path, List<List<Integer>> out) {
        if (i == a.length) { out.add(new ArrayList<>(path)); return; }
        path.add(a[i]);                               // include a[i]
        subsets(a, i + 1, path, out);
        path.remove(path.size() - 1);                 // undo
        subsets(a, i + 1, path, out);                 // exclude a[i]
    }

    // * PATTERN 2 — combinations via a start index (each set generated once, in increasing order)
    static void combos(int[] a, int start, int k, List<Integer> path, List<List<Integer>> out) {
        if (path.size() == k) { out.add(new ArrayList<>(path)); return; }
        for (int i = start; i < a.length; i++) {
            path.add(a[i]);
            combos(a, i + 1, k, path, out);           // i + 1: an element is never reused
            path.remove(path.size() - 1);
        }
    }

    // * PATTERN 3 — permutations via a used[] array
    static void perms(int[] a, boolean[] used, List<Integer> path, List<List<Integer>> out) {
        if (path.size() == a.length) { out.add(new ArrayList<>(path)); return; }
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            used[i] = true; path.add(a[i]);
            perms(a, used, path, out);
            used[i] = false; path.remove(path.size() - 1);
        }
    }

    // * PATTERN 4 — segmentation: choose the end of the next piece
    static void splits(String s, int start, List<String> path, List<List<String>> out) {
        if (start == s.length()) { out.add(new ArrayList<>(path)); return; }
        for (int end = start + 1; end <= s.length(); end++) {
            path.add(s.substring(start, end));
            splits(s, end, path, out);
            path.remove(path.size() - 1);
        }
    }

    public static void main(String[] args) {
        List<List<Integer>> o1 = new ArrayList<>();
        subsets(new int[]{1, 2, 3}, 0, new ArrayList<>(), o1);
        System.out.println(o1.size() + " subsets " + o1);                 // 8
        List<List<Integer>> o2 = new ArrayList<>();
        combos(new int[]{1, 2, 3, 4}, 0, 2, new ArrayList<>(), o2);
        System.out.println(o2.size() + " combos " + o2);                  // 6
        List<List<Integer>> o3 = new ArrayList<>();
        perms(new int[]{1, 2, 3}, new boolean[3], new ArrayList<>(), o3);
        System.out.println(o3.size() + " perms " + o3);                   // 6
        List<List<String>> o4 = new ArrayList<>();
        splits("abc", 0, new ArrayList<>(), o4);
        System.out.println(o4.size() + " splits " + o4);                  // 4
    }
}
