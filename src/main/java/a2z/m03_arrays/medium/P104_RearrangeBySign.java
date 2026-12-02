package a2z.m03_arrays.medium;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * =====================================================================================
 * #104 Rearrange array elements by sign
 * https://takeuforward.org/practice/dsa/rearrange-array-elements-by-sign
 * =====================================================================================
 *
 * PROBLEM
 *   The array has an EQUAL number of positives and negatives. Rearrange it so signs
 *   alternate starting with a positive, keeping the relative order inside each sign.
 *     Input : [3, -2, 1, -5, -4, 6]
 *     Output: [3, -2, 1, -5, 6, -4]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying questions:
 *    - "Are the counts always equal?" (Variant 1: yes. Variant 2: no, so leftovers go
 *      at the end. Both are coded below.)
 *    - "Must relative order be preserved?" (Yes. That rules out swap-based in-place
 *      tricks in O(n).)
 *    - "Is 0 present?" (Usually no. If it is, ask which group it belongs to.)
 *
 * 2. Progression:
 *    "Brute: split into a positives list and a negatives list, then interleave, which
 *     is two passes. Optimal: I already know exactly where the k-th positive goes
 *     (index 2k) and where the k-th negative goes (index 2k+1), so I can place every
 *     element directly in a single pass."
 *
 * 3. KEY INSIGHT:
 *    "Final positions are predetermined: positives at even indices, negatives at odd
 *     indices, in their original order. So I just need two write pointers."
 *
 * 4. Approaches at a glance:
 *    | Approach                     | Time       | Space |
 *    |------------------------------|------------|-------|
 *    | Split + interleave           | O(n) + O(n)| O(n)  |
 *    | Two write indices (1 pass)   | O(n)       | O(n)  |
 *    | Unequal counts variant       | O(n)       | O(n)  |
 * =====================================================================================
 */
public class P104_RearrangeBySign {

    // =================================================================================
    // * APPROACH 1 — BRUTE: split by sign, then interleave
    // =================================================================================
    // ? INTUITION
    // ?   Collect positives in order and negatives in order. The answer is
    // ?   pos[0], neg[0], pos[1], neg[1], ... i.e. pos[i] -> index 2i, neg[i] -> 2i+1.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First I'll separate the elements into two lists, positives and negatives,
    // ?    each keeping its original order. Then I fill the result: positive i goes to
    // ?    index 2i, negative i to index 2i+1. That's two passes, O(n) time and O(n)
    // ?    space. It works, but the separate lists aren't really necessary."
    //
    // * DRY RUN  ([3, -2, 1, -5, -4, 6])
    //   pos = [3, 1, 6], neg = [-2, -5, -4]
    //   i=0: res[0]=3, res[1]=-2 ; i=1: res[2]=1, res[3]=-5 ; i=2: res[4]=6, res[5]=-4
    //   -> [3, -2, 1, -5, 6, -4]
    //
    // * COMPLEXITY
    //   Time : O(n) to split + O(n/2) to interleave = O(n) (but 2 passes).
    //   Space: O(n) for the two lists (+ result).
    // =================================================================================
    static int[] rearrangeTwoLists(int[] nums) {
        List<Integer> pos = new ArrayList<>(), neg = new ArrayList<>();
        for (int x : nums) {
            if (x > 0) pos.add(x);                  // keeps relative order of positives
            else neg.add(x);                        // keeps relative order of negatives
        }
        int[] res = new int[nums.length];
        for (int i = 0; i < nums.length / 2; i++) {
            res[2 * i] = pos.get(i);                // even slots: positives
            res[2 * i + 1] = neg.get(i);            // odd slots: negatives
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: one pass with two write indices
    // =================================================================================
    // ? INTUITION
    // ?   The next positive always goes to the next free even index, and the next
    // ?   negative to the next free odd index. Keep posIdx = 0 and negIdx = 1. Each time
    // ?   I place one, advance that pointer by 2.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I don't need intermediate lists. I'll keep two pointers into the result:
    // ?    posIdx starting at 0 and negIdx starting at 1. As I scan the input, a positive
    // ?    goes to res[posIdx] and posIdx moves by 2; a negative goes to res[negIdx] and
    // ?    negIdx moves by 2. Elements are placed in scan order, so relative order is
    // ?    preserved. That's a single pass: O(n) time, with O(n) for the output array,
    // ?    which is unavoidable if order must be preserved in linear time."
    //
    // * DRY RUN  ([3, -2, 1, -5, -4, 6])
    //   x  | goes to   | posIdx | negIdx | res
    //   3  | res[0]    |   2    |   1    | [3,_,_,_,_,_]
    //   -2 | res[1]    |   2    |   3    | [3,-2,_,_,_,_]
    //   1  | res[2]    |   4    |   3    | [3,-2,1,_,_,_]
    //   -5 | res[3]    |   4    |   5    | [3,-2,1,-5,_,_]
    //   -4 | res[5]    |   4    |   7    | [3,-2,1,-5,_,-4]
    //   6  | res[4]    |   6    |   7    | [3,-2,1,-5,6,-4]
    //
    // * COMPLEXITY
    //   Time : O(n) — single pass.
    //   Space: O(n) — the result array.
    // =================================================================================
    static int[] rearrange(int[] nums) {
        int[] res = new int[nums.length];
        int posIdx = 0;                             // next even slot for a positive
        int negIdx = 1;                             // next odd slot for a negative
        for (int x : nums) {
            if (x > 0) {
                res[posIdx] = x;
                posIdx += 2;                        // skip over the negative's slot
            } else {
                res[negIdx] = x;
                negIdx += 2;                        // skip over the positive's slot
            }
        }
        return res;
    }

    // =================================================================================
    // * VARIANT — counts of positives and negatives are NOT equal
    // =================================================================================
    // ? INTUITION
    // ?   The predetermined-slot trick breaks once one sign runs out. Alternate while both
    // ?   lists have elements, then append whatever is left of the longer list in order.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If the counts differ, I go back to the two lists. I alternate positive and
    // ?    negative while both have elements left, then dump the remaining elements of
    // ?    whichever list is longer. Still O(n) time and O(n) space."
    //
    // * DRY RUN  ([1, 2, -4, -5, 3, 4])
    //   pos = [1,2,3,4], neg = [-4,-5]
    //   alternate: 1,-4,2,-5  -> leftovers 3,4  -> [1,-4,2,-5,3,4]
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int[] rearrangeUnequal(int[] nums) {
        List<Integer> pos = new ArrayList<>(), neg = new ArrayList<>();
        for (int x : nums) {
            if (x > 0) pos.add(x);
            else neg.add(x);
        }
        int[] res = new int[nums.length];
        int k = 0, i = 0, j = 0;
        while (i < pos.size() && j < neg.size()) {  // both still have elements -> alternate
            res[k++] = pos.get(i++);
            res[k++] = neg.get(j++);
        }
        while (i < pos.size()) res[k++] = pos.get(i++);  // leftover positives
        while (j < neg.size()) res[k++] = neg.get(j++);  // leftover negatives
        return res;
    }

    public static void main(String[] args) {
        int[] a = {3, -2, 1, -5, -4, 6};
        System.out.println("Two lists : " + Arrays.toString(rearrangeTwoLists(a)));
        System.out.println("One pass  : " + Arrays.toString(rearrange(a)));
        System.out.println("Unequal   : " + Arrays.toString(rearrangeUnequal(new int[]{1, 2, -4, -5, 3, 4})));
    }
}
