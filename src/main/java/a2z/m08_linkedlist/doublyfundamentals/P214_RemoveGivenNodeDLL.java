package a2z.m08_linkedlist.doublyfundamentals;

/**
 * =====================================================================================
 * #214 Removing given node in Doubly Linked List
 * https://takeuforward.org/practice/dsa/removing-given-node-in-dll
 * =====================================================================================
 *
 * PROBLEM
 *   Given ONLY a reference to a node (never the head), unlink it.
 *     Input : 4 <-> 6 <-> 8, node = 6  ->  Output: 4 <-> 8
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "This is THE advantage of a DLL. node.prev gives the predecessor
 * directly, so deletion is O(1) with no traversal. (In a singly list, deleting a given
 * node needs the 'copy next value' trick or a traversal.)"
 * Since it's never the head, node.prev != null. It may be the tail (node.next == null).
 * Complexity: Time O(1), Space O(1).
 * =====================================================================================
 */
public class P214_RemoveGivenNodeDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — relink neighbours around the node (O(1))
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Let back = node.prev and front = node.next. back is never null because the node
    // ?    isn't the head. If front is null, the node is the tail, so I just set back.next =
    // ?    null. Otherwise I link back.next = front and front.prev = back. Then I clear the
    // ?    node's pointers. Constant time, which is why DLLs are used in LRU caches."
    //
    // * DRY RUN (4 <-> 6 <-> 8, node = 6): back = 4, front = 8 -> 4.next = 8, 8.prev = 4
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static void removeNode(Node node) {
        Node back = node.prev, front = node.next;
        if (front == null) {                         // node is the tail
            back.next = null;
        } else {
            back.next = front;
            front.prev = back;
        }
        node.prev = node.next = null;                // fully detach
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
        Node head = build(4, 6, 8);
        removeNode(head.next);                       // remove 6
        System.out.println(str(head));               // 4 <-> 8
        removeNode(head.next);                       // remove the tail 8
        System.out.println(str(head));               // 4
    }
}
