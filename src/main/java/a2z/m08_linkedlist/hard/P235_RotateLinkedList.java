package a2z.m08_linkedlist.hard;

/**
 * =====================================================================================
 * #235 Rotate a LL
 * https://takeuforward.org/practice/dsa/rotate-a-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Rotate the list to the RIGHT by k places (relinking only).
 *     Input : 0 -> 1 -> 2, k = 4  ->  Output: 2 -> 0 -> 1     (4 % 3 = 1 rotation)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: move the last node to the front, k times: O(n*k). Optimal: one
 *    length pass, k %= n, then the new tail is node (n - k), the new head is its next;
 *    connect the old tail to the old head. O(n)."
 * 2. Elegant trick: "Make the list CIRCULAR (tail.next = head), walk n - k steps to the
 *    new tail, and break the circle there."
 * 3. Edge cases: empty / single node / k % n == 0 -> unchanged.
 * 4. Approaches at a glance:
 *    | Approach                   | Time    | Space |
 *    |----------------------------|---------|-------|
 *    | Move last to front k times | O(n*k)  | O(1)  |
 *    | Length + circular break    | O(n)    | O(1)  |
 * =====================================================================================
 */
public class P235_RotateLinkedList {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: one rotation at a time
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A single right rotation moves the last node to the front: walk to the
    // ?    second-last, detach the last, and make it the head. Repeating k times is O(n*k);
    // ?    reducing k mod n first helps but it's still O(n^2) worst case."
    //
    // * DRY RUN (list = 0 -> 1 -> 2, k = 4)
    //   n = 3, so k %= n gives 4 % 3 = 1 — rotating a 3-node list four times is the
    //   same as rotating it once, and the modulo is what stops the loop doing the
    //   other three for nothing.
    //   rotation r = 0:
    //     walk to the second-last node: t = node 1
    //     last = node 2 ; t.next = null  -> list is 0 -> 1, node 2 detached
    //     last.next = head              -> 2 -> 0 -> 1
    //     head = node 2
    //   loop ends (r = 1 is not < 1) -> 2 -> 0 -> 1.
    //   Each rotation re-walks the whole list to find the second-last node, so the
    //   cost is O(k mod n * n). Closing the list into a ring and cutting it once does
    //   the same job in a single pass.
    //
    // * COMPLEXITY: Time O(n * min(k, n)), Space O(1).
    // =================================================================================
    static Node rotateBrute(Node head, int k) {
        if (head == null || head.next == null) return head;
        int n = 0;
        for (Node t = head; t != null; t = t.next) n++;
        k %= n;
        for (int r = 0; r < k; r++) {
            Node t = head;
            while (t.next.next != null) t = t.next;  // second-last
            Node last = t.next;
            t.next = null;
            last.next = head;                        // last becomes the head
            head = last;
        }
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: make it circular, break at the new tail
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I find the length n and the tail in one pass and reduce k = k % n; if it's 0,
    // ?    nothing changes. Rotating right by k means the last k nodes move to the front, so
    // ?    the new tail is the (n - k)-th node. I link the old tail to the head, making a
    // ?    circle, walk n - k steps from the head to reach the new tail, set the new head to
    // ?    its next, and break the circle by setting newTail.next = null. O(n) time, O(1)."
    //
    // * DRY RUN (0 -> 1 -> 2, k = 4)
    //   n = 3, tail = 2, k = 4 % 3 = 1
    //   circle: 2.next = 0
    //   new tail = node (n - k) = 2nd node = 1 ; new head = 1.next = 2 ; 1.next = null
    //   -> 2 -> 0 -> 1
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node rotate(Node head, int k) {
        if (head == null || head.next == null || k == 0) return head;
        int n = 1;
        Node tail = head;
        while (tail.next != null) { tail = tail.next; n++; }   // length + tail
        k %= n;
        if (k == 0) return head;
        tail.next = head;                            // make it circular
        Node newTail = head;
        for (int i = 1; i < n - k; i++) newTail = newTail.next;   // (n-k)-th node
        Node newHead = newTail.next;
        newTail.next = null;                         // break the circle
        return newHead;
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
        System.out.println("Brute  : " + str(rotateBrute(build(0, 1, 2), 4)));        // 2 -> 0 -> 1
        System.out.println("Optimal: " + str(rotate(build(0, 1, 2), 4)) + " | " + str(rotate(build(1, 2, 3, 4, 5), 2))); // 2->0->1 | 4->5->1->2->3
    }
}
