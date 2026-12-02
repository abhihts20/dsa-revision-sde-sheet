package a2z.m07_recursion.medium;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * #181 Combination Sum II
 * https://takeuforward.org/practice/dsa/combination-sum-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Candidates MAY CONTAIN DUPLICATES. Return all UNIQUE combinations summing to target,
 *   each candidate used AT MOST ONCE, in sorted order.
 *     Input : [10, 1, 2, 7, 6, 1, 5], target = 8
 *     Output: [[1, 1, 6], [1, 2, 5], [1, 7], [2, 6]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. The challenge: "Duplicates in the input create duplicate combinations. E.g. two 1s
 *    can each pair with 7 to produce [1,7] twice."
 * 2. Progression:
 *    "Brute: pick/not-pick over all subsets, put sorted combinations in a Set to dedupe,
 *     O(2^n * k log(#)). Optimal: SORT, and in the for-loop formulation skip a candidate
 *     equal to the previous one AT THE SAME RECURSION LEVEL. Duplicates are never
 *     generated, so no Set is needed."
 * 3. KEY INSIGHT (the skip rule): "if (j > start && a[j] == a[j-1]) continue;
 *    At a given level, choosing the second '1' as the next element produces exactly the
 *    same combinations as choosing the first '1' did, so skip it. But at a DEEPER level
 *    (j == start), using the second 1 after the first is fine: that's [1,1,...]."
 * 4. Approaches at a glance:
 *    | Approach                            | Time            | Space          |
 *    |-------------------------------------|-----------------|----------------|
 *    | Pick/not-pick + HashSet             | O(2^n * k)      | O(#combos * k) |
 *    | Sort + skip duplicates per level    | O(2^n * k)      | O(n) recursion |
 * =====================================================================================
 */
public class P181_CombinationSumII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: pick/not-pick every subset, dedupe with a Set
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort the array so each combination comes out in sorted order, then do
    // ?    pick/not-pick where picking moves to i+1 (each element used once). When the
    // ?    remaining target hits 0, I add the combination to a HashSet of lists, which
    // ?    removes duplicates. Correct, but it explores all 2^n subsets and does extra
    // ?    hashing."
    // * COMPLEXITY: Time O(2^n * k), Space O(#combinations * k).
    // =================================================================================
    static List<List<Integer>> combinationSum2Brute(int[] cand, int target) {
        int[] a = cand.clone();
        Arrays.sort(a);
        Set<List<Integer>> set = new HashSet<>();
        pickOnce(a, 0, target, new ArrayList<>(), set);
        List<List<Integer>> res = new ArrayList<>(set);
        res.sort((x, y) -> {                         // present in sorted (lexicographic) order
            for (int i = 0; i < Math.min(x.size(), y.size()); i++)
                if (!x.get(i).equals(y.get(i))) return x.get(i) - y.get(i);
            return x.size() - y.size();
        });
        return res;
    }

    private static void pickOnce(int[] a, int i, int rem, List<Integer> cur, Set<List<Integer>> set) {
        if (rem == 0) {
            set.add(new ArrayList<>(cur));
            return;
        }
        if (i == a.length || a[i] > rem) return;    // sorted: nothing further can fit
        cur.add(a[i]);
        pickOnce(a, i + 1, rem - a[i], cur, set);    // pick (move on: used once)
        cur.remove(cur.size() - 1);
        pickOnce(a, i + 1, rem, cur, set);           // not pick
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sort + skip equal candidates at the same level
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort the candidates. Each recursion level chooses the next element from index
    // ?    'start' onward, and recurses with j + 1 since each element is used once. To avoid
    // ?    duplicate combinations, in the loop I skip any candidate equal to the previous
    // ?    one at the same level: j > start and a[j] == a[j-1]. Picking it would only repeat
    // ?    combinations already generated with the first copy. Using equal values at
    // ?    different depths is still allowed, which produces [1,1,6]. I also break when the
    // ?    candidate exceeds the remaining target, since the array is sorted. Duplicates are
    // ?    never created, so no set is needed."
    //
    // * DRY RUN (sorted a = [1, 1, 2, 5, 6, 7, 10], target = 8)   level 0, start=0
    //   j=0 (1) -> level 1, rem 7, start=1:
    //        j=1 (1) -> rem 6: j=2 (2) rem 4 ... j=4 (6) rem 0 ✓ [1,1,6]
    //        j=2 (2) -> rem 5: j=3 (5) rem 0 ✓ [1,2,5]
    //        j=3 (5) -> rem 2: nothing fits
    //        j=5 (7) -> rem 0 ✓ [1,7]
    //   j=1 (1) -> SKIPPED (same as a[0] at level 0) — would repeat [1,2,5], [1,7], ...
    //   j=2 (2) -> rem 6: j=4 (6) ✓ [2,6]
    //   j=3 (5) -> rem 3: nothing ; j=4 (6) rem 2: nothing ; j=5 (7) rem 1: nothing ; 10 > 8 break
    //
    // * COMPLEXITY: Time O(2^n * k) worst, Space O(n) recursion (+ output).
    // =================================================================================
    static List<List<Integer>> combinationSum2(int[] cand, int target) {
        int[] a = cand.clone();
        Arrays.sort(a);
        List<List<Integer>> res = new ArrayList<>();
        backtrack(a, 0, target, new ArrayList<>(), res);
        return res;
    }

    private static void backtrack(int[] a, int start, int rem, List<Integer> cur, List<List<Integer>> res) {
        if (rem == 0) {
            res.add(new ArrayList<>(cur));
            return;
        }
        for (int j = start; j < a.length; j++) {
            if (j > start && a[j] == a[j - 1]) continue;  // same value at the same level -> duplicate
            if (a[j] > rem) break;                        // sorted -> nothing further fits
            cur.add(a[j]);
            backtrack(a, j + 1, rem - a[j], cur, res);    // j + 1: each element at most once
            cur.remove(cur.size() - 1);
        }
    }

    public static void main(String[] args) {
        int[] a = {10, 1, 2, 7, 6, 1, 5};
        System.out.println("Brute + Set   : " + combinationSum2Brute(a, 8));
        System.out.println("Skip duplicates: " + combinationSum2(a, 8));
    }
}
