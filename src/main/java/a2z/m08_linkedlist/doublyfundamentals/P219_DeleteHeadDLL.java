package a2z.m08_linkedlist.doublyfundamentals;

/**
 * =====================================================================================
 * #219 Delete head of Doubly Linked List
 * https://takeuforward.org/practice/dsa/delete-head-of-dll
 * =====================================================================================
 *
 * PROBLEM
 *   Remove the first node and return the new head.
 *     Input : 1 <-> 3 <-> 9  ->  Output: 3 <-> 9
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "New head = head.next. Crucial DLL detail: set newHead.prev = null, otherwise the new
 *  head still points back at the deleted node. O(1)."
 * =====================================================================================
 */
public class P219_DeleteHeadDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — advance head and clear the back link (O(1))
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If the list is empty or has one node, the result is empty. Otherwise the second
    // ?    node becomes the head. I must also clear its prev pointer, and clear the old
    // ?    head's next, so no references remain between them. Constant time."
    //
    // * DRY RUN (1 <-> 3 <-> 9): newHead = 3 ; 3.prev = null ; 1.next = null -> 3 <-> 9
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static Node deleteHead(Node head) {
        if (head == null || head.next == null) return null;
        Node newHead = head.next;
        newHead.prev = null;                         // don't point back to the deleted node
        head.next = null;
        return newHead;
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
        System.out.println(str(deleteHead(build(1, 3, 9))));   // 3 <-> 9
    }
}
