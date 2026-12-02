package patterns.t06_recursion_backtracking;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * Q01 Permutations II (input may contain duplicates)   PATTERN: permutations + dedupe
 * (LeetCode 47)
 * =====================================================================================
 *
 * PROBLEM
 *   All UNIQUE permutations.
 *     [1,1,2] -> [[1,1,2],[1,2,1],[2,1,1]]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "All arrangements" means permutations backtracking. Duplicates in the input create
 * identical branches. Prevent them structurally: sort, and at each position use a value
 * only from its FIRST unused copy (the rule: skip a[i] if a[i] == a[i-1] and a[i-1] is
 * NOT used, meaning a twin already took this position in a sibling branch).
 *
 * | Approach                                   | Time         | Space       |
 * |--------------------------------------------|--------------|-------------|
 * | Brute: all n! permutations + HashSet       | O(n! * n)    | O(n! * n)   |
 * | Optimal: sort + skip duplicate branches    | O(unique * n)| O(n) extra  |
 * =====================================================================================
 */
public class Q01_PermutationsII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: generate everything, dedupe with a set
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Standard used[] permutations, collecting into a
    // ?   LinkedHashSet. It wastes work on n! branches even if only a few are unique."
    // =================================================================================
    static List<List<Integer>> brute(int[] a) {
        List<List<Integer>> all = new ArrayList<>();
        PatternGuide.perms(a, new boolean[a.length], new ArrayList<>(), all);
        return new ArrayList<>(new LinkedHashSet<>(all));
    }

    // =================================================================================
    // * APPROACH 2 — Per-level HashSet (simpler dedupe, still prunes the tree)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Swap-based permutation: at position i, try each value
    // ?   from i..n-1 at most once using a set for that level."
    // =================================================================================
    static List<List<Integer>> levelSet(int[] a) {
        List<List<Integer>> out = new ArrayList<>();
        swapPerm(a.clone(), 0, out);
        return out;
    }

    private static void swapPerm(int[] a, int i, List<List<Integer>> out) {
        if (i == a.length) {
            List<Integer> p = new ArrayList<>();
            for (int x : a) p.add(x);
            out.add(p);
            return;
        }
        Set<Integer> tried = new HashSet<>();
        for (int j = i; j < a.length; j++) {
            if (!tried.add(a[j])) continue;          // this value was already placed at i
            swap(a, i, j);
            swapPerm(a, i + 1, out);
            swap(a, i, j);
        }
    }

    private static void swap(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: sort + "skip if the previous twin is unused"
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort so equal values are adjacent. When filling a position, I skip a[i] if it
    // ?    equals a[i-1] and a[i-1] is currently unused. That means a[i-1] was just tried
    // ?    in this same position and backtracked, so a[i] would produce identical
    // ?    permutations. This forces equal values to be used in left-to-right order, giving
    // ?    each unique permutation exactly once."
    //
    // * DRY RUN ([1,1,2]): pos0: try 1a -> builds [1,1,2],[1,2,1] ; try 1b -> 1a unused -> skip ;
    //   try 2 -> [2,1,1]  => 3 permutations
    // * COMPLEXITY: Time O(n * #unique perms) ; Space O(n) recursion + used[].
    // =================================================================================
    static List<List<Integer>> optimal(int[] input) {
        int[] a = input.clone();
        Arrays.sort(a);
        List<List<Integer>> out = new ArrayList<>();
        bt(a, new boolean[a.length], new ArrayList<>(), out);
        return out;
    }

    private static void bt(int[] a, boolean[] used, List<Integer> path, List<List<Integer>> out) {
        if (path.size() == a.length) { out.add(new ArrayList<>(path)); return; }
        for (int i = 0; i < a.length; i++) {
            if (used[i]) continue;
            if (i > 0 && a[i] == a[i - 1] && !used[i - 1]) continue;   // duplicate branch
            used[i] = true; path.add(a[i]);
            bt(a, used, path, out);
            used[i] = false; path.remove(path.size() - 1);
        }
    }

    public static void main(String[] args) {
        int[] a = {1, 1, 2};
        System.out.println(brute(a) + "\n" + levelSet(a) + "\n" + optimal(a));
        System.out.println(optimal(new int[]{2, 2, 1, 1}).size());   // 6
    }
}
