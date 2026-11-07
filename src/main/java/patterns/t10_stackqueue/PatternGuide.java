package patterns.t10_stackqueue;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * =====================================================================================
 * PATTERN GUIDE — STACK & QUEUE (monotonic structures)
 * =====================================================================================
 *
 * | # | Pattern                          | Signal                                                  |
 * |---|----------------------------------|---------------------------------------------------------|
 * | 1 | Monotonic stack (next greater / | "next/previous greater or smaller element", "how many  |
 * |   | smaller)                         | days until warmer", spans, histogram areas              |
 * | 2 | Contribution technique           | "sum over ALL subarrays of min/max": count, for each    |
 * |   |                                  | element, the subarrays where it's the min (prev/next    |
 * |   |                                  | smaller)                                                |
 * | 3 | Monotonic stack for lexicographic| "remove k digits", "smallest subsequence with distinct  |
 * |   | greedy                           | letters": pop larger tops while later copies exist      |
 * | 4 | Monotonic deque                  | sliding-window max/min ; shortest subarray with sum >= K|
 * |   |                                  | (with negatives) using prefix sums                      |
 * | 5 | Stack for expression evaluation  | calculators, RPN, nested structures                    |
 *
 * MONOTONIC STACK INVARIANT: the stack holds indices whose values are in
 * decreasing (or increasing) order. When a new element breaks the order, everything it
 * pops has just found its "next greater/smaller" = the new element. Each index is pushed
 * and popped once: O(n).
 *
 * WHERE THESE APPEAR IN THE SHEET: #302-#318 (NGE, asteroid, subarray minimums/ranges,
 *   remove k digits, sliding window max, trapping water, histogram, stock span),
 *   #296-#301 expression conversions.
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Daily Temperatures                       -> next greater (distance)
 *   Q02 Remove Duplicate Letters                 -> monotonic stack + lexicographic greedy
 *   Q03 Basic Calculator II                      -> stack evaluation with precedence
 *   Q04 Shortest Subarray with Sum at Least K    -> monotonic deque on prefix sums
 *   Q05 Car Fleet                                -> sort + monotonic stack of arrival times
 * =====================================================================================
 */
public class PatternGuide {

    // =================================================================================
    // PATTERN 1 — NEXT GREATER ELEMENT (indices), right-to-left or left-to-right
    // =================================================================================
    // Left-to-right version: the stack keeps indices still waiting for a greater value.
    // =================================================================================
    static int[] nextGreater(int[] a) {
        int[] res = new int[a.length];
        Arrays.fill(res, -1);
        Deque<Integer> st = new ArrayDeque<>();      // indices with decreasing values
        for (int i = 0; i < a.length; i++) {
            while (!st.isEmpty() && a[st.peek()] < a[i]) res[st.pop()] = a[i];   // a[i] answers them
            st.push(i);
        }
        return res;
    }

    // =================================================================================
    // PATTERN 4 — SLIDING WINDOW MAXIMUM with a monotonic deque
    // =================================================================================
    // The deque holds indices with DECREASING values ; the front is the window max.
    // Pop the back while it's <= the new value (it can never be a max again) ; pop the
    // front if it left the window.
    // =================================================================================
    static int[] windowMax(int[] a, int k) {
        int[] res = new int[a.length - k + 1];
        Deque<Integer> dq = new ArrayDeque<>();
        for (int i = 0; i < a.length; i++) {
            while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.pollLast();
            dq.addLast(i);
            if (dq.peekFirst() <= i - k) dq.pollFirst();
            if (i >= k - 1) res[i - k + 1] = a[dq.peekFirst()];
        }
        return res;
    }

    // =================================================================================
    // PATTERN 2 — CONTRIBUTION: sum of subarray minimums
    // =================================================================================
    // a[i] is the min of (i - prevLess) * (nextLessOrEqual - i) subarrays. Strict on one
    // side and non-strict on the other, so equal values aren't double counted.
    // =================================================================================
    static long sumSubarrayMins(int[] a) {
        int n = a.length;
        int[] left = new int[n], right = new int[n];
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && a[st.peek()] >= a[i]) st.pop();
            left[i] = st.isEmpty() ? i + 1 : i - st.peek();
            st.push(i);
        }
        st.clear();
        for (int i = n - 1; i >= 0; i--) {
            while (!st.isEmpty() && a[st.peek()] > a[i]) st.pop();
            right[i] = st.isEmpty() ? n - i : st.peek() - i;
            st.push(i);
        }
        long sum = 0;
        for (int i = 0; i < n; i++) sum += (long) a[i] * left[i] * right[i];
        return sum;
    }

    public static void main(String[] args) {
        System.out.println(Arrays.toString(nextGreater(new int[]{2, 1, 2, 4, 3})));      // [4, 2, 4, -1, -1]
        System.out.println(Arrays.toString(windowMax(new int[]{1, 3, -1, -3, 5, 3, 6, 7}, 3)));   // [3, 3, 5, 5, 6, 7]
        System.out.println(sumSubarrayMins(new int[]{3, 1, 2, 4}));                      // 17
    }
}
