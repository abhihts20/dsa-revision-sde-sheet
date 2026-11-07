package patterns.t07_linkedlist;

/** Shared singly-linked-list node + helpers for the linked-list pattern questions. */
public class ListNode {
    int val;
    ListNode next;

    ListNode(int val) { this.val = val; }

    /** Builds a list from values; returns null for no values. */
    static ListNode of(int... vals) {
        ListNode dummy = new ListNode(0), t = dummy;
        for (int v : vals) { t.next = new ListNode(v); t = t.next; }
        return dummy.next;
    }

    /** Renders as [1, 2, 3]. */
    static String str(ListNode h) {
        StringBuilder sb = new StringBuilder("[");
        for (ListNode c = h; c != null; c = c.next) sb.append(c.val).append(c.next != null ? ", " : "");
        return sb.append(']').toString();
    }
}
