package a2z.m08_linkedlist.hard;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #239 Clone a LL with random and next pointer
 * https://takeuforward.org/practice/dsa/clone-a-ll-with-random-and-next-pointer
 * =====================================================================================
 *
 * PROBLEM
 *   Each node has next and random (any node or null). Build a DEEP copy whose random
 *   pointers refer to the corresponding NEW nodes.
 *     [[7,null],[13,0],[11,4],[10,2],[1,0]]  (value, random index)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. The difficulty: "When copying node X, X.random may point to a node whose copy
 *    doesn't exist yet. I need a way to go from an original node to its copy."
 * 2. Progression:
 *    - HashMap original -> copy: two passes (create copies, then wire next/random).
 *      O(n) time, O(n) space.
 *    - Optimal: interleave copies INSIDE the original list (A -> A' -> B -> B' ...).
 *      Then the copy of X.random is X.random.next. Three passes: insert, set randoms,
 *      separate. O(n) time, O(1) extra space.
 * 3. Approaches at a glance:
 *    | Approach              | Time | Space |
 *    |-----------------------|------|-------|
 *    | HashMap old -> new    | O(n) | O(n)  |
 *    | Interleaving (3 pass) | O(n) | O(1)  |
 * =====================================================================================
 */
public class P239_CloneListRandomPointer {

    static class Node {
        int val;
        Node next, random;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — HashMap from original node to its copy
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "In a first pass I create a copy of every node and store original -> copy in a
    // ?    HashMap. In a second pass, for each original X, I set copy(X).next = copy(X.next)
    // ?    and copy(X).random = copy(X.random) by looking them up in the map; null maps to
    // ?    null. O(n) time and O(n) space for the map."
    //
    // * DRY RUN: map {7->7', 13->13', 11->11', 10->10', 1->1'} ;
    //   13'.random = map[13.random = 7] = 7' ; 11'.random = map[1] = 1' ...
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static Node copyRandomListMap(Node head) {
        Map<Node, Node> map = new HashMap<>();
        for (Node t = head; t != null; t = t.next) map.put(t, new Node(t.val));   // pass 1
        for (Node t = head; t != null; t = t.next) {                              // pass 2
            Node c = map.get(t);
            c.next = map.get(t.next);                // get(null) -> null
            c.random = map.get(t.random);
        }
        return map.get(head);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: interleave copies, set randoms, separate
    // =================================================================================
    // ? INTUITION
    // ?   Step 1: insert each copy right after its original: A -> A' -> B -> B' -> ...
    // ?   Step 2: for each original X: X'.random = (X.random == null) ? null : X.random.next
    // ?           (the node right after any original is its copy).
    // ?   Step 3: unweave: restore the original next pointers and link copies together.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To avoid the map, I place each copy immediately after its original, so the
    // ?    mapping original -> copy is just original.next. First pass: insert copies. Second
    // ?    pass: for each original X, set X.next.random = X.random.next, or null. Third pass:
    // ?    separate the two lists, restoring each original's next and linking the copies
    // ?    into their own list. O(n) time and O(1) extra space besides the output."
    //
    // * DRY RUN (1 -> 2 with 1.random = 2, 2.random = 1)
    //   step 1: 1 -> 1' -> 2 -> 2'
    //   step 2: 1'.random = 1.random.next = 2' ; 2'.random = 2.random.next = 1'
    //   step 3: originals 1 -> 2 ; copies 1' -> 2'
    //
    // * COMPLEXITY: Time O(3n), Space O(1) extra.
    // =================================================================================
    static Node copyRandomList(Node head) {
        if (head == null) return null;
        for (Node t = head; t != null; t = t.next.next) {        // 1) interleave copies
            Node c = new Node(t.val);
            c.next = t.next;
            t.next = c;
        }
        for (Node t = head; t != null; t = t.next.next) {        // 2) wire random pointers
            t.next.random = (t.random == null) ? null : t.random.next;
        }
        Node dummy = new Node(0), tail = dummy;
        for (Node t = head; t != null; t = t.next) {             // 3) separate the lists
            Node c = t.next;
            t.next = c.next;                         // restore original link
            tail.next = c;                           // append copy
            tail = c;
        }
        return dummy.next;
    }

    // Builds from [value, randomIndex] pairs (randomIndex -1 = null).
    static Node build(int[][] spec) {
        Node[] nodes = new Node[spec.length];
        for (int i = 0; i < spec.length; i++) nodes[i] = new Node(spec[i][0]);
        for (int i = 0; i < spec.length; i++) {
            if (i + 1 < spec.length) nodes[i].next = nodes[i + 1];
            if (spec[i][1] >= 0) nodes[i].random = nodes[spec[i][1]];
        }
        return nodes.length == 0 ? null : nodes[0];
    }

    static String str(Node h) {
        StringBuilder sb = new StringBuilder();
        for (Node t = h; t != null; t = t.next) {
            sb.append("[").append(t.val).append(",").append(t.random == null ? "null" : t.random.val).append("]");
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        int[][] spec = {{7, -1}, {13, 0}, {11, 4}, {10, 2}, {1, 0}};
        Node orig = build(spec);
        Node c1 = copyRandomListMap(orig), c2 = copyRandomList(orig);
        System.out.println("Original   : " + str(orig));
        System.out.println("Map copy   : " + str(c1) + "  deep=" + (c1 != orig && c1.next.random != orig));
        System.out.println("Interleave : " + str(c2) + "  deep=" + (c2 != orig && c2.next.random != orig));
    }
}
