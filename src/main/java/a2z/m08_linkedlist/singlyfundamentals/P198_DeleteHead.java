package a2z.m08_linkedlist.singlyfundamentals;

/**
 * =====================================================================================
 * #198 Deletion of the head of LL
 * https://takeuforward.org/practice/dsa/deletion-of-the-head-of-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Delete the first node of a singly linked list and return the new head.
 *     Input : 6 -> 2 -> 8  ->  Output: 2 -> 8
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "The second node becomes the new head. No traversal needed: O(1).
 *    This is the main advantage of linked lists over arrays, where removing index 0
 *    shifts everything in O(n)."
 * 2. Edge case: empty list -> return null.
 * 3. Java note: no manual free; the old head is garbage-collected once unreachable.
 *    (In C++ you'd `delete` it.) Setting old.next = null is optional hygiene.
 * Complexity: Time O(1), Space O(1).
 * =====================================================================================
 */
public class P198_DeleteHead {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — move head one step forward (optimal; only one approach makes sense)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If the list is empty I return null. Otherwise the new head is head.next. I
    // ?    detach the old head by clearing its next pointer, which isn't strictly needed in
    // ?    Java, and return the new head. Constant time."
    //
    // * DRY RUN (6 -> 2 -> 8): old = 6, head = 2, old.next = null -> 2 -> 8
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static Node deleteHead(Node head) {
        if (head == null) return null;               // nothing to delete
        Node newHead = head.next;                    // second node becomes the head
        head.next = null;                            // detach old head (GC will reclaim it)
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
        System.out.println(str(deleteHead(build(6, 2, 8))));   // 2 -> 8
        System.out.println(str(deleteHead(build(5))));         // (empty)
    }
}
