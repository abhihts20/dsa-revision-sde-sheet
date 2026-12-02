package a2z.m08_linkedlist.logicbuilding;

/**
 * =====================================================================================
 * #224 Remove Nth node from the back of the LL
 * https://takeuforward.org/practice/dsa/remove-nth-node-from-the-back-of-the-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Remove the n-th node from the END and return the head.
 *     Input : 1 -> 2 -> 3 -> 4, n = 1  ->  Output: 1 -> 2 -> 3
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Two passes: count the length L, then delete the (L - n + 1)-th node
 *    from the front. One pass: fast/slow pointers with a gap of n."
 * 2. KEY INSIGHT (one pass): "Move fast n steps ahead. Then move both until fast is at the
 *    LAST node. Slow is now exactly at the node BEFORE the one to delete. If fast became
 *    null after the n steps, the head itself is the target."
 * 3. Approaches at a glance:
 *    | Approach              | Time       | Space |
 *    |-----------------------|------------|-------|
 *    | Count length, 2 passes| O(2L)      | O(1)  |
 *    | Fast/slow, 1 pass     | O(L)       | O(1)  |
 * =====================================================================================
 */
public class P224_RemoveNthFromEnd {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — Count the length, then delete from the front
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First I count the length L. The n-th node from the end is the (L - n + 1)-th from
    // ?    the front. If that's the head (L == n), I return head.next. Otherwise I walk to
    // ?    node L - n, its predecessor, and bypass the next node. Two passes."
    //
    // * DRY RUN (1->2->3->4, n=1): L = 4, target = 4th ; walk to node 3 ; 3.next = null
    // * COMPLEXITY: Time O(2L), Space O(1).
    // =================================================================================
    static Node removeNthCount(Node head, int n) {
        int len = 0;
        for (Node t = head; t != null; t = t.next) len++;
        if (n == len) return head.next;              // removing the head
        Node prev = head;
        for (int i = 1; i < len - n; i++) prev = prev.next;   // node at position len - n
        prev.next = prev.next.next;
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: fast & slow pointers with a gap of n
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I move a fast pointer n steps ahead. If it's now null, the head is the node to
    // ?    remove, so I return head.next. Otherwise I advance fast and slow together until
    // ?    fast is at the last node. Because the gap is n, slow is then just before the
    // ?    n-th node from the end, and I bypass it with slow.next = slow.next.next. One
    // ?    pass, O(1) space."
    //
    // * DRY RUN (1 -> 2 -> 3 -> 4, n = 2)
    //   fast moves 2: fast = 3 ; slow = 1
    //   move both until fast.next == null: fast=4, slow=2
    //   slow.next (3) removed -> 1 -> 2 -> 4
    //
    // * COMPLEXITY: Time O(L), Space O(1).
    // =================================================================================
    static Node removeNth(Node head, int n) {
        Node fast = head, slow = head;
        for (int i = 0; i < n; i++) fast = fast.next;   // create a gap of n
        if (fast == null) return head.next;             // n == length: remove the head
        while (fast.next != null) {                     // stop when fast is at the last node
            fast = fast.next;
            slow = slow.next;
        }
        slow.next = slow.next.next;                     // bypass the target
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
        System.out.println("Two-pass: " + str(removeNthCount(build(1, 2, 3, 4), 1)));   // 1 -> 2 -> 3
        System.out.println("One-pass: " + str(removeNth(build(1, 2, 3, 4), 2)));        // 1 -> 2 -> 4
        System.out.println("Head    : " + str(removeNth(build(1, 2, 3, 4), 4)));        // 2 -> 3 -> 4
    }
}
