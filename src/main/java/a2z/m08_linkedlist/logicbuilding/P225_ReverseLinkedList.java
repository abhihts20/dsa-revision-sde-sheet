package a2z.m08_linkedlist.logicbuilding;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #225 Reverse a LL
 * https://takeuforward.org/practice/dsa/reverse-a-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Reverse a singly linked list and return the new head.
 *     Input : 1 -> 2 -> 3  ->  Output: 3 -> 2 -> 1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW (one of the most-asked LL questions)
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Stack of values: O(n) space and it changes data. Iterative three
 *    pointers: O(1) space. Recursive: elegant, O(n) stack."
 * 2. KEY INSIGHT (iterative): "Walk the list and flip each next pointer to point
 *    backward. Before flipping, save the next node, or you lose the rest of the list.
 *    Three pointers: prev, cur, next."
 * 3. KEY INSIGHT (recursive): "Reverse everything after head; then head.next is the LAST
 *    node of the reversed part, so do head.next.next = head and head.next = null."
 * 4. Approaches at a glance:
 *    | Approach             | Time | Space        |
 *    |----------------------|------|--------------|
 *    | Stack of values      | O(2n)| O(n)         |
 *    | Iterative 3 pointers | O(n) | O(1)         |
 *    | Recursive            | O(n) | O(n) stack   |
 * =====================================================================================
 */
public class P225_ReverseLinkedList {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: push values to a stack, rewrite
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I push every value onto a stack, then traverse again, popping values into the
    // ?    nodes. Values come out reversed. O(n) time, O(n) space, and it changes data
    // ?    instead of links."
    //
    // * DRY RUN (list = 1 -> 2 -> 3)
    //   First pass pushes every value, so the stack ends up with the last value on top:
    //    node | push | stack (top first)
    //     1   |  1   | [1]
    //     2   |  2   | [2, 1]
    //     3   |  3   | [3, 2, 1]
    //   Second pass walks the same nodes and pops into them:
    //    node | pop | node.val becomes
    //     1   |  3  | 3
    //     2   |  2  | 2
    //     3   |  1  | 1
    //   -> 3 -> 2 -> 1. Two passes and O(n) stack, and again only the values moved —
    //   the pointer-reversal approach actually reverses the list and uses O(1) space.
    //
    // * COMPLEXITY: Time O(2n), Space O(n).
    // =================================================================================
    static Node reverseByStack(Node head) {
        Deque<Integer> st = new ArrayDeque<>();
        for (Node t = head; t != null; t = t.next) st.push(t.val);
        for (Node t = head; t != null; t = t.next) t.val = st.pop();
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: iterative pointer reversal
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep prev = null and cur = head. In each step I save next = cur.next, point
    // ?    cur.next back to prev, then move prev to cur and cur to next. When cur becomes
    // ?    null, prev is the old tail, which is the new head. Every link is flipped once:
    // ?    O(n) time, O(1) space."
    //
    // * DRY RUN (1 -> 2 -> 3)
    //   prev | cur | next | after flip
    //   null |  1  |  2   | 1 -> null
    //    1   |  2  |  3   | 2 -> 1
    //    2   |  3  | null | 3 -> 2
    //    3   | null       -> return 3 : 3 -> 2 -> 1
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node reverse(Node head) {
        Node prev = null, cur = head;
        while (cur != null) {
            Node next = cur.next;                    // save the rest of the list
            cur.next = prev;                         // flip the link
            prev = cur;                              // advance prev
            cur = next;                              // advance cur
        }
        return prev;                                 // new head
    }

    // =================================================================================
    // * APPROACH 3 — Recursive
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Recursively: if the list is empty or has one node, it's already reversed. Else I
    // ?    reverse the sublist starting at head.next, which returns the new head. Now
    // ?    head.next is the last node of that reversed part, so I make it point back to
    // ?    head with head.next.next = head, and cut head.next = null. O(n) time, O(n)
    // ?    stack."
    //
    // * DRY RUN (1 -> 2 -> 3)
    //   rev(3) returns 3
    //   rev(2): 2.next(3).next = 2 ; 2.next = null   -> 3 -> 2
    //   rev(1): 1.next(2).next = 1 ; 1.next = null   -> 3 -> 2 -> 1
    //
    // * COMPLEXITY: Time O(n), Space O(n) recursion.
    // =================================================================================
    static Node reverseRecursive(Node head) {
        if (head == null || head.next == null) return head;
        Node newHead = reverseRecursive(head.next);  // reverse the rest
        head.next.next = head;                       // the node after head now points back
        head.next = null;
        return newHead;
    }

    static Node build(int... vals) {
        Node dummy = new Node(0), t = dummy;
        for (int v : vals) { t.next = new Node(v); t = t.next; }
        return dummy.next;
    }

    static String str(Node h) {
        StringBuilder sb = new StringBuilder();
        for (Node t = h; t != null; t = t.next) sb.append(t.val).append(t.next != null ? " -> " : "");
        return sb.length() == 0 ? "(empty)" : sb.toString();
    }

    public static void main(String[] args) {
        System.out.println("Stack    : " + str(reverseByStack(build(1, 2, 3))));     // 3 -> 2 -> 1
        System.out.println("Iterative: " + str(reverse(build(1, 2, 3))));            // 3 -> 2 -> 1
        System.out.println("Recursive: " + str(reverseRecursive(build(1, 2, 3))));   // 3 -> 2 -> 1
    }
}
