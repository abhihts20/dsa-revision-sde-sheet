package a2z.m08_linkedlist.singlyfundamentals;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #195 Traversal in Linked List
 * https://takeuforward.org/practice/dsa/traversal-in-linked-list
 * =====================================================================================
 *
 * PROBLEM
 *   Traverse a singly linked list and return its values in order.
 *     Input : 2 -> 9 -> 4  ->  Output: [2, 9, 4]
 *
 * -------------------------------------------------------------------------------------
 * LINKED LIST BASICS TO SAY IN AN INTERVIEW (applies to the whole module)
 * -------------------------------------------------------------------------------------
 *   - A node holds data + a reference (next) to the following node; the list is known
 *     only through its HEAD. The last node's next is null.
 *   - vs arrays: O(1) insert/delete at a known node (no shifting), but O(n) access by
 *     index (no random access) and extra memory per node for the pointer.
 *   - Golden rule: NEVER move `head` itself while traversing. Use a temp pointer,
 *     otherwise you lose the list.
 *
 * Approaches at a glance:
 *    | Approach    | Time | Space          |
 *    |-------------|------|----------------|
 *    | Iterative   | O(n) | O(1) extra     |
 *    | Recursive   | O(n) | O(n) stack     |
 * =====================================================================================
 */
public class P195_TraversalInLinkedList {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Iterative traversal with a temp pointer
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I start a pointer temp at head. While temp isn't null, I record temp.val and move
    // ?    temp to temp.next. I use a separate pointer so head still refers to the start of
    // ?    the list. O(n) time, O(1) extra space apart from the output."
    //
    // * DRY RUN (2 -> 9 -> 4)
    //   temp=2 -> [2] ; temp=9 -> [2,9] ; temp=4 -> [2,9,4] ; temp=null -> stop
    //
    // * COMPLEXITY: Time O(n), Space O(1) extra.
    // =================================================================================
    static List<Integer> traverse(Node head) {
        List<Integer> res = new ArrayList<>();
        Node temp = head;                            // never move head itself
        while (temp != null) {
            res.add(temp.val);                       // visit
            temp = temp.next;                        // advance
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — Recursive traversal
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Recursively: visit the current node, then traverse the rest of the list starting
    // ?    at node.next. The base case is null. It uses O(n) stack space, so it's riskier
    // ?    for very long lists."
    //
    // * DRY RUN (list = 2 -> 9 -> 4)
    //   call            | node.val | out after      | then recurses on
    //   traverse(2)     |    2     | [2]            | node 9
    //     traverse(9)   |    9     | [2, 9]         | node 4
    //       traverse(4) |    4     | [2, 9, 4]      | null
    //         traverse(null)       | returns at once (base case), unwinding begins
    //   -> [2, 9, 4]. The value is added BEFORE recursing, so the list comes back in
    //   order; adding it after the call would build it reversed.
    //
    // * COMPLEXITY: Time O(n), Space O(n) recursion.
    // =================================================================================
    static void traverseRecursive(Node node, List<Integer> out) {
        if (node == null) return;                    // end of list
        out.add(node.val);
        traverseRecursive(node.next, out);
    }

    // Helper: build a list from an array (used in main).
    static Node build(int... vals) {
        Node dummy = new Node(0), tail = dummy;
        for (int v : vals) {
            tail.next = new Node(v);
            tail = tail.next;
        }
        return dummy.next;
    }

    public static void main(String[] args) {
        Node head = build(2, 9, 4);
        System.out.println("Iterative: " + traverse(head));   // [2, 9, 4]
        List<Integer> out = new ArrayList<>();
        traverseRecursive(head, out);
        System.out.println("Recursive: " + out);              // [2, 9, 4]
    }
}
