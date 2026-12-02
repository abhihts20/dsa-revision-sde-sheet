package patterns.t07_linkedlist;

/**
 * =====================================================================================
 * PATTERN GUIDE — LINKED LIST
 * =====================================================================================
 *
 * Linked-list problems are about POINTER SURGERY without losing nodes. Two habits prevent
 * 90% of bugs: (1) draw the pointers before and after ; (2) save `next` before
 * overwriting it.
 *
 * | # | Pattern                     | Signal                                                    |
 * |---|-----------------------------|-----------------------------------------------------------|
 * | 1 | Dummy (sentinel) head       | the head itself may change: deletions, merging, partition |
 * | 2 | Fast & slow pointers        | middle, cycle detection/start, k-th from the end, palindrome |
 * | 3 | In-place reversal           | reverse all / a sublist [m..n] / every k-group            |
 * | 4 | Split + reverse + merge     | reorder, palindrome check, "fold" the list                |
 * | 5 | Merge of sorted lists       | merge two/k lists, sort list (merge sort)                 |
 *
 * WHERE THESE APPEAR IN THE SHEET: #224 remove nth from end, #225 reverse, #227 middle,
 *   #229 palindrome, #231-#233 cycle, #234 reverse k-group, #236 merge, #238 sort.
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Reverse Linked List II (sublist)       -> in-place reversal
 *   Q02 Reorder List                           -> split + reverse + merge
 *   Q03 Partition List                         -> two dummy heads
 *   Q04 Remove Duplicates from Sorted List II  -> dummy head + skip runs
 *   Q05 Swap Nodes in Pairs                    -> dummy + local pointer surgery
 * =====================================================================================
 */
public class PatternGuide {

    // =================================================================================
    // * PATTERN 1 — DUMMY HEAD
    // =================================================================================
    // A dummy node before the head means "delete the head" is no longer a special case:
    // every real node has a predecessor. Return dummy.next at the end.
    // =================================================================================
    static ListNode removeAll(ListNode head, int val) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode prev = dummy;
        while (prev.next != null) {
            if (prev.next.val == val) prev.next = prev.next.next;   // unlink, stay put
            else prev = prev.next;
        }
        return dummy.next;
    }

    // =================================================================================
    // * PATTERN 2 — FAST & SLOW
    // =================================================================================
    // slow moves 1, fast moves 2. When fast reaches the end, slow is at the middle.
    // Variant: start fast k steps ahead, so when fast ends, slow is k from the end.
    // `while (fast != null && fast.next != null)` gives the SECOND middle for even lengths ;
    // `while (fast.next != null && fast.next.next != null)` gives the FIRST middle (useful
    // for splitting).
    // =================================================================================
    static ListNode middle(ListNode head) {
        ListNode slow = head, fast = head;
        while (fast != null && fast.next != null) { slow = slow.next; fast = fast.next.next; }
        return slow;
    }

    // =================================================================================
    // * PATTERN 3 — IN-PLACE REVERSAL (three pointers)
    // =================================================================================
    // prev = null, cur = head ; loop: next = cur.next ; cur.next = prev ; prev = cur ;
    // cur = next. O(n), O(1).
    // =================================================================================
    static ListNode reverse(ListNode head) {
        ListNode prev = null, cur = head;
        while (cur != null) {
            ListNode next = cur.next;                 // save before overwriting
            cur.next = prev;                          // flip the arrow
            prev = cur;
            cur = next;
        }
        return prev;
    }

    // =================================================================================
    // * PATTERN 5 — MERGE TWO SORTED LISTS (dummy + tail pointer)
    // =================================================================================
    static ListNode merge(ListNode a, ListNode b) {
        ListNode dummy = new ListNode(0), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; } else { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = a != null ? a : b;                // append the remainder
        return dummy.next;
    }

    public static void main(String[] args) {
        System.out.println(ListNode.str(removeAll(ListNode.of(7, 7, 1, 7, 2), 7)));     // [1, 2]
        System.out.println(middle(ListNode.of(1, 2, 3, 4, 5)).val);                     // 3
        System.out.println(ListNode.str(reverse(ListNode.of(1, 2, 3))));                // [3, 2, 1]
        System.out.println(ListNode.str(merge(ListNode.of(1, 3, 5), ListNode.of(2, 4))));   // [1, 2, 3, 4, 5]
    }
}
