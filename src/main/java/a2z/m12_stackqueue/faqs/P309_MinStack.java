package a2z.m12_stackqueue.faqs;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #309 Implement Min Stack
 * https://takeuforward.org/practice/dsa/implement-min-stack
 * =====================================================================================
 *
 * PROBLEM
 *   Design a stack supporting push, pop, top and getMin, ALL in O(1).
 *     push(5), push(2), push(8), getMin(), pop(), pop(), getMin()
 *     -> [null, null, null, 2, null, null, 5]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    - Store PAIRS (value, minSoFar) on one stack: O(1) ops, O(2n) space.
 *    - Optimal space: store a single long per element plus one `min` variable, ENCODING
 *      the previous minimum whenever a new minimum is pushed:
 *        push x < min : push 2x - min (a value < x, a "flag"), then min = x
 *        pop top < min: it was encoded; restore min = 2*min - top
 *        top()        : if top < min, the real value is min; else top
 * 2. Why 2x - min works: if x < min then 2x - min = x + (x - min) < x = new min, so an
 *    encoded entry is always smaller than the current min, which identifies it. And
 *    2*newMin - encoded = 2x - (2x - oldMin) = oldMin recovers the previous minimum.
 * 3. Approaches at a glance:
 *    | Approach                 | Time  | Space |
 *    |--------------------------|-------|-------|
 *    | Stack of (val, min) pairs| O(1)  | O(2n) |
 *    | Encoded values + min var | O(1)  | O(n)  |
 * =====================================================================================
 */
public class P309_MinStack {

    // =================================================================================
    // * APPROACH 1 — Pairs: each entry remembers the minimum at that time
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Each stack entry stores the value and the minimum of the stack up to and
    // ?    including that entry: min(value, previous entry's min). getMin just reads the top
    // ?    entry's min. Pop removes both together, so the previous minimum is restored
    // ?    automatically. All O(1), with twice the memory."
    //
    // * DRY RUN: push 5 -> (5,5) ; push 2 -> (2,2) ; push 8 -> (8,2) ; getMin 2 ;
    //   pop, pop -> top (5,5) ; getMin 5
    // =================================================================================
    static class PairMinStack {
        private final Deque<long[]> st = new ArrayDeque<>();

        void push(int x) {
            long mn = st.isEmpty() ? x : Math.min(x, st.peek()[1]);
            st.push(new long[]{x, mn});
        }

        void pop() { st.pop(); }
        int top() { return (int) st.peek()[0]; }
        int getMin() { return (int) st.peek()[1]; }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL space: encoding trick with a single min variable
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To avoid storing the minimum with every element, I keep one variable min. When I
    // ?    push a value smaller than min, I store 2*x - min instead of x and set min = x. That
    // ?    stored value is guaranteed to be less than the new min, which flags it as encoded.
    // ?    When I pop a flagged value, I know the min is changing back, and the old min is
    // ?    2*min - stored. top returns min if the top is flagged, otherwise the top itself. I
    // ?    use longs to avoid overflow in 2*x - min. All operations are O(1) with a single
    // ?    stack."
    //
    // * DRY RUN: push 5 -> st [5], min 5
    //          push 2 -> 2 < 5 -> store 2*2-5 = -1, min 2   st [5, -1]
    //          push 8 -> 8 >= 2 -> store 8                    st [5, -1, 8]
    //          getMin -> 2
    //          pop 8 (normal) ; pop -1 (-1 < min 2 -> encoded) -> min = 2*2 - (-1) = 5
    //          getMin -> 5
    // =================================================================================
    static class EncodedMinStack {
        private final Deque<Long> st = new ArrayDeque<>();
        private long min;

        void push(int val) {
            long x = val;
            if (st.isEmpty()) {
                st.push(x);
                min = x;
            } else if (x < min) {
                st.push(2 * x - min);                // encoded: smaller than the new min
                min = x;
            } else {
                st.push(x);
            }
        }

        void pop() {
            long top = st.pop();
            if (top < min) min = 2 * min - top;      // popped an encoded value: restore old min
        }

        int top() {
            long top = st.peek();
            return (int) (top < min ? min : top);    // encoded top means real value = min
        }

        int getMin() { return (int) min; }
    }

    public static void main(String[] args) {
        PairMinStack a = new PairMinStack();
        a.push(5); a.push(2); a.push(8);
        System.out.print(a.getMin() + " ");
        a.pop(); a.pop();
        System.out.println(a.getMin());                       // 2 5
        EncodedMinStack b = new EncodedMinStack();
        b.push(5); b.push(2); b.push(8);
        System.out.print(b.getMin() + " ");
        b.pop(); b.pop();
        System.out.println(b.getMin() + " top=" + b.top());   // 2 5 top=5
    }
}
