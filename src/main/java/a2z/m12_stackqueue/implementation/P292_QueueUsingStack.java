package a2z.m12_stackqueue.implementation;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #292 Implement Queue using Stack
 * https://takeuforward.org/practice/dsa/implement-queue-using-stack
 * =====================================================================================
 *
 * PROBLEM
 *   Implement a FIFO queue using two stacks.
 *     push(1), push(5), pop(), peek(), isEmpty()  ->  [null, null, 1, 5, false]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: keep elements in s1 in queue order by shuffling through s2 on EVERY push
 *    (push O(n), pop O(1)).
 * 2. Optimal (amortised): an INPUT stack and an OUTPUT stack. push -> input. pop/peek ->
 *    if output is empty, pour ALL of input into output (this reverses the order, so the
 *    oldest ends on top), then pop/peek output. Each element is moved at most once, so
 *    every operation is amortised O(1).
 * =====================================================================================
 */
public class P292_QueueUsingStack {

    // =================================================================================
    // * APPROACH 1 — Costly push: keep s1 always in queue order
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To push x, I move everything from s1 to s2, push x onto s1, and move everything
    // ?    back. Now the oldest element is on top of s1, so pop and peek are O(1), but every
    // ?    push is O(n)."
    //
    // * DRY RUN (push 1, push 5, then pop and peek; stacks written top-first)
    //   To make a stack behave like a queue, each new element is pushed onto an EMPTY
    //   s1 and the rest piled back on top, so the oldest element stays on top.
    //   operation | s1 drained into s2 | s1 after pushing x | s2 poured back | s1
    //   push(1)   | s1 empty, s2 = []  | [1]                | nothing        | [1]
    //   push(5)   | s2 = [1]           | [5]                | push 1         | [1, 5]
    //   pop()     | s1.pop() -> 1 (the oldest)              |                | [5]
    //   peek()    | s1.peek() -> 5                          |                | [5]
    //   isEmpty() | false
    //   1 came out first, so FIFO order holds. Every push shuffles the whole stack
    //   twice, making push O(n) and pop O(1); the amortised design instead lets
    //   elements accumulate and flips them only when a pop finds its stack empty,
    //   which gives O(1) per operation on average.
    //
    // =================================================================================
    static class CostlyPushQueue {
        private final Deque<Integer> s1 = new ArrayDeque<>(), s2 = new ArrayDeque<>();

        void push(int x) {
            while (!s1.isEmpty()) s2.push(s1.pop());
            s1.push(x);                              // x goes to the bottom
            while (!s2.isEmpty()) s1.push(s2.pop());
        }

        int pop() { return s1.pop(); }
        int peek() { return s1.peek(); }
        boolean isEmpty() { return s1.isEmpty(); }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: input/output stacks, amortised O(1)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I push new elements onto an input stack. For pop or peek, if the output stack is
    // ?    empty, I transfer everything from input to output. That reversal puts the oldest
    // ?    element on top of output. If output isn't empty, I just use its top. Each element
    // ?    is pushed and popped at most twice in total, so all operations are amortised O(1)."
    //
    // * DRY RUN: push 1, push 5 -> in [1,5] (5 on top)
    //   pop: out empty -> transfer -> out [5,1] (1 on top) -> pop 1
    //   peek: out not empty -> 5
    // =================================================================================
    static class AmortizedQueue {
        private final Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();

        void push(int x) { in.push(x); }

        int pop() {
            shift();
            return out.pop();
        }

        int peek() {
            shift();
            return out.peek();
        }

        boolean isEmpty() { return in.isEmpty() && out.isEmpty(); }

        private void shift() {
            if (out.isEmpty()) {
                while (!in.isEmpty()) out.push(in.pop());   // reverse -> oldest on top
            }
        }
    }

    public static void main(String[] args) {
        CostlyPushQueue a = new CostlyPushQueue();
        a.push(1); a.push(5);
        System.out.println(a.pop() + " " + a.peek() + " " + a.isEmpty());   // 1 5 false
        AmortizedQueue b = new AmortizedQueue();
        b.push(1); b.push(5);
        System.out.println(b.pop() + " " + b.peek() + " " + b.isEmpty());   // 1 5 false
    }
}
