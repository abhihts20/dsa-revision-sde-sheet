package a2z.m07_recursion.medium;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * #183 Subsets II
 * https://takeuforward.org/practice/dsa/subsets-ii
 * =====================================================================================
 *
 * PROBLEM
 *   nums may contain DUPLICATES. Return all UNIQUE subsets.
 *     Input : [3, 3]  ->  Output: [[], [3], [3, 3]]
 *     Input : [1, 2, 2] -> [[], [1], [1,2], [1,2,2], [2], [2,2]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: generate all 2^n subsets of the SORTED array and put them in
 *    a Set. Optimal: the same 'skip duplicates at the same level' trick as Combination
 *    Sum II, so duplicates are never generated."
 * 2. KEY INSIGHT: "In the for-loop recursion, EVERY node is a valid subset (record it on
 *    entry). At each level, choosing the second copy of a value as the next element would
 *    rebuild exactly the subsets the first copy built, so skip it: if (j > start && a[j]
 *    == a[j-1]) continue."
 * 3. Approaches at a glance:
 *    | Approach                        | Time         | Space          |
 *    |---------------------------------|--------------|----------------|
 *    | All subsets + HashSet           | O(n * 2^n)   | O(n * 2^n)     |
 *    | Sort + skip duplicates          | O(n * 2^n)   | O(n) recursion |
 * =====================================================================================
 */
public class P183_SubsetsII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: pick/not-pick on the sorted array + HashSet
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Sort first so equal subsets look identical, generate all 2^n subsets with
    // ?    pick/not-pick, and add each to a HashSet of lists. Extra time for hashing and
    // ?    extra memory for the set."
    // * COMPLEXITY: Time O(n * 2^n), Space O(n * 2^n) for the set.
    // =================================================================================
    static List<List<Integer>> subsetsWithDupBrute(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);
        Set<List<Integer>> set = new HashSet<>();
        all(a, 0, new ArrayList<>(), set);
        return new ArrayList<>(set);
    }

    private static void all(int[] a, int i, List<Integer> cur, Set<List<Integer>> set) {
        if (i == a.length) {
            set.add(new ArrayList<>(cur));
            return;
        }
        cur.add(a[i]);
        all(a, i + 1, cur, set);
        cur.remove(cur.size() - 1);
        all(a, i + 1, cur, set);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sort + skip duplicates at each level
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort the array. My recursive function first records the current subset, since
    // ?    every partial selection is a valid subset. Then it loops j from start, adds a[j],
    // ?    recurses with j + 1, and removes it. To avoid duplicates I skip a[j] when it
    // ?    equals a[j-1] and j > start: at this level, starting with that value again would
    // ?    regenerate the same subsets. Taking equal values at different levels, like
    // ?    [2, 2], is still allowed. O(n * 2^n) worst case, with no set needed."
    //
    // * DRY RUN (sorted [1, 2, 2])
    //   rec([])          -> record []
    //     j=0 add 1 -> rec([1])        -> record [1]
    //        j=1 add 2 -> rec([1,2])   -> record [1,2]
    //            j=2 add 2 -> rec([1,2,2]) -> record [1,2,2]
    //        j=2 (2 == a[1], j > start=1) SKIP
    //     j=1 add 2 -> rec([2])        -> record [2]
    //        j=2 add 2 -> rec([2,2])   -> record [2,2]
    //     j=2 (2 == a[1], j > start=0) SKIP
    //   Result: [], [1], [1,2], [1,2,2], [2], [2,2]
    //
    // * COMPLEXITY: Time O(n * 2^n), Space O(n) recursion (+ output).
    // =================================================================================
    static List<List<Integer>> subsetsWithDup(int[] nums) {
        int[] a = nums.clone();
        Arrays.sort(a);                              // duplicates become adjacent
        List<List<Integer>> res = new ArrayList<>();
        backtrack(a, 0, new ArrayList<>(), res);
        return res;
    }

    private static void backtrack(int[] a, int start, List<Integer> cur, List<List<Integer>> res) {
        res.add(new ArrayList<>(cur));               // every node is a subset
        for (int j = start; j < a.length; j++) {
            if (j > start && a[j] == a[j - 1]) continue;   // same value at the same level
            cur.add(a[j]);
            backtrack(a, j + 1, cur, res);
            cur.remove(cur.size() - 1);
        }
    }

    public static void main(String[] args) {
        System.out.println("Brute  : " + subsetsWithDupBrute(new int[]{3, 3}));
        System.out.println("Optimal: " + subsetsWithDup(new int[]{3, 3}));      // [[], [3], [3, 3]]
        System.out.println("Optimal: " + subsetsWithDup(new int[]{1, 2, 2}));
    }
}
