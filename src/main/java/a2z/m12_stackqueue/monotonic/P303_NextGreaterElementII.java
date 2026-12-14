package a2z.m12_stackqueue.monotonic;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * #303 Next Greater Element - 2 (circular)
 * https://takeuforward.org/practice/dsa/next-greater-element---2
 * =====================================================================================
 *
 * PROBLEM
 *   Circular array: for each element, the next greater element moving clockwise, or -1.
 *     [1, 2, 1]  ->  [2, -1, 2]   (the last 1 wraps around to find 2)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Circularity = the array conceptually repeated twice. Iterate i from 2n-1
 * down to 0 using index i % n. The first pass (i >= n) only fills the stack with
 * candidates; answers are written only for i < n."
 * Approaches: brute O(n^2) with wrap-around scanning; monotonic stack over 2n, O(n).
 * =====================================================================================
 */
public class P303_NextGreaterElementII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: scan up to n-1 positions clockwise
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each i, I check the next n - 1 positions using (i + k) % n to wrap around, and
    // ?    take the first greater value. O(n^2)."
    //
    // * DRY RUN (arr = [1, 2, 1], circular)
    //   The index (i + k) % n wraps past the end, so each element can see the whole
    //   array once — k runs 1 .. n-1, which stops it from finding itself again.
    //    i | arr[i] | visits in order | first bigger | res[i]
    //    0 |   1    | arr[1]=2        | 2            |  2
    //    1 |   2    | arr[2]=1, arr[0]=1 | none      | -1
    //    2 |   1    | arr[0]=1, arr[1]=2 | 2         |  2
    //   -> [2, -1, 2]. Index 2 is the case that makes this circular: its answer lies
    //   at index 1, BEHIND it in the array, reached only by wrapping.
    //   ([5, 4, 3, 2, 1] gives [-1, 5, 5, 5, 5] — the maximum never finds anything,
    //   while everyone else wraps around to it.)
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int[] ngeCircularBrute(int[] arr) {
        int n = arr.length;
        int[] res = new int[n];
        for (int i = 0; i < n; i++) {
            res[i] = -1;
            for (int k = 1; k < n; k++) {
                int v = arr[(i + k) % n];
                if (v > arr[i]) { res[i] = v; break; }
            }
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: monotonic stack over a virtual doubled array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I pretend the array is concatenated with itself and run the standard
    // ?    next-greater-element stack from index 2n-1 down to 0, accessing arr[i % n]. While
    // ?    i >= n, I'm just preloading the stack with elements that will be 'to the right'
    // ?    after wrapping. For i < n, I record the answer. Each index of the doubled array is
    // ?    pushed and popped at most once: O(2n) = O(n)."
    //
    // * DRY RUN ([1, 2, 1], n = 3), i from 5 to 0
    //   i=5 (1): stack [] -> push 1               [1]
    //   i=4 (2): pop 1 -> push 2                  [2]
    //   i=3 (1): push 1                           [2,1]
    //   i=2 (1): pop 1 -> ans[2] = 2 -> push 1    [2,1]
    //   i=1 (2): pop 1, pop 2 -> ans[1] = -1      [2]
    //   i=0 (1): ans[0] = 2                        [2,1]
    //   -> [2, -1, 2]
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static int[] nextGreaterCircular(int[] arr) {
        int n = arr.length;
        int[] res = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 2 * n - 1; i >= 0; i--) {
            int x = arr[i % n];
            while (!st.isEmpty() && st.peek() <= x) st.pop();
            if (i < n) res[i] = st.isEmpty() ? -1 : st.peek();   // answer only in the real half
            st.push(x);
        }
        return res;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 1}, b = {5, 4, 3, 2, 1};
        System.out.println(Arrays.toString(ngeCircularBrute(a)) + " " + Arrays.toString(nextGreaterCircular(a)));   // [2,-1,2] x2
        System.out.println(Arrays.toString(nextGreaterCircular(b)));                                                 // [-1,5,5,5,5]
    }
}
