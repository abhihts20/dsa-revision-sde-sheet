package a2z.m08_linkedlist.hard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * =====================================================================================
 * #238 Sort LL
 * https://takeuforward.org/practice/dsa/sort-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Sort a singly linked list in non-decreasing order.
 *     Input : 4 -> 2 -> 1 -> 3  ->  Output: 1 -> 2 -> 3 -> 4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: copy values to an array, sort, write back: O(n log n) time,
 *    O(n) space. Optimal: MERGE SORT on the list itself: find the middle with slow/fast,
 *    split, sort each half recursively, merge. O(n log n) time and only O(log n) stack."
 * 2. Why merge sort (not quick sort) for linked lists: "Merge needs only sequential
 *    access and no extra arrays, since nodes are relinked. Quick sort relies on random
 *    access and its worst case is bad."
 * 3. Split detail: use the FIRST middle (fast starts at head.next) so that a 2-node list
 *    splits into 1 + 1. With the second middle it would never shrink.
 * 4. Approaches at a glance:
 *    | Approach                    | Time       | Space         |
 *    |-----------------------------|------------|---------------|
 *    | Copy, sort, write back      | O(n log n) | O(n)          |
 *    | Merge sort (top-down)       | O(n log n) | O(log n) stack|
 * =====================================================================================
 */
public class P238_SortLinkedList {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: values to an array, sort, rewrite
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I copy all values into a list, sort it with the library sort, and overwrite the
    // ?    nodes in order. O(n log n) time and O(n) extra space."
    //
    // * DRY RUN (list = 4 -> 2 -> 1 -> 3)
    //   collect : vals = [4, 2, 1, 3]
    //   sort    : vals = [1, 2, 3, 4]
    //   write back, in order, over the SAME nodes:
    //    node (original val) | vals.get(i) | node.val becomes
    //          4             |      1      | 1
    //          2             |      2      | 2
    //          1             |      3      | 3
    //          3             |      4      | 4
    //   -> 1 -> 2 -> 3 -> 4, with every next pointer exactly as it was.
    //   Two catches to name: it needs O(n) space for the value list, and it moves DATA
    //   rather than nodes — if a node carries anything else, or the interviewer wants
    //   the nodes themselves reordered, only the merge sort qualifies.
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static Node sortBrute(Node head) {
        List<Integer> vals = new ArrayList<>();
        for (Node t = head; t != null; t = t.next) vals.add(t.val);
        Collections.sort(vals);
        int i = 0;
        for (Node t = head; t != null; t = t.next) t.val = vals.get(i++);
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: merge sort on the linked list
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Merge sort is ideal for lists. If the list has zero or one node, it's sorted.
    // ?    Otherwise I find the middle with slow and fast pointers, using the first middle,
    // ?    and cut the list into two halves. I recursively sort each half and merge the two
    // ?    sorted halves with the standard dummy-node merge. The recursion is log n deep and
    // ?    each level does O(n) merging: O(n log n) time with O(log n) stack space, and no
    // ?    arrays."
    //
    // * DRY RUN (4 -> 2 -> 1 -> 3)
    //   split -> [4, 2] and [1, 3]
    //   [4, 2] -> [4] [2] -> merge -> [2, 4]
    //   [1, 3] -> [1] [3] -> merge -> [1, 3]
    //   merge [2, 4] & [1, 3] -> 1 -> 2 -> 3 -> 4
    //
    // * COMPLEXITY: Time O(n log n), Space O(log n) recursion.
    // =================================================================================
    static Node sortList(Node head) {
        if (head == null || head.next == null) return head;
        Node mid = firstMiddle(head);
        Node right = mid.next;
        mid.next = null;                             // split into [head..mid] and [right..]
        Node l = sortList(head);
        Node r = sortList(right);
        return merge(l, r);
    }

    private static Node firstMiddle(Node head) {
        Node slow = head, fast = head.next;          // fast starts one ahead -> first middle
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }

    private static Node merge(Node a, Node b) {
        Node dummy = new Node(-1), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; }
            else { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = (a != null) ? a : b;
        return dummy.next;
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
        System.out.println("Brute     : " + str(sortBrute(build(4, 2, 1, 3))));        // 1 -> 2 -> 3 -> 4
        System.out.println("Merge sort: " + str(sortList(build(4, 2, 1, 3, -1, 5))));  // -1 -> 1 -> 2 -> 3 -> 4 -> 5
    }
}
