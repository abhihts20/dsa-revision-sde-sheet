package a2z.m08_linkedlist.singlyfundamentals;

/**
 * =====================================================================================
 * #202 Insertion at the head of Linked List
 * https://takeuforward.org/practice/dsa/insertion-at-the-head-of-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Insert a node with value X at the front and return the new head.
 *     Input : 5 -> 6, X = 1  ->  Output: 1 -> 5 -> 6
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Create the node, point its next to the current head, and it becomes the
 * new head. O(1), versus O(n) for inserting at index 0 of an array. Works for an empty
 * list too, where head is null."
 * Complexity: Time O(1), Space O(1).
 * =====================================================================================
 */
public class P202_InsertAtHead {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — new node points to the old head (optimal)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I create a node with value X, set its next to the current head, and return it as
    // ?    the new head. If the list was empty, next is null and the new node is the only
    // ?    node. Constant time."
    //
    // * DRY RUN (5 -> 6, X = 1): node(1).next = 5 -> head = 1 -> 1 -> 5 -> 6
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static Node insertAtHead(Node head, int x) {
        Node node = new Node(x);
        node.next = head;                            // link before the old head
        return node;                                 // new head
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
        System.out.println(str(insertAtHead(build(5, 6), 1)));   // 1 -> 5 -> 6
        System.out.println(str(insertAtHead(null, 1)));          // 1
    }
}
