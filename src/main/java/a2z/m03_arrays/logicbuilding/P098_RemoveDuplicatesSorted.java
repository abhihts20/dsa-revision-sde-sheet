package a2z.m03_arrays.logicbuilding;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * =====================================================================================
 * #98 Remove duplicates from sorted array
 * https://takeuforward.org/practice/dsa/remove-duplicates-from-sorted-array
 * =====================================================================================
 *
 * PROBLEM
 *   Given a SORTED array, keep each distinct value once in the first k positions (in
 *   place) and return k.
 *     Input : [1, 1, 2, 4, 4, 4]
 *     Output: 3   (array starts with [1, 2, 4])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions: "Sorted ascending?" "What goes after index k?" (Doesn't matter.)
 * 2. Progression: "A set collects distinct values in O(n) space. Because the array is
 *    sorted, duplicates are adjacent, so two pointers solve it in place in O(1) space."
 * 3. KEY INSIGHT: "In a sorted array, a value is new iff it differs from the LAST
 *    UNIQUE value written. One comparison per element."
 * 4. Approaches at a glance:
 *    | Approach         | Time | Space |
 *    |------------------|------|-------|
 *    | LinkedHashSet    | O(n) | O(n)  |
 *    | Two pointers     | O(n) | O(1)  |
 * =====================================================================================
 */
public class P098_RemoveDuplicatesSorted {

    // =================================================================================
    // * APPROACH 1 — BRUTE: set of distinct values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I can put every element in a LinkedHashSet, which removes duplicates and keeps
    // ?    insertion order, then write the set back into the front of the array. That's
    // ?    O(n) time but O(n) space, and it ignores that the array is sorted."
    //
    // * DRY RUN: set = {1, 2, 4} -> nums[0..2] = 1, 2, 4 -> k = 3
    // * COMPLEXITY: Time O(n) average, Space O(n).
    // =================================================================================
    static int removeDuplicatesSet(int[] nums) {
        Set<Integer> seen = new LinkedHashSet<>();  // distinct + insertion order
        for (int x : nums) seen.add(x);
        int k = 0;
        for (int x : seen) nums[k++] = x;           // write unique values to the front
        return k;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: two pointers (slow writer i, fast reader j)
    // =================================================================================
    // ? INTUITION
    // ?   nums[0..i] always holds the unique values found so far, and nums[i] is the
    // ?   latest one. Reader j scans ahead. Sorted order means a value different from
    // ?   nums[i] must be new, so write it at i+1.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Because the array is sorted, all copies of a value sit together. I keep i
    // ?    pointing at the last unique element I've placed, starting at 0. A second
    // ?    pointer j scans from 1. If nums[j] differs from nums[i], it's a new value, so I
    // ?    increment i and copy nums[j] there. At the end the first i+1 elements are the
    // ?    unique values. One pass, O(n) time, O(1) space."
    //
    // * DRY RUN  ([1, 1, 2, 4, 4, 4])
    //   i=0 (value 1)
    //   j | nums[j] | != nums[i]? | action          | array prefix
    //   1 |    1    |    no       | -               | [1]
    //   2 |    2    |    yes      | i=1, nums[1]=2  | [1,2]
    //   3 |    4    |    yes      | i=2, nums[2]=4  | [1,2,4]
    //   4 |    4    |    no       | -               |
    //   5 |    4    |    no       | -               |
    //   return i+1 = 3
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // ! EDGE CASES: empty array -> 0; all equal -> 1; already unique -> n.
    // =================================================================================
    static int removeDuplicates(int[] nums) {
        if (nums.length == 0) return 0;
        int i = 0;                                  // nums[0..i] are the unique values
        for (int j = 1; j < nums.length; j++) {
            if (nums[j] != nums[i]) {               // new distinct value found
                i++;
                nums[i] = nums[j];                  // extend the unique prefix
            }
        }
        return i + 1;                               // count of unique values
    }

    public static void main(String[] args) {
        int[] a = {1, 1, 2, 4, 4, 4}, b = a.clone();
        int k1 = removeDuplicatesSet(a), k2 = removeDuplicates(b);
        System.out.println("Set     : k=" + k1 + " " + Arrays.toString(Arrays.copyOf(a, k1)));
        System.out.println("Pointers: k=" + k2 + " " + Arrays.toString(Arrays.copyOf(b, k2)));
    }
}
