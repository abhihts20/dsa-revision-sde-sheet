package a2z.m08_linkedlist.doublyfundamentals;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * #220 Reverse a Doubly Linked List
 * https://takeuforward.org/practice/dsa/reverse-a-doubly-linked-list
 * =====================================================================================
 *
 * PROBLEM
 *   Reverse a DLL in place and return the new head.
 *     Input : 1 <-> 2 <-> 3 <-> 4  ->  Output: 4 <-> 3 <-> 2 <-> 1
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: push all VALUES on a stack and rewrite them in a second pass,
 *    O(n) time and O(n) space, and it changes data rather than links. Optimal: swap
 *    prev and next of every node in one pass, O(n) time and O(1) space."
 * 2. KEY INSIGHT: "Reversing a DLL = swapping each node's prev and next pointers. The old
 *    tail becomes the new head."
 * 3. Approaches at a glance:
 *    | Approach              | Time | Space |
 *    |-----------------------|------|-------|
 *    | Stack of values       | O(2n)| O(n)  |
 *    | Swap prev/next links  | O(n) | O(1)  |
 * =====================================================================================
 */
public class P220_ReverseDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: stack of values, rewrite data
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First pass: push every value onto a stack. Second pass: walk the list again and
    // ?    overwrite each node's value with stack.pop(). Values come out in reverse. O(n)
    // ?    time but O(n) extra space, and interviewers usually want links changed, not data."
    // * DRY RUN: stack [1,2,3,4] -> rewrite 4,3,2,1
    // * COMPLEXITY: Time O(2n), Space O(n).
    // =================================================================================
    static Node reverseByValues(Node head) {
        Deque<Integer> st = new ArrayDeque<>();
        for (Node t = head; t != null; t = t.next) st.push(t.val);
        for (Node t = head; t != null; t = t.next) t.val = st.pop();
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: swap prev and next of every node
    // =================================================================================
    // ? INTUITION
    // ?   For each node, swap its prev and next. Since "next" is now the old prev, move
    // ?   forward using the OLD next, which is now stored in cur.prev. The last node
    // ?   processed (old tail) is the new head.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk the list with cur. For each node I swap its prev and next pointers. After
    // ?    the swap, the original next is in cur.prev, so I move cur = cur.prev. I remember
    // ?    the last node I processed; that's the old tail and becomes the new head. One
    // ?    pass, O(n) time, O(1) space."
    //
    // * DRY RUN (1 <-> 2 <-> 3)
    //   cur=1: prev/next (null,2) -> (2,null) ; last=1 ; cur = 1.prev = 2
    //   cur=2: (1,3) -> (3,1) ; last=2 ; cur = 3
    //   cur=3: (2,null) -> (null,2) ; last=3 ; cur = null
    //   new head = 3 -> 3 <-> 2 <-> 1
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node reverse(Node head) {
        Node cur = head, last = null;
        while (cur != null) {
            Node tmp = cur.prev;                     // swap prev and next
            cur.prev = cur.next;
            cur.next = tmp;
            last = cur;                              // candidate new head
            cur = cur.prev;                          // old next is now in prev
        }
        return last;
    }

    // Builds a DLL from an array (used by main).
    static Node build(int... vals) {
        Node head = null, tail = null;
        for (int v : vals) {
            Node n = new Node(v);
            if (head == null) head = n;
            else { tail.next = n; n.prev = tail; }
            tail = n;
        }
        return head;
    }

    // Prints forward and verifies prev links by walking backward from the tail.
    static String str(Node h) {
        if (h == null) return "(empty)";
        StringBuilder sb = new StringBuilder();
        Node t = h, last = null;
        for (; t != null; last = t, t = t.next) sb.append(t.val).append(t.next != null ? " <-> " : "");
        StringBuilder back = new StringBuilder();
        for (Node b = last; b != null; b = b.prev) back.append(b.val).append(b.prev != null ? "," : "");
        return sb + "   (backward: " + back + ")";
    }

    public static void main(String[] args) {
        System.out.println("Values: " + str(reverseByValues(build(1, 2, 3, 4))));   // 4 <-> 3 <-> 2 <-> 1
        System.out.println("Links : " + str(reverse(build(1, 2, 3, 4))));           // 4 <-> 3 <-> 2 <-> 1
    }
}
