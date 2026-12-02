package a2z.m03_arrays.logicbuilding;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #101 Intersection of two sorted arrays
 * https://takeuforward.org/practice/dsa/intersection-of-two-sorted-arrays
 * =====================================================================================
 *
 * PROBLEM
 *   Return the elements common to both sorted arrays, ascending. A value repeated in
 *   both appears as many times as it is common (min of the two counts).
 *     Input : a = [1, 2, 2, 4, 5], b = [2, 2, 5, 7]
 *     Output: [2, 2, 5]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "Keep duplicates (multiset) or distinct only?" (Multiset here.
 *    For distinct, also skip values equal to the last appended.)
 * 2. Progression: "Brute: for each element of a, find an UNUSED equal element in b,
 *    O(n*m). Optimal: two pointers on the sorted arrays, O(n+m)."
 * 3. KEY INSIGHT: "If a[i] < b[j], a[i] is smaller than every remaining element of b,
 *    so it can never match. Discard it. Symmetric for b[j]."
 * 4. Approaches at a glance:
 *    | Approach              | Time    | Space |
 *    |-----------------------|---------|-------|
 *    | Visited array scan    | O(n*m)  | O(m)  |
 *    | Two pointers          | O(n+m)  | O(1)* |
 * =====================================================================================
 */
public class P101_IntersectionOfSortedArrays {

    // =================================================================================
    // * APPROACH 1 — BRUTE: match each a[i] with an unused equal b[j]
    // =================================================================================
    // ? INTUITION
    // ?   Each element of b can be matched at most once, so track used elements with a
    // ?   visited array. Since b is sorted, stop scanning once b[j] > a[i].
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For every element in a, I search b for an equal element I haven't used yet.
    // ?    A visited array marks b's elements once matched, so duplicates are counted the
    // ?    right number of times. Because b is sorted I can break early when b[j] exceeds
    // ?    a[i]. Still O(n*m) in the worst case plus O(m) space."
    //
    // * DRY RUN (a=[1,2,2,4,5], b=[2,2,5,7])
    //   1: b[0]=2 > 1 break       -> none
    //   2: match b[0] (mark)      -> [2]
    //   2: b[0] used, match b[1]  -> [2,2]
    //   4: b[2]=5 > 4 break       -> none
    //   5: match b[2]             -> [2,2,5]
    //
    // * COMPLEXITY: Time O(n*m), Space O(m).
    // =================================================================================
    static List<Integer> intersectionBrute(int[] a, int[] b) {
        List<Integer> res = new ArrayList<>();
        boolean[] used = new boolean[b.length];
        for (int x : a) {
            for (int j = 0; j < b.length; j++) {
                if (b[j] == x && !used[j]) {        // an unused partner
                    res.add(x);
                    used[j] = true;
                    break;
                }
                if (b[j] > x) break;                // sorted: no partner further right
            }
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: two pointers
    // =================================================================================
    // ? INTUITION
    // ?   Compare heads:
    // ?     a[i] < b[j] -> a[i] can't match anything left in b -> i++
    // ?     a[i] > b[j] -> b[j] can't match anything left in a -> j++
    // ?     equal       -> common element; record it and advance BOTH (each copy matched once)
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Using sortedness, I walk both arrays with pointers i and j. If a[i] is smaller,
    // ?    it's smaller than everything remaining in b, so it can't be in the intersection
    // ?    and I move i. If b[j] is smaller I move j. If they're equal, it's a common
    // ?    element: I add it and advance both pointers, so each copy is used once and
    // ?    duplicates are counted correctly. Each step advances at least one pointer, so
    // ?    it's O(n+m) time and O(1) extra space."
    //
    // * DRY RUN  (a = [1, 2, 2, 4, 5], b = [2, 2, 5, 7])
    //   i j | a[i] b[j] | action
    //   0 0 |  1    2   | i++
    //   1 0 |  2    2   | add 2, i++ j++
    //   2 1 |  2    2   | add 2, i++ j++
    //   3 2 |  4    5   | i++
    //   4 2 |  5    5   | add 5, i++ j++
    //   i == n -> stop      result [2, 2, 5]
    //
    // * COMPLEXITY: Time O(n + m), Space O(1) extra.
    // =================================================================================
    static List<Integer> intersection(int[] a, int[] b) {
        List<Integer> res = new ArrayList<>();
        int i = 0, j = 0;
        while (i < a.length && j < b.length) {
            if (a[i] < b[j]) {
                i++;                                // a[i] too small to ever match
            } else if (a[i] > b[j]) {
                j++;                                // b[j] too small to ever match
            } else {
                res.add(a[i]);                      // common element
                i++;
                j++;                                // consume one copy from each
            }
        }
        return res;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 2, 4, 5}, b = {2, 2, 5, 7};
        System.out.println("Brute       : " + intersectionBrute(a, b)); // [2, 2, 5]
        System.out.println("Two pointers: " + intersection(a, b));      // [2, 2, 5]
    }
}
