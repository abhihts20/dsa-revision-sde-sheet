package patterns.t07_linkedlist;

/**
 * =====================================================================================
 * Q05 Swap Nodes in Pairs                   PATTERN: dummy + local pointer surgery
 * (LeetCode 24)
 * =====================================================================================
 *
 * PROBLEM
 *   Swap every two adjacent NODES (not values).
 *     [1,2,3,4] -> [2,1,4,3]       [1,2,3] -> [2,1,3]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * The head changes, so use a dummy. Each step rewires exactly three pointers:
 *   prev -> a -> b -> rest   becomes   prev -> b -> a -> rest
 * (It's reverse-k-group with k = 2, sheet #234.)
 *
 * | Approach                          | Time | Space |
 * |-----------------------------------|------|-------|
 * | Value swap (not allowed, shown)   | O(n) | O(1)  |
 * | Recursion                         | O(n) | O(n)  |
 * | Optimal: iterative with dummy     | O(n) | O(1)  |
 * =====================================================================================
 */
public class Q05_SwapNodesInPairs {

    // =================================================================================
    // * APPROACH 1 — Swapping values (interviewers usually forbid this; shown for contrast)
    // =================================================================================
    static ListNode swapValues(ListNode head) {
        for (ListNode c = head; c != null && c.next != null; c = c.next.next) {
            int t = c.val; c.val = c.next.val; c.next.val = t;
        }
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — Recursion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "swap(head): second = head.next ; head.next = swap(the
    // ?   rest after second) ; second.next = head ; return second. O(n) stack."
    // =================================================================================
    static ListNode recursive(ListNode head) {
        if (head == null || head.next == null) return head;
        ListNode second = head.next;
        head.next = recursive(second.next);
        second.next = head;
        return second;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: iterative
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "prev starts at the dummy. While two nodes a, b follow prev: a.next = b.next ;
    // ?    b.next = a ; prev.next = b ; then prev = a (a is now second in the pair).
    // ?    O(n), O(1)."
    //
    // * DRY RUN [1,2,3,4]: prev=d: d->2->1->3->4, prev=1 ; then 1->4->3 -> [2,1,4,3]
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static ListNode optimal(ListNode head) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode prev = dummy;
        while (prev.next != null && prev.next.next != null) {
            ListNode a = prev.next, b = a.next;
            a.next = b.next;                          // a -> rest
            b.next = a;                               // b -> a
            prev.next = b;                            // prev -> b
            prev = a;
        }
        return dummy.next;
    }

    public static void main(String[] args) {
        System.out.println(ListNode.str(swapValues(ListNode.of(1, 2, 3, 4))) + ListNode.str(recursive(ListNode.of(1, 2, 3, 4))) + ListNode.str(optimal(ListNode.of(1, 2, 3, 4))));   // [2,1,4,3] x3
        System.out.println(ListNode.str(optimal(ListNode.of(1, 2, 3))));   // [2, 1, 3]
    }
}
