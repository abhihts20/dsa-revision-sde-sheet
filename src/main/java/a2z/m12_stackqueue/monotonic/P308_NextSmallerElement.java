package a2z.m12_stackqueue.monotonic;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * #308 Next Smaller Element
 * https://takeuforward.org/practice/dsa/next-smaller-element
 * =====================================================================================
 *
 * PROBLEM
 *   For each element, the first element to its right that is SMALLER, or -1.
 *     [5, 7, 3, 6, 1]  ->  [3, 3, 1, 1, -1]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Mirror of Next Greater Element (#302): scan from the right and pop every candidate
 *  >= x. The stack stays INCREASING from bottom to top, and its top is the next smaller."
 * Approaches: brute O(n^2); monotonic stack O(n).
 * =====================================================================================
 */
public class P308_NextSmallerElement {

    // =================================================================================
    // * APPROACH 1 — BRUTE: scan right for each element
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each i, scan right until a smaller value appears. O(n^2)."
    //
    // * DRY RUN (arr = [5, 7, 3, 6, 1])
    //    i | arr[i] | scans right over | first smaller | res[i]
    //    0 |   5    | 7, then 3        | 3             |  3
    //    1 |   7    | 3                | 3             |  3
    //    2 |   3    | 6, then 1        | 1             |  1
    //    3 |   6    | 1                | 1             |  1
    //    4 |   1    | (nothing right)  | none          | -1
    //   -> [3, 3, 1, 1, -1].
    //   Identical to Next Greater Element with the comparison flipped from > to <,
    //   which is worth saying in an interview: the monotonic stack for this variant is
    //   the same code with the same single character changed.
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int[] nseBrute(int[] arr) {
        int n = arr.length;
        int[] res = new int[n];
        for (int i = 0; i < n; i++) {
            res[i] = -1;
            for (int j = i + 1; j < n; j++) {
                if (arr[j] < arr[i]) { res[i] = arr[j]; break; }
            }
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: monotonic increasing stack from the right
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Scanning from the right, I pop all stack values greater than or equal to the
    // ?    current one, since they can't be the next smaller for this or any element to the
    // ?    left. The remaining top is the answer, and then I push the current value. O(n)."
    //
    // * DRY RUN ([5, 7, 3, 6, 1]) right to left
    //   x=1 : ans -1 ; stack [1]
    //   x=6 : ans 1  ; stack [1, 6]
    //   x=3 : pop 6 ; ans 1 ; stack [1, 3]
    //   x=7 : ans 3  ; stack [1, 3, 7]
    //   x=5 : pop 7 ; ans 3 ; stack [1, 3, 5]
    //   -> [3, 3, 1, 1, -1]
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int[] nextSmaller(int[] arr) {
        int n = arr.length;
        int[] res = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = n - 1; i >= 0; i--) {
            while (!st.isEmpty() && st.peek() >= arr[i]) st.pop();
            res[i] = st.isEmpty() ? -1 : st.peek();
            st.push(arr[i]);
        }
        return res;
    }

    public static void main(String[] args) {
        int[] a = {5, 7, 3, 6, 1};
        System.out.println(Arrays.toString(nseBrute(a)) + " " + Arrays.toString(nextSmaller(a)));   // [3,3,1,1,-1] x2
    }
}
