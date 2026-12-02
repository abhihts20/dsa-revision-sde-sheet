package patterns.t07_linkedlist;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q01 Reverse Linked List II                PATTERN: in-place sublist reversal + dummy
 * (LeetCode 92)
 * =====================================================================================
 *
 * PROBLEM
 *   Reverse the nodes from position left to right (1-indexed), in one pass.
 *     [1,2,3,4,5], left 2, right 4  ->  [1,4,3,2,5]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Reverse PART of a list" means in-place reversal anchored at the node BEFORE the
 * sublist. left can be 1 (the head changes), so use a dummy head.
 *
 * | Approach                                     | Time | Space |
 * |----------------------------------------------|------|-------|
 * | Brute: copy values, reverse the slice, write back | O(n) | O(n) |
 * | Better: cut out, reverse, reconnect (2 passes)    | O(n) | O(1) |
 * | Optimal: head-insertion, one pass                 | O(n) | O(1) |
 * =====================================================================================
 */
public class Q01_ReverseLinkedListII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: values into a list
    // =================================================================================
    static ListNode brute(ListNode head, int left, int right) {
        List<Integer> vals = new ArrayList<>();
        for (ListNode c = head; c != null; c = c.next) vals.add(c.val);
        for (int i = left - 1, j = right - 1; i < j; i++, j--) { int t = vals.get(i); vals.set(i, vals.get(j)); vals.set(j, t); }
        ListNode c = head;
        for (int v : vals) { c.val = v; c = c.next; }
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: detach the sublist, reverse it, reconnect
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Find prev (node before left) and the sublist tail; cut,
    // ?   reverse with the standard routine, then link prev -> new head and old head -> rest."
    // =================================================================================
    static ListNode better(ListNode head, int left, int right) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode prev = dummy;
        for (int i = 1; i < left; i++) prev = prev.next;
        ListNode start = prev.next, end = start;
        for (int i = left; i < right; i++) end = end.next;
        ListNode rest = end.next;
        end.next = null;                              // cut the sublist out
        prev.next = PatternGuide.reverse(start);      // start is now the sublist's tail
        start.next = rest;
        return dummy.next;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: one pass "move the next node to the front"
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "prev stays fixed before the sublist and cur is the sublist's first node (it ends up
    // ?    last). right - left times, I take the node after cur and move it right after prev.
    // ?    Each move is three pointer updates. One pass, O(1) space."
    //
    // * DRY RUN ([1,2,3,4,5], 2..4): prev = 1, cur = 2
    //   move 3 to the front: 1 -> 3 -> 2 -> 4 -> 5
    //   move 4 to the front: 1 -> 4 -> 3 -> 2 -> 5   => [1,4,3,2,5]
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static ListNode optimal(ListNode head, int left, int right) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode prev = dummy;
        for (int i = 1; i < left; i++) prev = prev.next;
        ListNode cur = prev.next;
        for (int i = 0; i < right - left; i++) {
            ListNode move = cur.next;                 // node to move to the front
            cur.next = move.next;                     // unlink it
            move.next = prev.next;                    // insert after prev
            prev.next = move;
        }
        return dummy.next;
    }

    public static void main(String[] args) {
        System.out.println(ListNode.str(brute(ListNode.of(1, 2, 3, 4, 5), 2, 4)) + ListNode.str(better(ListNode.of(1, 2, 3, 4, 5), 2, 4)) + ListNode.str(optimal(ListNode.of(1, 2, 3, 4, 5), 2, 4)));
        System.out.println(ListNode.str(optimal(ListNode.of(3, 5), 1, 2)));   // [5, 3]
    }
}
