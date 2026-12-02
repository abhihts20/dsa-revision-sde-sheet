package a2z.m08_linkedlist.doublyfundamentals;

/**
 * =====================================================================================
 * #211 Convert Array to Doubly Linked List
 * https://takeuforward.org/practice/dsa/convert-array-to-dll
 * =====================================================================================
 *
 * PROBLEM
 *   Build a doubly linked list from an array and return its head.
 *     Input : [7, 3, 5]  ->  Output: 7 <-> 3 <-> 5
 *
 * -------------------------------------------------------------------------------------
 * DLL BASICS TO SAY IN AN INTERVIEW (applies to #211-#220, #240-#242)
 * -------------------------------------------------------------------------------------
 *   - Each node has prev AND next. The head's prev is null and the tail's next is null.
 *   - Pros: traverse both ways; delete a GIVEN node in O(1) (no need to find its
 *     predecessor). Cons: extra pointer per node; every insert/delete must fix up to
 *     4 links.
 *   - Checklist for every DLL operation: "Did I update prev.next, next.prev, and the
 *     new node's own prev and next?"
 *
 * Approach: keep a "back" pointer to the last created node; link each new node to it
 * in both directions. Time O(n), Space O(n) for the list.
 * =====================================================================================
 */
public class P211_ArrayToDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH — iterative build with a tail ("back") pointer (optimal)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I create the head from arr[0] and keep a pointer 'back' to the last node built.
    // ?    For each next value I create a node whose prev is back, set back.next to it, and
    // ?    advance back. Each element is linked in O(1), so O(n) overall."
    //
    // * DRY RUN ([7, 3, 5])
    //   head = 7, back = 7
    //   3: node.prev = 7, 7.next = 3, back = 3
    //   5: node.prev = 3, 3.next = 5, back = 5      -> 7 <-> 3 <-> 5
    //
    // * COMPLEXITY: Time O(n), Space O(n) (the list itself).
    // =================================================================================
    static Node arrayToDll(int[] arr) {
        if (arr.length == 0) return null;
        Node head = new Node(arr[0]);
        Node back = head;                            // last node built so far
        for (int i = 1; i < arr.length; i++) {
            Node node = new Node(arr[i]);
            node.prev = back;                        // backward link
            back.next = node;                        // forward link
            back = node;
        }
        return head;
    }

    // Builds a DLL from an array (used by main and by #211 itself).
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
        System.out.println(str(arrayToDll(new int[]{7, 3, 5})));   // 7 <-> 3 <-> 5
    }
}
