package patterns.t07_linkedlist;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q04 Remove Duplicates from Sorted List II   PATTERN: dummy head + skip whole runs
 * (LeetCode 82)
 * =====================================================================================
 *
 * PROBLEM
 *   Sorted list: delete ALL nodes whose value is duplicated (keep only distinct values).
 *     [1,2,3,3,4,4,5] -> [1,2,5]        [1,1,1,2,3] -> [2,3]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * The head itself may be deleted ([1,1,1,2,3]), so use a DUMMY. Sorted means duplicates
 * form contiguous runs: detect a run starting at prev.next and splice past the entire run.
 *
 * | Approach                           | Time | Space |
 * |------------------------------------|------|-------|
 * | Brute: count with a map, rebuild   | O(n) | O(n)  |
 * | Optimal: dummy + run skipping      | O(n) | O(1)  |
 * =====================================================================================
 */
public class Q04_RemoveDuplicatesSortedListII {

    // =================================================================================
    // * APPROACH 1 — BRUTE: frequency map
    // =================================================================================
    static ListNode brute(ListNode head) {
        Map<Integer, Integer> cnt = new LinkedHashMap<>();
        for (ListNode c = head; c != null; c = c.next) cnt.merge(c.val, 1, Integer::sum);
        ListNode dummy = new ListNode(0), t = dummy;
        for (Map.Entry<Integer, Integer> e : cnt.entrySet()) if (e.getValue() == 1) { t.next = new ListNode(e.getKey()); t = t.next; }
        return dummy.next;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "prev points to the last node known to be kept (it starts at the dummy). Look at
    // ?    cur = prev.next: if cur and cur.next have the same value, it's a duplicate run, so
    // ?    advance cur to the run's last node and set prev.next = cur.next, dropping the whole
    // ?    run (prev doesn't move). Otherwise cur is unique: prev = cur. O(n), O(1)."
    //
    // * DRY RUN [1,1,1,2,3]: prev = dummy ; run of 1s -> dummy.next = 2 ; 2 unique -> prev = 2 ;
    //   3 unique -> [2,3]
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static ListNode optimal(ListNode head) {
        ListNode dummy = new ListNode(0);
        dummy.next = head;
        ListNode prev = dummy;
        while (prev.next != null) {
            ListNode cur = prev.next;
            if (cur.next != null && cur.next.val == cur.val) {
                while (cur.next != null && cur.next.val == cur.val) cur = cur.next;   // end of run
                prev.next = cur.next;                 // drop the entire run
            } else {
                prev = cur;                           // keep cur
            }
        }
        return dummy.next;
    }

    public static void main(String[] args) {
        System.out.println(ListNode.str(brute(ListNode.of(1, 2, 3, 3, 4, 4, 5))) + " " + ListNode.str(optimal(ListNode.of(1, 2, 3, 3, 4, 4, 5))));   // [1,2,5] x2
        System.out.println(ListNode.str(brute(ListNode.of(1, 1, 1, 2, 3))) + " " + ListNode.str(optimal(ListNode.of(1, 1, 1, 2, 3))));             // [2,3] x2
    }
}
