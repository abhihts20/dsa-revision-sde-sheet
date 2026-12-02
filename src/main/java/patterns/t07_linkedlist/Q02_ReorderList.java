package patterns.t07_linkedlist;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * =====================================================================================
 * Q02 Reorder List                          PATTERN: find middle + reverse + merge
 * (LeetCode 143)
 * =====================================================================================
 *
 * PROBLEM
 *   L0 -> L1 -> ... -> Ln   becomes   L0 -> Ln -> L1 -> Ln-1 -> L2 -> ...  (in place)
 *     [1,2,3,4] -> [1,4,2,3]       [1,2,3,4,5] -> [1,5,2,4,3]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * We need the list's tail end walking BACKWARDS while the front walks forwards, which
 * singly lists can't do. So: split at the middle (fast/slow), reverse the second half,
 * then interleave the halves. Three standard patterns composed.
 *
 * | Approach                                       | Time | Space |
 * |------------------------------------------------|------|-------|
 * | Brute: nodes into an array, two pointers relink | O(n) | O(n)  |
 * | Better: stack of the second-half nodes          | O(n) | O(n)  |
 * | Optimal: middle + reverse + merge               | O(n) | O(1)  |
 * =====================================================================================
 */
public class Q02_ReorderList {

    // =================================================================================
    // * APPROACH 1 — BRUTE: array of nodes
    // =================================================================================
    static void brute(ListNode head) {
        List<ListNode> nodes = new ArrayList<>();
        for (ListNode c = head; c != null; c = c.next) nodes.add(c);
        int i = 0, j = nodes.size() - 1;
        while (i < j) {
            nodes.get(i).next = nodes.get(j);
            if (++i == j) break;
            nodes.get(j).next = nodes.get(i);
            j--;
        }
        nodes.get(i).next = null;                     // new tail
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: stack gives the reverse order of the back half
    // =================================================================================
    static void better(ListNode head) {
        Deque<ListNode> st = new ArrayDeque<>();
        int n = 0;
        for (ListNode c = head; c != null; c = c.next) { st.push(c); n++; }
        ListNode cur = head;
        for (int k = 0; k < n / 2; k++) {             // insert n/2 nodes from the back
            ListNode back = st.pop(), next = cur.next;
            cur.next = back;
            back.next = next;
            cur = next;
        }
        cur.next = null;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: split, reverse, merge
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "1) Find the FIRST middle with fast/slow so the first half is the longer one or
    // ?       equal. 2) Cut after it and reverse the second half. 3) Interleave: take one
    // ?       from the first, one from the reversed second, until the second runs out. All
    // ?       O(n) time, O(1) space."
    //
    // * DRY RUN [1,2,3,4,5]: middle 3 -> halves [1,2,3] and [4,5] -> reversed [5,4]
    //   merge: 1,5,2,4,3
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static void optimal(ListNode head) {
        if (head == null || head.next == null) return;
        ListNode slow = head, fast = head;
        while (fast.next != null && fast.next.next != null) { slow = slow.next; fast = fast.next.next; }
        ListNode second = PatternGuide.reverse(slow.next);
        slow.next = null;                             // terminate the first half
        ListNode first = head;
        while (second != null) {
            ListNode n1 = first.next, n2 = second.next;
            first.next = second;
            second.next = n1;
            first = n1;
            second = n2;
        }
    }

    public static void main(String[] args) {
        ListNode a = ListNode.of(1, 2, 3, 4, 5), b = ListNode.of(1, 2, 3, 4, 5), c = ListNode.of(1, 2, 3, 4, 5), d = ListNode.of(1, 2, 3, 4);
        brute(a); better(b); optimal(c); optimal(d);
        System.out.println(ListNode.str(a) + ListNode.str(b) + ListNode.str(c) + " " + ListNode.str(d));   // [1,5,2,4,3] x3 [1,4,2,3]
    }
}
