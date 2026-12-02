package a2z.m12_stackqueue.implementation;

/**
 * =====================================================================================
 * #293 Implement stack using Linkedlist
 * https://takeuforward.org/practice/dsa/implement-stack-using-linkedlist
 * =====================================================================================
 *
 * PROBLEM
 *   LIFO stack using a singly linked list: push, pop, top, isEmpty.
 *     push(4), push(6), pop(), top(), isEmpty()  ->  [null, null, 6, 4, false]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "The HEAD of a singly linked list supports O(1) insert and delete, so the
 * head is the stack's top. push = insert at head, pop = delete head." No capacity limit,
 * at the cost of a pointer per element.
 * Complexity: all operations O(1).
 * =====================================================================================
 */
public class P293_StackUsingLinkedList {

    static class Node {
        int val;
        Node next;
        Node(int v, Node n) { val = v; next = n; }
    }

    // =================================================================================
    // * APPROACH — head of the list is the top of the stack
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a reference to the head node and a size. push creates a node whose next is
    // ?    the current head and makes it the new head. pop returns the head's value and moves
    // ?    head to head.next. top reads head.val. All O(1), with no capacity limit."
    //
    // * DRY RUN: push 4 -> 4 ; push 6 -> 6 -> 4 ; pop -> 6, head = 4 ; top -> 4
    // =================================================================================
    static class LinkedStack {
        private Node head;
        private int size;

        void push(int x) {
            head = new Node(x, head);                // new node becomes the top
            size++;
        }

        int pop() {
            if (head == null) throw new IllegalStateException("stack underflow");
            int x = head.val;
            head = head.next;                        // drop the top node
            size--;
            return x;
        }

        int top() {
            if (head == null) throw new IllegalStateException("empty");
            return head.val;
        }

        boolean isEmpty() { return head == null; }

        int size() { return size; }
    }

    public static void main(String[] args) {
        LinkedStack s = new LinkedStack();
        s.push(4);
        s.push(6);
        System.out.println(s.pop() + " " + s.top() + " " + s.isEmpty());   // 6 4 false
    }
}
