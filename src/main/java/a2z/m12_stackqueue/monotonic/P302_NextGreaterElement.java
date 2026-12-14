package a2z.m12_stackqueue.monotonic;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * #302 Next Greater Element
 * https://takeuforward.org/practice/dsa/next-greater-element
 * =====================================================================================
 *
 * PROBLEM
 *   For each element, the first element to its RIGHT that is greater, or -1.
 *     [6, 8, 0, 1, 3]  ->  [8, -1, 1, 3, -1]
 *
 * -------------------------------------------------------------------------------------
 * MONOTONIC STACK — the pattern to explain (applies to #302-#308, #312-#314)
 * -------------------------------------------------------------------------------------
 *   Scan from the right keeping a stack of "candidates" for the answer. Before using the
 *   stack for element x, POP every candidate <= x: such a candidate can never be the
 *   next greater element for x OR for anything to the left of x, because x is both
 *   closer and at least as large. The stack therefore stays strictly DECREASING from
 *   bottom to top, and its top is the answer.
 *   Each element is pushed once and popped at most once -> O(n) total.
 *
 * Approaches at a glance:
 *    | Approach              | Time   | Space |
 *    |-----------------------|--------|-------|
 *    | Scan right for each i | O(n^2) | O(1)  |
 *    | Monotonic stack       | O(n)   | O(n)  |
 * =====================================================================================
 */
public class P302_NextGreaterElement {

    // =================================================================================
    // * APPROACH 1 — BRUTE: for each element, scan to the right
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each index i, I scan j from i+1 and stop at the first value greater than
    // ?    arr[i]; if none, -1. O(n^2) in the worst case, such as a decreasing array."
    //
    // * DRY RUN (arr = [6, 8, 0, 1, 3])
    //    i | arr[i] | scans right over      | first bigger | res[i]
    //    0 |   6    | 8                     | 8            |  8
    //    1 |   8    | 0, 1, 3               | none         | -1
    //    2 |   0    | 1                     | 1            |  1
    //    3 |   1    | 3                     | 3            |  3
    //    4 |   3    | (nothing to its right)| none         | -1
    //   -> [8, -1, 1, 3, -1].
    //   Look at i = 1: it rescans 0, 1 and 3 even though i = 2 and i = 3 are about to
    //   walk the same cells again. The monotonic stack exists to remember what those
    //   scans already learned, turning the n^2 rescanning into one pass.
    //
    // * COMPLEXITY: Time O(n^2), Space O(1) extra.
    // =================================================================================
    static int[] ngeBrute(int[] arr) {
        int n = arr.length;
        int[] res = new int[n];
        for (int i = 0; i < n; i++) {
            res[i] = -1;
            for (int j = i + 1; j < n; j++) {
                if (arr[j] > arr[i]) { res[i] = arr[j]; break; }
            }
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: monotonic decreasing stack, scanning from the right
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I traverse from right to left with a stack of values that could be someone's next
    // ?    greater element. For the current element, I pop everything less than or equal to
    // ?    it, since those are blocked by the current element and can never be the answer
    // ?    for anything further left. Then the top of the stack, if any, is the next greater
    // ?    element. Finally I push the current element as a candidate for elements to its
    // ?    left. Each element is pushed and popped at most once, so O(n) time and O(n) space."
    //
    // * DRY RUN ([6, 8, 0, 1, 3]) scanning right to left
    //   i | x | pop (<= x)  | answer | stack after (bottom..top)
    //   4 | 3 |             |  -1    | [3]
    //   3 | 1 |             |   3    | [3, 1]
    //   2 | 0 |             |   1    | [3, 1, 0]
    //   1 | 8 | 0, 1, 3     |  -1    | [8]
    //   0 | 6 |             |   8    | [8, 6]
    //   -> [8, -1, 1, 3, -1]
    //
    // * COMPLEXITY: Time O(n) (each element pushed/popped once), Space O(n).
    // =================================================================================
    static int[] nextGreater(int[] arr) {
        int n = arr.length;
        int[] res = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = n - 1; i >= 0; i--) {
            while (!st.isEmpty() && st.peek() <= arr[i]) st.pop();   // useless candidates
            res[i] = st.isEmpty() ? -1 : st.peek();
            st.push(arr[i]);
        }
        return res;
    }

    public static void main(String[] args) {
        int[] a = {6, 8, 0, 1, 3};
        System.out.println(Arrays.toString(ngeBrute(a)) + " " + Arrays.toString(nextGreater(a)));   // [8,-1,1,3,-1] x2
    }
}
