package a2z.m08_linkedlist.doublyfundamentals;

/**
 * =====================================================================================
 * #216 Insert node before tail in Doubly Linked List
 * https://takeuforward.org/practice/dsa/insert-node-before-tail-in-dll
 * =====================================================================================
 *
 * PROBLEM
 *   Insert value X just before the LAST node.
 *     Input : 2 <-> 4 <-> 8, X = 6  ->  Output: 2 <-> 4 <-> 6 <-> 8
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Walk to the tail; back = tail.prev. Splice: back <-> new <-> tail (4 link updates).
 * 2. Edge case: single-node list -> "before tail" == "before head", so the new node
 *    becomes the head.
 * Complexity: Time O(n) to find the tail, Space O(1).
 * =====================================================================================
 */
public class P216_InsertBeforeTailDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — walk to the tail and splice before it
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If there's only one node, inserting before the tail is the same as inserting
    // ?    before the head. Otherwise I walk to the tail and take back = tail.prev. The new
    // ?    node gets prev = back and next = tail; then back.next = new node and tail.prev =
    // ?    new node. Four pointer updates. O(n) to reach the tail."
    //
    // * DRY RUN (2 <-> 4 <-> 8, X = 6)
    //   tail = 8, back = 4 ; new(6).prev = 4, new.next = 8 ; 4.next = 6 ; 8.prev = 6
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node insertBeforeTail(Node head, int x) {
        if (head == null) return new Node(x);
        if (head.next == null) {                     // single node: new head
            Node node = new Node(x);
            node.next = head;
            head.prev = node;
            return node;
        }
        Node tail = head;
        while (tail.next != null) tail = tail.next;
        Node back = tail.prev;
        Node node = new Node(x);
        node.prev = back;                            // new node's own links
        node.next = tail;
        back.next = node;                            // neighbours point to it
        tail.prev = node;
        return head;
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
        System.out.println(str(insertBeforeTail(build(2, 4, 8), 6)));   // 2 <-> 4 <-> 6 <-> 8
        System.out.println(str(insertBeforeTail(build(2), 1)));         // 1 <-> 2
    }
}
