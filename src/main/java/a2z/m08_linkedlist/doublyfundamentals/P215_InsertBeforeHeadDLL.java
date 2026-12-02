package a2z.m08_linkedlist.doublyfundamentals;

/**
 * =====================================================================================
 * #215 Insert node before head in Doubly Linked List
 * https://takeuforward.org/practice/dsa/insert-node-before-head-in-dll
 * =====================================================================================
 *
 * PROBLEM
 *   Insert value X before the head and return the new head.
 *     Input : 2 <-> 4, X = 9  ->  Output: 9 <-> 2 <-> 4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "New node: next = head, prev = null. Old head's prev = new node. Return the new node.
 *  O(1). Empty list: the new node is the whole list."
 * =====================================================================================
 */
public class P215_InsertBeforeHeadDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — link both directions with the old head (O(1))
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I create the node, point its next at the current head, and if the head exists I
    // ?    set head.prev to the new node, which is the backward link. The new node is the
    // ?    new head. Constant time."
    //
    // * DRY RUN (2 <-> 4, X = 9): 9.next = 2 ; 2.prev = 9 -> 9 <-> 2 <-> 4
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static Node insertBeforeHead(Node head, int x) {
        Node node = new Node(x);
        node.next = head;                            // forward link
        if (head != null) head.prev = node;          // backward link
        return node;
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
        System.out.println(str(insertBeforeHead(build(2, 4), 9)));   // 9 <-> 2 <-> 4
        System.out.println(str(insertBeforeHead(null, 9)));          // 9
    }
}
