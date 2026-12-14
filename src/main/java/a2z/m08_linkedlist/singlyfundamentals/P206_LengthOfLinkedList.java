package a2z.m08_linkedlist.singlyfundamentals;

/**
 * =====================================================================================
 * #206 Find the length of the Linked List
 * https://takeuforward.org/practice/dsa/find-the-length-of-the-linked-list
 * =====================================================================================
 *
 * PROBLEM
 *   Return the number of nodes.
 *     Input : 9 -> 8 -> 7  ->  Output: 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * "No length field is stored, so I must traverse: O(n). Iterative is O(1) space;
 *  recursive is length(node) = 1 + length(node.next), with O(n) stack."
 * =====================================================================================
 */
public class P206_LengthOfLinkedList {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Iterative count
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk a pointer from head to null, incrementing a counter at each node. O(n)
    // ?    time, O(1) space."
    // * DRY RUN (9 -> 8 -> 7): count 1, 2, 3 -> 3
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int length(Node head) {
        int cnt = 0;
        for (Node t = head; t != null; t = t.next) cnt++;
        return cnt;
    }

    // =================================================================================
    // * APPROACH 2 — Recursive count
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "length(null) = 0; length(node) = 1 + length(node.next)."
    //
    // * DRY RUN (list = 9 -> 8 -> 7)
    //   The additions happen on the way BACK out, once the base case is reached.
    //   call            | returns
    //   length(9)       | 1 + length(8)
    //     length(8)     | 1 + length(7)
    //       length(7)   | 1 + length(null)
    //         length(null) -> 0
    //   unwinding: 1 + 0 = 1, then 1 + 1 = 2, then 1 + 2 = 3
    //   -> 3. Each node costs one stack frame, so a million-node list would overflow
    //   the stack where the iterative count would not.
    //
    // * COMPLEXITY: Time O(n), Space O(n) recursion.
    // =================================================================================
    static int lengthRecursive(Node node) {
        if (node == null) return 0;
        return 1 + lengthRecursive(node.next);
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
        System.out.println("Iterative: " + length(h));           // 3
        System.out.println("Recursive: " + lengthRecursive(h));  // 3
    }
}
