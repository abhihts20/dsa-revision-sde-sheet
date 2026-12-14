package a2z.m08_linkedlist.singlyfundamentals;

/**
 * =====================================================================================
 * #207 Search in Linked List
 * https://takeuforward.org/practice/dsa/search-in-linked-list
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if key appears in the list.
 *     Input : 9 -> 8 -> 7, key = 4  ->  Output: false
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "Linear search: a linked list has no random access, so even a SORTED linked list can't
 *  use binary search efficiently (finding the middle costs O(n)). O(n) is optimal."
 * =====================================================================================
 */
public class P207_SearchInLinkedList {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Iterative linear search
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk the list and return true as soon as a node's value equals the key; if I
    // ?    reach null, it isn't there. O(n) time, O(1) space."
    // * DRY RUN (key 4): 9 no, 8 no, 7 no, null -> false
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static boolean search(Node head, int key) {
        for (Node t = head; t != null; t = t.next) {
            if (t.val == key) return true;
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — Recursive search
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "search(null) is false; otherwise the current node matches or I search the rest."
    //
    // * DRY RUN (list = 9 -> 8 -> 7, key = 4)
    //   call          | node.val == 4 ? | then
    //   search(9)     | 9 != 4          | || recurses on node 8
    //     search(8)   | 8 != 4          | || recurses on node 7
    //       search(7) | 7 != 4          | || recurses on null
    //         search(null) -> false (base case)
    //   -> false, after visiting all three nodes.
    //   With key = 7 the last frame matches and returns true; because || short-circuits,
    //   a hit stops the recursion immediately rather than walking the rest of the list.
    //
    // * COMPLEXITY: Time O(n), Space O(n) recursion.
    // =================================================================================
    static boolean searchRecursive(Node node, int key) {
        if (node == null) return false;
        return node.val == key || searchRecursive(node.next, key);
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
        Node h = build(9, 8, 7);
        System.out.println("Iterative: " + search(h, 4) + " " + search(h, 8));                  // false true
        System.out.println("Recursive: " + searchRecursive(h, 4) + " " + searchRecursive(h, 7)); // false true
    }
}
