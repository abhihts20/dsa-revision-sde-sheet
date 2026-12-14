package a2z.m01_beginner.basicstrings;

import java.util.Arrays;

/**
 * =====================================================================================
 * #64 Reverse a String II
 * https://takeuforward.org/practice/dsa/reverse-a-string-ii
 * =====================================================================================
 *
 * PROBLEM
 *   Reverse a string given as a char array, IN PLACE, using O(1) extra memory.
 *     ['c','o','d','e'] -> ['e','d','o','c']
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Why a char[] and not a String? "Java Strings are immutable. Any 'in place' string
 *    question has to work on a char array."
 * 2. Progression: "A copy is O(n) space and violates the constraint; two-pointer swap is
 *    O(1)."
 * 3. Approaches at a glance:
 *    | Approach       | Time | Space |
 *    |----------------|------|-------|
 *    | Reversed copy  | O(n) | O(n)  |
 *    | Two pointers   | O(n) | O(1)  |
 * =====================================================================================
 */
public class P064_ReverseStringII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: copy reversed into a new array (violates O(1) space)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The naive way is to fill a new array from the back and copy it over. That's
    // ?    O(n) extra space, which the problem forbids, so it's only a starting point."
    //
    // * DRY RUN (s = ['c','o','d','e'], n = 4)
    //    i | t[i] = s[n-1-i] | t so far
    //    0 | s[3] = 'e'      | [e, _, _, _]
    //    1 | s[2] = 'd'      | [e, d, _, _]
    //    2 | s[1] = 'o'      | [e, d, o, _]
    //    3 | s[0] = 'c'      | [e, d, o, c]
    //   then arraycopy puts t back over s -> ['e','d','o','c'].
    //   Correct, but the scratch array is the whole problem: the question asked for
    //   O(1) extra memory and this is O(n). Swapping two pointers needs no array.
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static void reverseCopy(char[] s) {
        char[] t = new char[s.length];
        for (int i = 0; i < s.length; i++) t[i] = s[s.length - 1 - i];
        System.arraycopy(t, 0, s, 0, s.length);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: two pointers
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I put l at the start and r at the end, swap s[l] and s[r], then move l right
    // ?    and r left until they meet. Each swap places two characters correctly, so n/2
    // ?    swaps: O(n) time and O(1) space."
    //
    // * DRY RUN (['c','o','d','e'])
    //   l=0, r=3: swap c,e -> [e,o,d,c]
    //   l=1, r=2: swap o,d -> [e,d,o,c]
    //   l=2 > r=1 -> stop
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static void reverseTwoPointers(char[] s) {
        int l = 0, r = s.length - 1;
        while (l < r) {
            char t = s[l];                          // swap the outer pair
            s[l++] = s[r];
            s[r--] = t;
        }
    }

    public static void main(String[] args) {
        char[] a = "code".toCharArray(), b = "code".toCharArray();
        reverseCopy(a);
        reverseTwoPointers(b);
        System.out.println("Copy        : " + Arrays.toString(a));
        System.out.println("Two pointers: " + Arrays.toString(b));
    }
}
