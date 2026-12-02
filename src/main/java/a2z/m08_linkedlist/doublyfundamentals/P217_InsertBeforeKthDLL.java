package a2z.m08_linkedlist.doublyfundamentals;

/**
 * =====================================================================================
 * #217 Insert node before (kth node) in Doubly Linked List
 * https://takeuforward.org/practice/dsa/insert-node-before-kth-node-in-dll
 * =====================================================================================
 *
 * PROBLEM
 *   Insert value X just before the K-th node (1-based) and return the head.
 *     Input : 2 <-> 4 <-> 8, X = 5, K = 3  ->  Output: 2 <-> 4 <-> 5 <-> 8
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. K = 1 -> insert before head (new head).
 * 2. Otherwise walk to the K-th node (target); back = target.prev; splice
 *    back <-> new <-> target.
 * Complexity: Time O(K), Space O(1).
 * =====================================================================================
 */
public class P217_InsertBeforeKthDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — locate the K-th node and splice before it
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If K is 1, the new node becomes the head. Otherwise I walk to the K-th node,
    // ?    take its prev as back, and insert between back and the target: the new node's
    // ?    prev is back and next is the target, then back.next and target.prev point to the
    // ?    new node. O(K)."
    //
    // * DRY RUN (2 <-> 4 <-> 8, X = 5, K = 3)
    //   target = 8, back = 4 -> 4 <-> 5 <-> 8 -> 2 <-> 4 <-> 5 <-> 8
    //
    // * COMPLEXITY: Time O(K), Space O(1).
    // =================================================================================
    static Node insertBeforeKth(Node head, int x, int k) {
        if (k == 1) {                                // before the head
            Node node = new Node(x);
            node.next = head;
            if (head != null) head.prev = node;
            return node;
        }
        Node target = head;
        for (int cnt = 1; target != null && cnt < k; cnt++) target = target.next;
        if (target == null) return head;             // K out of range
        Node back = target.prev;
        Node node = new Node(x);
        node.prev = back;
        node.next = target;
        back.next = node;
        target.prev = node;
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
        System.out.println(str(insertBeforeKth(build(2, 4, 8), 5, 3)));   // 2 <-> 4 <-> 5 <-> 8
        System.out.println(str(insertBeforeKth(build(2, 4, 8), 1, 1)));   // 1 <-> 2 <-> 4 <-> 8
    }
}
