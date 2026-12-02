package a2z.m08_linkedlist.medium;

/**
 * =====================================================================================
 * #228 Delete the middle node in LL
 * https://takeuforward.org/practice/dsa/delete-the-middle-node-in-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Delete the middle node: the (floor(n/2) + 1)-th node (1-based).
 *     Input : 1 -> 2 -> 3 -> 4  ->  Output: 1 -> 2 -> 4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. To delete the middle I need the node BEFORE it.
 * 2. KEY INSIGHT (one pass): "Give fast a HEAD START of one extra hop: slow = head,
 *    fast = head.next.next. Then when fast hits the end, slow stops one node before the
 *    middle."
 * 3. Edge case: single node -> empty list.
 * 4. Approaches at a glance:
 *    | Approach                      | Time   | Space |
 *    |-------------------------------|--------|-------|
 *    | Count, walk to node n/2       | O(1.5n)| O(1)  |
 *    | Slow/fast with head start     | O(n/2) | O(1)  |
 * =====================================================================================
 */
public class P228_DeleteMiddleNode {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Count then delete node floor(n/2)+1
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I count n; the middle is at 0-based index n/2. I walk n/2 - 1 steps to its
    // ?    predecessor and bypass it. A single node becomes an empty list."
    // * DRY RUN (1->2->3->4): n=4, middle index 2 (value 3) ; predecessor index 1 (value 2)
    // * COMPLEXITY: Time O(1.5n), Space O(1).
    // =================================================================================
    static Node deleteMiddleCount(Node head) {
        if (head == null || head.next == null) return null;
        int n = 0;
        for (Node t = head; t != null; t = t.next) n++;
        Node prev = head;
        for (int i = 0; i < n / 2 - 1; i++) prev = prev.next;
        prev.next = prev.next.next;
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: slow/fast where fast skips one extra step first
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I start slow at head and fast two nodes ahead, at head.next.next. Then I move slow
    // ?    one step and fast two steps while fast and fast.next exist. Because fast started
    // ?    one hop further than usual, slow ends exactly one node before the middle, so I
    // ?    delete slow.next. One pass, O(1) space."
    //
    // * DRY RUN (1 -> 2 -> 3 -> 4)
    //   slow=1, fast=3 ; fast.next=4 exists -> slow=2, fast=null -> stop
    //   delete slow.next (3) -> 1 -> 2 -> 4
    // * DRY RUN (1 -> 2 -> 3 -> 4 -> 5): slow=1 fast=3 -> slow=2 fast=5 (fast.next null) -> delete 3
    //
    // * COMPLEXITY: Time O(n/2), Space O(1).
    // =================================================================================
    static Node deleteMiddle(Node head) {
        if (head == null || head.next == null) return null;
        Node slow = head, fast = head.next.next;     // head start for fast
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        slow.next = slow.next.next;                  // slow is just before the middle
        return head;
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
        System.out.println("Count: " + str(deleteMiddleCount(build(1, 2, 3, 4))));   // 1 -> 2 -> 4
        System.out.println("Fast : " + str(deleteMiddle(build(1, 2, 3, 4))) + " | " + str(deleteMiddle(build(1, 2, 3, 4, 5)))); // 1->2->4 | 1->2->4->5
    }
}
