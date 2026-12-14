package a2z.m12_stackqueue.implementation;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * =====================================================================================
 * #291 Implement Stack using Queue
 * https://takeuforward.org/practice/dsa/implement-stack-using-queue
 * =====================================================================================
 *
 * PROBLEM
 *   Implement a LIFO stack using queue operations only.
 *     push(1), push(5), pop(), top(), isEmpty()  ->  [null, null, 5, 1, false]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Two ways to make the queue's FRONT behave like the stack's TOP:
 *    - Two queues: on push, put x into an empty q2, move everything from q1 behind it,
 *      then swap. push O(n), pop O(1).
 *    - One queue (optimal space): push x, then ROTATE the previous size elements from the
 *      front to the back, so x comes to the front. push O(n), pop/top O(1).
 * 2. (Alternative trade-off: push O(1), pop O(n) by rotating at pop time.)
 * =====================================================================================
 */
public class P291_StackUsingQueue {

    // =================================================================================
    // * APPROACH 1 — Two queues (costly push)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep the newest element at the front of q1. To push x, I add x to the empty q2,
    // ?    move all of q1 into q2 behind it, then swap q1 and q2. Now q1's front is the
    // ?    newest element, so pop and top just read the front. push O(n), the rest O(1)."
    //
    // * DRY RUN (push 1, push 5, then pop and top)
    //   The trick is to park the newcomer in the EMPTY queue, then pour the old
    //   contents in behind it, so the newest element ends up at the front — where a
    //   queue's poll() can reach it.
    //   operation | q2 is built as   | after the swap          | note
    //   push(1)   | [1], q1 empty    | q1 = [1],    q2 = []    |
    //   push(5)   | [5] then drain   | q1 = [5, 1], q2 = []    | 5 is now at the front
    //             | q1 behind it:    |                         |
    //             | [5, 1]           |                         |
    //   pop()     | q1.poll() -> 5   | q1 = [1]                | LIFO order, as wanted
    //   top()     | q1.peek() -> 1   | q1 = [1]                |
    //   isEmpty() | false
    //   Cost: push moves every existing element (O(n)) while pop and top are O(1) —
    //   the opposite trade from the costly-pop design, and the one to pick when pops
    //   outnumber pushes.
    //
    // =================================================================================
    static class TwoQueueStack {
        private Queue<Integer> q1 = new ArrayDeque<>(), q2 = new ArrayDeque<>();

        void push(int x) {
            q2.add(x);                               // newest first in q2
            while (!q1.isEmpty()) q2.add(q1.poll()); // older elements behind it
            Queue<Integer> t = q1; q1 = q2; q2 = t;  // swap roles
        }

        int pop() { return q1.poll(); }
        int top() { return q1.peek(); }
        boolean isEmpty() { return q1.isEmpty(); }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (space): one queue with rotation on push
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With a single queue: push x at the back, then rotate size - 1 times, polling from
    // ?    the front and adding to the back. After that, x is at the front, and the queue
    // ?    front is always the stack top. push O(n), pop/top/isEmpty O(1), only one queue."
    //
    // * DRY RUN: push 1 -> [1] ; push 5 -> [1,5] -> rotate 1: [5,1] ; pop -> 5 ; top -> 1
    // =================================================================================
    static class OneQueueStack {
        private final Queue<Integer> q = new ArrayDeque<>();

        void push(int x) {
            q.add(x);
            for (int i = 0; i < q.size() - 1; i++) q.add(q.poll());   // bring x to the front
        }

        int pop() { return q.poll(); }
        int top() { return q.peek(); }
        boolean isEmpty() { return q.isEmpty(); }
    }

    public static void main(String[] args) {
        TwoQueueStack a = new TwoQueueStack();
        a.push(1); a.push(5);
        System.out.println(a.pop() + " " + a.top() + " " + a.isEmpty());   // 5 1 false
        OneQueueStack b = new OneQueueStack();
        b.push(1); b.push(5);
        System.out.println(b.pop() + " " + b.top() + " " + b.isEmpty());   // 5 1 false
    }
}
