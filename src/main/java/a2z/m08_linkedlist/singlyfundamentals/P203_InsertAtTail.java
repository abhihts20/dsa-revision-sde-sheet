package a2z.m08_linkedlist.singlyfundamentals;

/**
 * =====================================================================================
 * #203 Insertion at the tail of Linked List
 * https://takeuforward.org/practice/dsa/insertion-at-the-tail-of-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Insert a node with value X at the end and return the head.
 *     Input : 5 -> 6, X = 9  ->  Output: 5 -> 6 -> 9
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "Walk to the last node (whose next is null) and attach the new node.
 *    O(n) because there's no tail pointer. If we maintained a tail reference it would
 *    be O(1), which is how Java's LinkedList does it."
 * 2. Edge case: empty list -> the new node is the head.
 * 3. Approaches at a glance:
 *    | Approach         | Time | Space      |
 *    |------------------|------|------------|
 *    | Walk to the tail | O(n) | O(1)       |
 *    | Recursive        | O(n) | O(n) stack |
 * =====================================================================================
 */
public class P203_InsertAtTail {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Iterative: walk to the last node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If the list is empty, the new node is the head. Otherwise I walk temp until
    // ?    temp.next is null, which is the last node, and set temp.next to the new node.
    // ?    O(n) time, O(1) space."
    //
    // * DRY RUN (5 -> 6, X = 9): temp=5 -> temp=6 (next null) -> 6.next = 9
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node insertAtTail(Node head, int x) {
        Node node = new Node(x);
        if (head == null) return node;               // empty list
        Node temp = head;
        while (temp.next != null) temp = temp.next;  // reach the last node
        temp.next = node;
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — Recursive
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Recursively: inserting at the tail of an empty list returns the new node;
    // ?    otherwise node.next = insert(node.next, x) and I return node."
    //
    // * DRY RUN (list = 5 -> 6, X = 9)
    //   call             | node | node == null ? | returns        | effect on unwind
    //   insert(5)        |  5   | no             | node 5         | 5.next = insert(6)
    //     insert(6)      |  6   | no             | node 6         | 6.next = insert(null)
    //       insert(null) | null | YES            | new Node(9)    | 6.next = node 9
    //   -> 5 -> 6 -> 9. The base case is where the new node is created, so an empty
    //   list (head == null) returns the new node directly and becomes a 1-node list —
    //   the head-change case needs no separate branch.
    //
    // * COMPLEXITY: Time O(n), Space O(n) recursion.
    // =================================================================================
    static Node insertAtTailRecursive(Node node, int x) {
        if (node == null) return new Node(x);
        node.next = insertAtTailRecursive(node.next, x);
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
        System.out.println("Iterative: " + str(insertAtTail(build(5, 6), 9)));            // 5 -> 6 -> 9
        System.out.println("Recursive: " + str(insertAtTailRecursive(build(5, 6), 9)));   // 5 -> 6 -> 9
    }
}
