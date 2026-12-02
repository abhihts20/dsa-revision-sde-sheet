package a2z.m08_linkedlist.doublyfundamentals;

/**
 * =====================================================================================
 * #212 Delete Tail of Doubly Linked List
 * https://takeuforward.org/practice/dsa/delete-tail-of-dll
 * =====================================================================================
 *
 * PROBLEM
 *   Remove the last node and return the head.
 *     Input : 7 <-> 3 <-> 5  ->  Output: 7 <-> 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Walk to the tail; its prev is the new tail. Set newTail.next = null and tail.prev =
 *  null. O(n) to reach the tail (O(1) if a tail pointer were maintained). Edge cases:
 *  empty list or a single node -> null."
 * =====================================================================================
 */
public class P212_DeleteTailDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — walk to the tail, detach it via its prev
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If the list has zero or one node, the result is empty. Otherwise I walk to the
    // ?    last node. Unlike a singly list, I don't need the second-last while walking,
    // ?    because tail.prev gives it to me. I cut both links: newTail.next = null and
    // ?    tail.prev = null. O(n) time, O(1) space."
    //
    // * DRY RUN (7 <-> 3 <-> 5): tail = 5, newTail = 3 ; 3.next = null ; 5.prev = null
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node deleteTail(Node head) {
        if (head == null || head.next == null) return null;
        Node tail = head;
        while (tail.next != null) tail = tail.next;  // go to the last node
        Node newTail = tail.prev;
        newTail.next = null;                         // forward link removed
        tail.prev = null;                            // backward link removed
        return head;
    }

    // Builds a DLL from an array (used by main and by #211 itself).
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
        System.out.println(str(deleteTail(build(7, 3, 5))));   // 7 <-> 3
        System.out.println(str(deleteTail(build(7))));         // (empty)
    }
}
