package a2z.m07_recursion.implementation;

import java.util.Stack;

/**
 * =====================================================================================
 * #175 Reverse a Stack
 * https://takeuforward.org/practice/dsa/reverse-a-stack
 * =====================================================================================
 *
 * PROBLEM
 *   Reverse a stack IN PLACE using recursion and only push/pop/peek/isEmpty: no loops,
 *   no extra data structures.
 *     Input : stack (bottom -> top) = [1, 2, 3]  ->  Output: [3, 2, 1]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Without restrictions: pop everything into a queue/array and push back, O(n) time,
 *    O(n) extra space. The point of the problem is to use the CALL STACK as the storage.
 * 2. KEY INSIGHT (two recursive functions):
 *    - reverse(st): pop the top x, reverse the rest recursively, then insert x at the
 *      BOTTOM.
 *    - insertAtBottom(st, x): if empty push x; else pop top t, insertAtBottom(x), push t.
 * 3. Approaches at a glance:
 *    | Approach                           | Time   | Space            |
 *    |------------------------------------|--------|------------------|
 *    | Auxiliary array (not allowed)      | O(n)   | O(n) heap        |
 *    | Recursion + insertAtBottom         | O(n^2) | O(n) call stack  |
 * =====================================================================================
 */
public class P175_ReverseStack {

    // =================================================================================
    // * APPROACH 1 — (For comparison) auxiliary array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If extra structures were allowed, I'd pop everything into a list and push them
    // ?    back in the same order, which reverses the stack in O(n). The problem forbids
    // ?    that, so I'll use recursion's call stack to hold the elements instead."
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static void reverseWithArray(Stack<Integer> st) {
        java.util.List<Integer> tmp = new java.util.ArrayList<>();
        while (!st.isEmpty()) tmp.add(st.pop());     // top first
        for (int x : tmp) st.push(x);                // old top ends up at the bottom
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL under the constraints: recursion + insertAtBottom
    // =================================================================================
    // ? INTUITION
    // ?   reverse([1,2,3] with 3 on top):
    // ?     pop 3 -> reverse([1,2]) -> [2,1] -> insertAtBottom(3) -> [3,2,1]
    // ?   insertAtBottom works by popping everything above the bottom, pushing x, and
    // ?   pushing the popped items back on the way out of the recursion.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I write two recursive functions. reverse pops the top element, recursively
    // ?    reverses the remaining stack, and then places the popped element at the bottom.
    // ?    insertAtBottom does that: if the stack is empty, push the element; otherwise pop
    // ?    the top, recursively insert at the bottom, and push the popped element back.
    // ?    The call stack holds the elements temporarily. Each insertAtBottom is O(n) and
    // ?    it's called n times, so O(n^2) time and O(n) recursion depth."
    //
    // * DRY RUN (bottom -> top: [1, 2, 3])
    //   reverse: pop 3 ; reverse: pop 2 ; reverse: pop 1 ; reverse(empty) returns
    //     insertAtBottom(1) on []          -> [1]
    //   insertAtBottom(2) on [1]: pop 1, push 2, push 1 -> [2, 1]
    //   insertAtBottom(3) on [2,1]: pop 1, pop 2, push 3, push 2, push 1 -> [3, 2, 1]
    //
    // * COMPLEXITY: Time O(n^2), Space O(n) call stack.
    // =================================================================================
    static void reverse(Stack<Integer> st) {
        if (st.isEmpty()) return;                    // base case
        int top = st.pop();                          // hold the top in this call frame
        reverse(st);                                 // reverse the remaining stack
        insertAtBottom(st, top);                     // old top goes to the bottom
    }

    private static void insertAtBottom(Stack<Integer> st, int x) {
        if (st.isEmpty()) {
            st.push(x);                              // reached the bottom
            return;
        }
        int t = st.pop();                            // remove the element above
        insertAtBottom(st, x);
        st.push(t);                                  // put it back on top of x
    }

    public static void main(String[] args) {
        Stack<Integer> a = new Stack<>(), b = new Stack<>();
        for (int x : new int[]{1, 2, 3}) { a.push(x); b.push(x); }
        reverseWithArray(a);
        reverse(b);
        System.out.println("Array    : " + a);   // [3, 2, 1] (printed bottom -> top)
        System.out.println("Recursion: " + b);   // [3, 2, 1]
    }
}
