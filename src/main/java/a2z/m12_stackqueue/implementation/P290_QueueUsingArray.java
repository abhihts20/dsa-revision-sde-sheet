package a2z.m12_stackqueue.implementation;

/**
 * =====================================================================================
 * #290 Implement Queue using Arrays
 * https://takeuforward.org/practice/dsa/implement-queue-using-arrays
 * =====================================================================================
 *
 * PROBLEM
 *   Implement a FIFO queue backed by an array: push(x), pop(), peek(), isEmpty().
 *     push(2), push(7), peek(), pop(), isEmpty()  ->  [null, null, 2, 2, false]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Naive version: front/rear indices that only move forward. Slots freed at the front
 *    are never reused, so the queue reports full even when it's empty.
 * 2. Optimal: CIRCULAR buffer: indices wrap with % capacity, and a size counter tells
 *    empty from full.
 * 3. Complexity: all operations O(1).
 * =====================================================================================
 */
public class P290_QueueUsingArray {

    // =================================================================================
    // * APPROACH 1 — Naive linear array queue (wastes space)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "The simplest version keeps front and rear indices into an array. push writes at
    // ?    rear++, pop reads at front++. The problem: once rear reaches the end, I can't push
    // ?    any more even if I've popped elements, because those front slots are never reused."
    //
    // * DRY RUN (LinearQueue of capacity 5)
    //   front and rear both start at 0 and only ever move RIGHT; [front, rear) is the
    //   live window.
    //   operation | arr           | front | rear | note
    //   push(2)   | [2, _, _, _, _] |  0  |  1   |
    //   push(7)   | [2, 7, _, _, _] |  0  |  2   |
    //   peek()    | arr[front] = 2  |  0  |  2   |
    //   pop()     | returns 2       |  1  |  2   | cell 0 is now dead space
    //   isEmpty() | front == rear ? 1 == 2 -> false
    //   The flaw the name warns about: after 5 pushes and 5 pops, front == rear == 5,
    //   the queue is empty, yet push() throws "queue full" because rear has hit the
    //   end — all 5 cells are unreachable. Wrapping rear around with % capacity, as
    //   the circular version does, is what reclaims them.
    //
    // =================================================================================
    static class LinearQueue {
        private final int[] arr;
        private int front = 0, rear = 0;             // [front, rear) holds the elements

        LinearQueue(int cap) { arr = new int[cap]; }

        void push(int x) {
            if (rear == arr.length) throw new IllegalStateException("queue full (space at front is wasted)");
            arr[rear++] = x;
        }

        int pop() {
            if (isEmpty()) throw new IllegalStateException("empty");
            return arr[front++];
        }

        int peek() {
            if (isEmpty()) throw new IllegalStateException("empty");
            return arr[front];
        }

        boolean isEmpty() { return front == rear; }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: circular array queue
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I treat the array as circular. 'start' is the index of the front element and 'size'
    // ?    the number of elements. push writes at (start + size) % cap; pop reads at start
    // ?    and moves start = (start + 1) % cap. The size counter distinguishes an empty queue
    // ?    from a full one, since start and end coincide in both cases. All O(1), and every
    // ?    slot gets reused."
    //
    // * DRY RUN (cap 3): push 2 -> [2,_,_] start0 size1 ; push 7 -> [2,7,_] size2 ;
    //   peek -> 2 ; pop -> 2, start=1 size1 ; push 4, push 9 -> 9 wraps to index 0
    // =================================================================================
    static class CircularQueue {
        private final int[] arr;
        private int start = 0, size = 0;

        CircularQueue(int cap) { arr = new int[cap]; }

        void push(int x) {
            if (size == arr.length) throw new IllegalStateException("queue full");
            arr[(start + size) % arr.length] = x;    // write at the logical end, wrapping
            size++;
        }

        int pop() {
            if (isEmpty()) throw new IllegalStateException("empty");
            int x = arr[start];
            start = (start + 1) % arr.length;        // front moves forward, wrapping
            size--;
            return x;
        }

        int peek() {
            if (isEmpty()) throw new IllegalStateException("empty");
            return arr[start];
        }

        boolean isEmpty() { return size == 0; }
    }

    public static void main(String[] args) {
        LinearQueue lq = new LinearQueue(5);
        lq.push(2);
        lq.push(7);
        System.out.println(lq.peek() + " " + lq.pop() + " " + lq.isEmpty());   // 2 2 false
        CircularQueue q = new CircularQueue(3);
        q.push(2);
        q.push(7);
        System.out.print(q.peek() + " " + q.pop() + " " + q.isEmpty());         // 2 2 false
        q.push(4);
        q.push(9);                                                             // wraps around
        System.out.println(" -> " + q.pop() + " " + q.pop() + " " + q.pop());  // 7 4 9
    }
}
