package a2z.m08_linkedlist.singlyfundamentals;

/**
 * =====================================================================================
 * #199 Deletion of the tail of Linked List
 * https://takeuforward.org/practice/dsa/deletion-of-the-tail-of-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Delete the last node and return the head.
 *     Input : 6 -> 2 -> 8  ->  Output: 6 -> 2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "In a SINGLY linked list I can't step backward, so to remove the tail I
 *    must stop at the SECOND-LAST node (the one whose next.next is null) and cut its next
 *    pointer. That needs a traversal: O(n)."
 * 2. Edge cases: empty list -> null; single node -> null (the tail IS the head).
 * 3. Approaches at a glance:
 *    | Approach                        | Time | Space      |
 *    |---------------------------------|------|------------|
 *    | Walk to second-last (iterative) | O(n) | O(1)       |
 *    | Recursive                       | O(n) | O(n) stack |
 * =====================================================================================
 */
public class P199_DeleteTail {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Iterative: stop at the second-last node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If the list has zero or one node, the result is empty. Otherwise I walk temp until
    // ?    temp.next.next is null; temp is then the second-last node. I set temp.next = null,
    // ?    which drops the tail. O(n) time, O(1) space."
    //
    // * DRY RUN (6 -> 2 -> 8)
    //   temp=6: 6.next.next = 8 (not null) -> temp=2
    //   temp=2: 2.next.next = null -> stop ; 2.next = null -> 6 -> 2
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node deleteTail(Node head) {
        if (head == null || head.next == null) return null;  // 0 or 1 node
        Node temp = head;
        while (temp.next.next != null) temp = temp.next;     // reach second-last node
        temp.next = null;                                    // cut off the tail
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — Recursive
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Recursively, deleteTail(node) returns the list starting at node without its last
    // ?    element: if node is the last node, return null; otherwise set node.next =
    // ?    deleteTail(node.next) and return node."
    //
    // * DRY RUN (list = 6 -> 2 -> 8)
    //   call          | node | node.next == null ? | returns      | effect
    //   delete(6)     |  6   | no (next is 2)      | node 6       | 6.next = delete(2)
    //     delete(2)   |  2   | no (next is 8)      | node 2       | 2.next = delete(8)
    //       delete(8) |  8   | YES -> it's the tail| null         | 2.next = null
    //   unwinding: 2.next = null, then 6.next = 2 (unchanged)
    //   -> 6 -> 2. Each frame reattaches whatever its callee returns, so the only
    //   pointer that actually changes is the second-to-last one.
    //
    // * COMPLEXITY: Time O(n), Space O(n) recursion.
    // =================================================================================
    static Node deleteTailRecursive(Node node) {
        if (node == null || node.next == null) return null;  // this node is the tail
        node.next = deleteTailRecursive(node.next);
        return node;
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
        System.out.println("Iterative: " + str(deleteTail(build(6, 2, 8))));           // 6 -> 2
        System.out.println("Recursive: " + str(deleteTailRecursive(build(6, 2, 8))));  // 6 -> 2
    }
}
