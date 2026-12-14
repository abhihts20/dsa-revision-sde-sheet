package a2z.m08_linkedlist.singlyfundamentals;

/**
 * =====================================================================================
 * #204 Insertion at the Kth position of Linked List
 * https://takeuforward.org/practice/dsa/insertion-at-the-kth-position-of-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Insert a node with value X so that it becomes the K-th node (1-based).
 *     Input : 10 -> 20 -> 30, X = 15, K = 2  ->  Output: 10 -> 15 -> 20 -> 30
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "To become node K, the new node must follow node K-1. Walk to node
 *    K-1, then: newNode.next = prev.next; prev.next = newNode. ORDER MATTERS. Doing it
 *    the other way round loses the rest of the list."
 * 2. K = 1 -> insert at head. K = length + 1 -> insert at tail (handled naturally).
 * 3. Approaches at a glance:
 *    | Approach        | Time | Space |
 *    |-----------------|------|-------|
 *    | Counter walk    | O(K) | O(1)  |
 *    | Dummy node      | O(K) | O(1)  |
 * =====================================================================================
 */
public class P204_InsertAtKthPosition {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Walk to node K-1 and splice
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If K is 1, it's a head insertion. Otherwise I walk to the (K-1)-th node. I first
    // ?    point the new node at prev.next, then point prev at the new node. If I did it in
    // ?    the opposite order, I'd lose the reference to the rest of the list. O(K) time."
    //
    // * DRY RUN (10 -> 20 -> 30, X = 15, K = 2)
    //   prev = node 1 (10) ; new(15).next = 20 ; 10.next = 15 -> 10 -> 15 -> 20 -> 30
    //
    // * COMPLEXITY: Time O(K), Space O(1).
    // =================================================================================
    static Node insertAtK(Node head, int x, int k) {
        if (k == 1) {
            Node node = new Node(x);
            node.next = head;
            return node;
        }
        Node prev = head;
        for (int i = 1; i < k - 1 && prev != null; i++) prev = prev.next;   // reach node K-1
        if (prev == null) return head;               // K too large (> length + 1)
        Node node = new Node(x);
        node.next = prev.next;                       // 1) new node points to old K-th node
        prev.next = node;                            // 2) K-1 points to new node
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — Dummy node (K = 1 needs no special case)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With a dummy before the head, the predecessor of position K is K-1 steps from the
    // ?    dummy for every K, including 1. Splice there and return dummy.next."
    //
    // * DRY RUN (list = 10 -> 20 -> 30, X = 15, K = 2)
    //   dummy -> 10 -> 20 -> 30, prev starts at dummy.
    //    i | prev before | prev after | note
    //    1 | dummy       |     10     | loop ends (i < 2 fails at i = 2)
    //   prev is node 10, the node that must precede the newcomer.
    //   node = new Node(15); node.next = prev.next (node 20); prev.next = node
    //   -> 10 -> 15 -> 20 -> 30.
    //   K = 1 is the case the dummy exists for: the loop body never runs, prev stays
    //   at dummy, and the same three lines put the new node before the old head
    //   (build(10,20,30) with X = 5, K = 1 gives 5 -> 10 -> 20 -> 30).
    //
    // * COMPLEXITY: Time O(K), Space O(1).
    // =================================================================================
    static Node insertAtKDummy(Node head, int x, int k) {
        Node dummy = new Node(0);
        dummy.next = head;
        Node prev = dummy;
        for (int i = 1; i < k && prev != null; i++) prev = prev.next;
        if (prev == null) return head;
        Node node = new Node(x);
        node.next = prev.next;
        prev.next = node;
        return dummy.next;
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
        System.out.println("Walk : " + str(insertAtK(build(10, 20, 30), 15, 2)));        // 10 -> 15 -> 20 -> 30
        System.out.println("Dummy: " + str(insertAtKDummy(build(10, 20, 30), 5, 1)));    // 5 -> 10 -> 20 -> 30
        System.out.println("Tail : " + str(insertAtK(build(10, 20, 30), 40, 4)));        // 10 -> 20 -> 30 -> 40
    }
}
