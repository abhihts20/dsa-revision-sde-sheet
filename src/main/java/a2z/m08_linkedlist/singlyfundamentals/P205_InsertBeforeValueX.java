package a2z.m08_linkedlist.singlyfundamentals;

/**
 * =====================================================================================
 * #205 Insertion before the value X in Linked List
 * https://takeuforward.org/practice/dsa/insertion-before-the-value-x-in-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Insert a node with value val just before the node whose value is X.
 *     Input : 3 -> 8 -> 5, X = 5, val = 4  ->  Output: 3 -> 8 -> 4 -> 5
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * KEY INSIGHT: "Look one step AHEAD. Stop at the node whose NEXT holds X; that node is
 * the predecessor I need to splice after. If the head itself holds X, it's a head
 * insertion."
 * Approaches: look-ahead walk (or a dummy node). Time O(n), Space O(1).
 * =====================================================================================
 */
public class P205_InsertBeforeValueX {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Look-ahead walk
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If the head has value X, the new node becomes the head. Otherwise I walk temp while
    // ?    temp.next exists, and when temp.next.val equals X, I splice the new node between
    // ?    temp and temp.next. If X isn't found, nothing changes. O(n)."
    //
    // * DRY RUN (3 -> 8 -> 5, X = 5, val = 4)
    //   temp=3: next is 8 ; temp=8: next is 5 == X -> new(4).next = 5 ; 8.next = 4
    //   -> 3 -> 8 -> 4 -> 5
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node insertBefore(Node head, int x, int val) {
        if (head == null) return null;
        if (head.val == x) {                         // insert before the head
            Node node = new Node(val);
            node.next = head;
            return node;
        }
        Node temp = head;
        while (temp.next != null) {
            if (temp.next.val == x) {                // temp is the predecessor of X
                Node node = new Node(val);
                node.next = temp.next;
                temp.next = node;
                break;
            }
            temp = temp.next;
        }
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — Dummy node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "With a dummy node, the head case disappears: walk prev from the dummy until
    // ?    prev.next holds X, splice, and return dummy.next."
    //
    // * DRY RUN (list = 3 -> 8 -> 5, X = 5, val = 4)
    //   dummy -> 3 -> 8 -> 5, prev starts at dummy.
    //   prev    | prev.next | prev.next.val == 5 ? | action
    //   dummy   |     3     | 3 != 5               | prev = node 3
    //   node 3  |     8     | 8 != 5               | prev = node 8
    //   node 8  |     5     | MATCH                | loop stops
    //   node = new Node(4); node.next = prev.next (node 5); prev.next = node
    //   -> 3 -> 8 -> 4 -> 5.
    //   Inserting BEFORE a value needs the node in front of the match, which a single
    //   pointer cannot see once it has arrived — hence either a look-ahead or, as
    //   here, a prev that trails by one. With X = 3 prev never moves off dummy and
    //   the insert lands before the head: 1 -> 3 -> 8 -> 5.
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node insertBeforeDummy(Node head, int x, int val) {
        Node dummy = new Node(0);
        dummy.next = head;
        Node prev = dummy;
        while (prev.next != null && prev.next.val != x) prev = prev.next;
        if (prev.next != null) {
            Node node = new Node(val);
            node.next = prev.next;
            prev.next = node;
        }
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
        System.out.println("Look-ahead: " + str(insertBefore(build(3, 8, 5), 5, 4)));       // 3 -> 8 -> 4 -> 5
        System.out.println("Dummy     : " + str(insertBeforeDummy(build(3, 8, 5), 3, 1)));  // 1 -> 3 -> 8 -> 5
    }
}
