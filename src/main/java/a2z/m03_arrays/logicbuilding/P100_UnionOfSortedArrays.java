package a2z.m03_arrays.logicbuilding;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * =====================================================================================
 * #100 Union of two sorted arrays
 * https://takeuforward.org/practice/dsa/union-of-two-sorted-arrays
 * =====================================================================================
 *
 * PROBLEM
 *   Given two SORTED arrays, return all distinct values present in either, ascending.
 *     Input : a = [1, 3, 5], b = [2, 3, 6]
 *     Output: [1, 2, 3, 5, 6]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "Can each array contain duplicates internally?" (Yes, e.g.
 *    [1, 1, 2], so dedupe within arrays too.) "Output sorted?" (Yes.)
 * 2. Progression: "A TreeSet gives sorted + distinct in O((n+m) log(n+m)). Since both
 *    inputs are already sorted, the merge step of merge sort does it in O(n+m)."
 * 3. KEY INSIGHT: "Merge like merge sort, but only append a value if it differs from
 *    the LAST value appended. That one check handles duplicates within and across arrays."
 * 4. Approaches at a glance:
 *    | Approach         | Time                 | Space   |
 *    |------------------|----------------------|---------|
 *    | TreeSet          | O((n+m) log(n+m))    | O(n+m)  |
 *    | Two-pointer merge| O(n+m)               | O(1)*   |  (*excluding output)
 * =====================================================================================
 */
public class P100_UnionOfSortedArrays {

    // =================================================================================
    // * APPROACH 1 — BRUTE: TreeSet (ordered set)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Insert every element of both arrays into a TreeSet, which keeps elements
    // ?    unique and sorted, then convert to a list. Each insertion is O(log), so the
    // ?    total is O((n+m) log(n+m)). It doesn't use the fact that the inputs are sorted."
    //
    // * DRY RUN: insert 1,3,5,2,3,6 -> {1,2,3,5,6}
    // * COMPLEXITY: Time O((n+m) log(n+m)), Space O(n+m).
    // =================================================================================
    static List<Integer> unionSet(int[] a, int[] b) {
        TreeSet<Integer> set = new TreeSet<>();     // sorted + distinct
        for (int x : a) set.add(x);
        for (int x : b) set.add(x);
        return new ArrayList<>(set);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: two-pointer merge, skipping duplicates
    // =================================================================================
    // ? INTUITION
    // ?   Compare the current heads a[i] and b[j]; the smaller (or either, if equal)
    // ?   is the next value in sorted order. Append it only if it isn't equal to the last
    // ?   appended value. When one array is exhausted, drain the other with the same check.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Both arrays are sorted, so I can merge them like in merge sort with pointers i
    // ?    and j. At each step I take the smaller head and advance that pointer. On a tie
    // ?    I take from the first array; the equal element in the second array will be
    // ?    skipped later by the duplicate check. Before appending, I check it's different
    // ?    from the last element in my result, which removes duplicates both within and
    // ?    across arrays. Then I drain whichever array still has elements. O(n+m) time and
    // ?    O(1) extra space apart from the output."
    //
    // * DRY RUN  (a = [1, 1, 2, 3], b = [2, 2, 4])
    //   i j | a[i] b[j] | take | res
    //   0 0 |  1    2   |  1   | [1]
    //   1 0 |  1    2   |  1   | dup skip
    //   2 0 |  2    2   |  2(a)| [1,2]
    //   3 0 |  3    2   |  2(b)| dup skip
    //   3 1 |  3    2   |  2(b)| dup skip
    //   3 2 |  3    4   |  3   | [1,2,3]
    //   a done; drain b: 4    | [1,2,3,4]
    //
    // * COMPLEXITY: Time O(n + m), Space O(1) extra (output excluded).
    // =================================================================================
    static List<Integer> union(int[] a, int[] b) {
        List<Integer> res = new ArrayList<>();
        int i = 0, j = 0;
        while (i < a.length && j < b.length) {
            int next;
            if (a[i] <= b[j]) next = a[i++];        // smaller head (ties -> a)
            else next = b[j++];
            addIfNew(res, next);
        }
        while (i < a.length) addIfNew(res, a[i++]); // leftovers of a
        while (j < b.length) addIfNew(res, b[j++]); // leftovers of b
        return res;
    }

    // Append x only if it differs from the last appended value (input is sorted, so
    // duplicates can only be adjacent to the last appended value).
    private static void addIfNew(List<Integer> res, int x) {
        if (res.isEmpty() || res.get(res.size() - 1) != x) res.add(x);
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 5}, b = {2, 3, 6};
        System.out.println("TreeSet : " + unionSet(a, b));                                // [1, 2, 3, 5, 6]
        System.out.println("Merge   : " + union(a, b));                                   // [1, 2, 3, 5, 6]
        System.out.println("Dupes   : " + union(new int[]{1, 1, 2, 3}, new int[]{2, 2, 4})); // [1, 2, 3, 4]
    }
}
