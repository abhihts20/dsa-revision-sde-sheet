package a2z.m12_stackqueue.implementation;

/**
 * =====================================================================================
 * #294 Implement queue using Linkedlist
 * https://takeuforward.org/practice/dsa/implement-queue-using-linkedlist
 * =====================================================================================
 *
 * PROBLEM
 *   FIFO queue using a singly linked list: push, pop, peek, isEmpty.
 *     push(4), push(6), peek(), pop(), isEmpty()  ->  [null, null, 4, 4, false]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Keep BOTH head and tail pointers. Enqueue at the tail (O(1) because I have
 * the tail), dequeue at the head (O(1)). Dequeuing at the tail of a singly list would
 * need O(n) to find the new tail, which is why the ends are assigned this way."
 * Edge case: after removing the last node, tail must be set to null too.
 * Complexity: all operations O(1).
 * =====================================================================================
 */
public class P294_QueueUsingLinkedList {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — head = front, tail = rear
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "push creates a node and links it after the tail, or makes it both head and tail if
    // ?    the queue is empty. pop takes the head's value and advances head; if head becomes
    // ?    null, I also reset tail to null. peek reads head.val. All O(1)."
    //
    // * DRY RUN: push 4 -> head=tail=4 ; push 6 -> 4 -> 6, tail=6 ; peek 4 ; pop 4 -> head=6
    // =================================================================================
    static class LinkedQueue {
        private Node head, tail;

        void push(int x) {
            Node n = new Node(x);
            if (tail == null) {
                head = tail = n;                     // first element
            } else {
                tail.next = n;                       // append at the rear
                tail = n;
            }
        }

        int pop() {
            if (head == null) throw new IllegalStateException("empty");
            int x = head.val;
            head = head.next;                        // remove from the front
            if (head == null) tail = null;           // queue became empty
            return x;
        }

        int peek() {
            if (head == null) throw new IllegalStateException("empty");
            return head.val;
        }

        boolean isEmpty() { return head == null; }
    }

    public static void main(String[] args) {
        LinkedQueue q = new LinkedQueue();
        q.push(4);
        q.push(6);
        System.out.println(q.peek() + " " + q.pop() + " " + q.isEmpty());   // 4 4 false
        System.out.println(q.pop() + " " + q.isEmpty());                    // 6 true
    }
}
