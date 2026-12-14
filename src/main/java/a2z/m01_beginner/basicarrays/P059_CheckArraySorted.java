package a2z.m01_beginner.basicarrays;

/**
 * =====================================================================================
 * #59 Check if the Array is Sorted I
 * https://takeuforward.org/practice/dsa/check-if-the-array-is-sorted-i
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if arr is sorted in non-decreasing order.
 *     [1, 3, 3, 8] -> true ; [1, 5, 2] -> false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Non-decreasing (equal neighbours allowed)?" (Yes.)
 * 2. Progression: "Brute compares every pair i < j: O(n^2). Because <= is transitive,
 *    checking adjacent pairs is enough: O(n)."
 * 3. KEY INSIGHT: "a <= b and b <= c imply a <= c. So if all neighbours are ordered,
 *    every pair is."
 * 4. Approaches at a glance:
 *    | Approach        | Time   | Space |
 *    |-----------------|--------|-------|
 *    | All pairs       | O(n^2) | O(1)  |
 *    | Adjacent pairs  | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P059_CheckArraySorted {

    // =================================================================================
    // * APPROACH 1 — BRUTE: compare every pair (i < j)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "By definition, sorted means arr[i] <= arr[j] for all i < j. I can check all
    // ?    pairs with two loops and return false on any violation. O(n^2)."
    //
    // * DRY RUN (arr = [1, 5, 2])
    //    i | j | arr[i] > arr[j] ? | action
    //    0 | 1 | 1 > 5 -> no       | keep going
    //    0 | 2 | 1 > 2 -> no       | keep going
    //    1 | 2 | 5 > 2 -> YES      | out-of-order pair -> return false
    //   (arr = [1, 3, 3, 8] exhausts all 6 pairs without a hit and returns true.)
    //   Every pair is tested, but sortedness only ever breaks between NEIGHBOURS, so
    //   the n-1 adjacent comparisons of approach 2 decide it just as well.
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static boolean isSortedBrute(int[] arr) {
        for (int i = 0; i < arr.length; i++) {
            for (int j = i + 1; j < arr.length; j++) {
                if (arr[i] > arr[j]) return false;  // an out-of-order pair
            }
        }
        return true;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: check only neighbours
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since <= is transitive, I only need to check each element against the one
    // ?    before it. If any arr[i-1] > arr[i], it's not sorted; otherwise it is. One pass,
    // ?    O(n) time, O(1) space, with an early exit at the first drop."
    //
    // * DRY RUN ([1, 5, 2]): i=1: 1<=5 ok ; i=2: 5>2 -> false
    // * COMPLEXITY: Time O(n), Space O(1).
    // ! EDGE CASES: empty or single element -> true.
    // =================================================================================
    static boolean isSorted(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i - 1] > arr[i]) return false;  // a single "drop" breaks sortedness
        }
        return true;
    }

    public static void main(String[] args) {
        System.out.println("Brute  : " + isSortedBrute(new int[]{1, 3, 3, 8})); // true
        System.out.println("Optimal: " + isSorted(new int[]{1, 3, 3, 8}));      // true
        System.out.println("Optimal: " + isSorted(new int[]{1, 5, 2}));         // false
    }
}
