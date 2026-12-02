package patterns.t07_linkedlist;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * Q03 Partition List                        PATTERN: two dummy heads (split into lists)
 * (LeetCode 86)
 * =====================================================================================
 *
 * PROBLEM
 *   Move all nodes < x before nodes >= x, preserving relative order within each group.
 *     [1,4,3,2,5,2], x = 3  ->  [1,2,2,4,3,5]
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Stable split into categories" means building separate lists with their own dummy heads
 * and tails, then concatenating. (Same as odd/even segregation, sheet #222, and the 0/1/2
 * sort, #223.)
 * PITFALL: terminate the 'big' list's tail (big.next = null) or you may create a cycle.
 *
 * | Approach                          | Time | Space |
 * |-----------------------------------|------|-------|
 * | Brute: collect values, rebuild    | O(n) | O(n)  |
 * | Optimal: two dummy lists          | O(n) | O(1)  |
 * =====================================================================================
 */
public class Q03_PartitionList {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static ListNode brute(ListNode head, int x) {
        List<Integer> small = new ArrayList<>(), big = new ArrayList<>();
        for (ListNode c = head; c != null; c = c.next) (c.val < x ? small : big).add(c.val);
        small.addAll(big);
        ListNode c = head;
        for (int v : small) { c.val = v; c = c.next; }
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: two dummy-headed chains
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep two chains, 'less' and 'greaterOrEqual', each with a dummy head and a tail
    // ?    pointer. I walk the list appending each node to its chain (stable). Then I end the
    // ?    second chain with null and link the first chain's tail to the second chain's head.
    // ?    O(n) time, O(1) extra: nodes are relinked, not copied."
    //
    // * DRY RUN (x=3): less: 1 -> 2 -> 2 ; ge: 4 -> 3 -> 5 -> joined [1,2,2,4,3,5]
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static ListNode optimal(ListNode head, int x) {
        ListNode lessDummy = new ListNode(0), geDummy = new ListNode(0), less = lessDummy, ge = geDummy;
        for (ListNode c = head; c != null; c = c.next) {
            if (c.val < x) { less.next = c; less = c; }
            else { ge.next = c; ge = c; }
        }
        ge.next = null;                               // avoid a cycle via a stale next
        less.next = geDummy.next;
        return lessDummy.next;
    }

    public static void main(String[] args) {
        System.out.println(ListNode.str(brute(ListNode.of(1, 4, 3, 2, 5, 2), 3)) + " " + ListNode.str(optimal(ListNode.of(1, 4, 3, 2, 5, 2), 3)));   // [1,2,2,4,3,5] x2
    }
}
