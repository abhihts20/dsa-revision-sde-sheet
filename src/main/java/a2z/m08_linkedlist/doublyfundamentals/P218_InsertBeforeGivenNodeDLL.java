package a2z.m08_linkedlist.doublyfundamentals;

/**
 * =====================================================================================
 * #218 Insert before given node in Doubly Linked List
 * https://takeuforward.org/practice/dsa/insert-before-given-node-in-dll
 * =====================================================================================
 *
 * PROBLEM
 *   Given only a reference to a node (never the head), insert value X right before it.
 *     Input : 1 <-> 3 <-> 9, node = 9, X = 5  ->  Output: 1 <-> 3 <-> 5 <-> 9
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "node.prev is the predecessor (never null since node isn't the head), so the splice is
 *  O(1): back <-> new <-> node."
 * =====================================================================================
 */
public class P218_InsertBeforeGivenNodeDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — O(1) splice using node.prev
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Because the list is doubly linked, the given node already knows its predecessor.
    // ?    I create the new node with prev = node.prev and next = node, then set
    // ?    node.prev.next = new node and node.prev = new node. No traversal: O(1)."
    //
    // * DRY RUN (1 <-> 3 <-> 9, node = 9, X = 5)
    //   back = 3 ; new(5).prev = 3, new.next = 9 ; 3.next = 5 ; 9.prev = 5
    //
    // * COMPLEXITY: Time O(1), Space O(1).
    // =================================================================================
    static void insertBefore(Node node, int x) {
        Node back = node.prev;
        Node nn = new Node(x);
        nn.prev = back;
        nn.next = node;
        back.next = nn;
        node.prev = nn;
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
        Node head = build(1, 3, 9);
        insertBefore(head.next.next, 5);             // before 9
        System.out.println(str(head));               // 1 <-> 3 <-> 5 <-> 9
    }
}
