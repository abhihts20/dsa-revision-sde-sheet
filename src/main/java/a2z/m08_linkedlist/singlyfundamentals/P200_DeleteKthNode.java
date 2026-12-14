package a2z.m08_linkedlist.singlyfundamentals;

/**
 * =====================================================================================
 * #200 Deletion of the Kth element of Linked List
 * https://takeuforward.org/practice/dsa/deletion-of-the-kth-element-of-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Delete the k-th node (1-based) and return the head.
 *     Input : 4 -> 7 -> 1 -> 9, k = 3  ->  Output: 4 -> 7 -> 9
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. KEY INSIGHT: "To unlink node k I need its PREDECESSOR (node k-1):
 *    prev.next = prev.next.next."
 * 2. Special case k = 1 (no predecessor) -> return head.next. A DUMMY node before head
 *    removes this special case: everything gets a predecessor.
 * 3. k > length -> list unchanged.
 * 4. Approaches at a glance:
 *    | Approach                        | Time | Space |
 *    |---------------------------------|------|-------|
 *    | Count + track prev (Striver)    | O(k) | O(1)  |
 *    | Dummy node                      | O(k) | O(1)  |
 * =====================================================================================
 */
public class P200_DeleteKthNode {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Walk with a counter, remembering the previous node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If k is 1 I simply return head.next. Otherwise I walk with temp and prev, counting
    // ?    nodes. When the count reaches k, temp is the node to delete, so I set prev.next =
    // ?    temp.next to bypass it. If the list ends first, k was too large and I return the
    // ?    list unchanged. O(k) time, O(1) space."
    //
    // * DRY RUN (4 -> 7 -> 1 -> 9, k = 3)
    //   cnt=1 temp=4 prev=null ; cnt=2 temp=7 prev=4 ; cnt=3 temp=1 prev=7 -> 7.next = 9
    //   -> 4 -> 7 -> 9
    //
    // * COMPLEXITY: Time O(k), Space O(1).
    // =================================================================================
    static Node deleteKth(Node head, int k) {
        if (head == null) return null;
        if (k == 1) return head.next;                // removing the head
        int cnt = 0;
        Node temp = head, prev = null;
        while (temp != null) {
            cnt++;
            if (cnt == k) {
                prev.next = temp.next;               // bypass the k-th node
                temp.next = null;
                break;
            }
            prev = temp;
            temp = temp.next;
        }
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — Dummy node (no special case for the head)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A cleaner version puts a dummy node before the head. Then the k-th node's
    // ?    predecessor is reached by moving k-1 steps from the dummy, including when k is 1,
    // ?    where the predecessor is the dummy itself. I relink and return dummy.next."
    //
    // * DRY RUN (list = 4 -> 7 -> 1 -> 9, k = 3)
    //   dummy -> 4 -> 7 -> 1 -> 9, and prev starts at dummy.
    //    i | prev before | prev after | note
    //    1 | dummy       |     4      | walking to node k-1 = node 2
    //    2 | 4           |     7      | loop ends (i < 3 fails at i = 3)
    //   prev is now node 7, i.e. node k-1. prev.next is node 1, the k-th node.
    //   prev.next = prev.next.next -> 7.next = 9
    //   -> 4 -> 7 -> 9, and dummy.next is still node 4, which is returned as the head.
    //   The dummy earns its keep at k = 1: prev stays at dummy, so deleting the head
    //   is the same two lines as deleting anything else, with no special case.
    //
    // * COMPLEXITY: Time O(k), Space O(1).
    // =================================================================================
    static Node deleteKthDummy(Node head, int k) {
        Node dummy = new Node(0);
        dummy.next = head;
        Node prev = dummy;
        for (int i = 1; i < k && prev != null; i++) prev = prev.next;   // stop at node k-1
        if (prev != null && prev.next != null) prev.next = prev.next.next;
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
        System.out.println("Counter: " + str(deleteKth(build(4, 7, 1, 9), 3)));       // 4 -> 7 -> 9
        System.out.println("Dummy  : " + str(deleteKthDummy(build(4, 7, 1, 9), 1)));  // 7 -> 1 -> 9
    }
}
